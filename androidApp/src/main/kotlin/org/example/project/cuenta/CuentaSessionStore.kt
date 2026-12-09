package org.example.project.cuenta

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal interface CuentaSessionStore {
    suspend fun leer(): String?
    suspend fun guardar(token: String)
    suspend fun borrar()
}

internal open class CuentaSessionStoreException(message: String, cause: Throwable? = null) : IOException(message, cause)
internal class CuentaSesionIlegibleException(cause: Throwable? = null) :
    CuentaSessionStoreException("La sesión guardada no se puede recuperar.", cause)

internal class CuentaKeystoreSessionStore(context: Context, entorno: String) : CuentaSessionStore {
    private val entornoHash = MessageDigest.getInstance("SHA-256")
        .digest(entorno.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
    private val alias = "cuenta_sesion_$entornoHash"
    private val archivo = AtomicFile(File(context.applicationContext.noBackupFilesDir, "$alias.bin"))

    override suspend fun leer(): String? = withContext(Dispatchers.IO) {
        synchronized(lock) {
            try {
                val contenido = try {
                    archivo.openRead().use { it.readBytes() }
                } catch (error: FileNotFoundException) {
                    if (!archivo.baseFile.exists()) return@synchronized null
                    throw error
                }
                if (contenido.size < 1 + IV_BYTES + TAG_BYTES || contenido[0] != VERSION) {
                    throw CuentaSesionIlegibleException()
                }
                val keyStore = keyStore()
                val key = keyStore.getKey(alias, null) as? SecretKey
                    ?: throw CuentaSesionIlegibleException()
                val cipher = Cipher.getInstance(TRANSFORMACION)
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, contenido, 1, IV_BYTES))
                val token = cipher.doFinal(contenido, 1 + IV_BYTES, contenido.size - 1 - IV_BYTES)
                    .toString(Charsets.UTF_8)
                if (token.isBlank()) throw CuentaSesionIlegibleException()
                token
            } catch (error: AEADBadTagException) {
                throw CuentaSesionIlegibleException(error)
            } catch (error: CuentaSessionStoreException) {
                throw error
            } catch (error: Exception) {
                throw CuentaSessionStoreException("No se pudo leer la sesión guardada.", error)
            }
        }
    }

    override suspend fun guardar(token: String) = withContext(Dispatchers.IO) {
        require(token.isNotBlank()) { "El token no puede estar vacío." }
        synchronized(lock) {
            try {
                val keyStore = keyStore()
                val key = (keyStore.getKey(alias, null) as? SecretKey) ?: crearClave()
                val cipher = Cipher.getInstance(TRANSFORMACION)
                cipher.init(Cipher.ENCRYPT_MODE, key)
                val cifrado = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
                check(cipher.iv.size == IV_BYTES)
                val contenido = byteArrayOf(VERSION) + cipher.iv + cifrado
                val salida = archivo.startWrite()
                try {
                    salida.write(contenido)
                    archivo.finishWrite(salida)
                } catch (error: Exception) {
                    archivo.failWrite(salida)
                    throw error
                }
                if (!archivo.openRead().use { it.readBytes() }.contentEquals(contenido)) {
                    throw IOException("No se pudo verificar la sesión guardada.")
                }
            } catch (error: Exception) {
                throw CuentaSessionStoreException("No se pudo guardar la sesión.", error)
            }
        }
    }

    override suspend fun borrar() = withContext(Dispatchers.IO) {
        synchronized(lock) {
            archivo.delete()
            if (archivo.baseFile.exists()) throw CuentaSessionStoreException("No se pudo borrar la sesión.")
        }
    }

    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun crearClave(): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        val lock = Any()
        const val TRANSFORMACION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BYTES = 16
        const val VERSION: Byte = 1
    }
}
