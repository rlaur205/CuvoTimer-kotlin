#include "MezclasCiegasCore.h"
#include <jni.h>

namespace {

struct ConsultaCancelacion {
    JNIEnv *env;
    jobject consulta;
    jmethodID metodo;

    static bool activa(void *contexto) {
        auto &consulta = *static_cast<ConsultaCancelacion *>(contexto);
        const auto cancelado = consulta.env->CallBooleanMethod(consulta.consulta, consulta.metodo);
        return cancelado || consulta.env->ExceptionCheck();
    }
};

} // namespace

extern "C" JNIEXPORT jintArray JNICALL
Java_org_example_project_domain_GeneradorCiegas_ajusteNativo(JNIEnv *env, jobject, jint orientacion) {
    int giros[2];
    const int cantidad = cuvo_bld_ajuste3(orientacion, giros);
    if (cantidad < 0) return nullptr;
    auto resultado = env->NewIntArray(cantidad);
    if (resultado && cantidad) {
        const jint indices[] = {giros[0], cantidad == 2 ? giros[1] : 0};
        env->SetIntArrayRegion(resultado, 0, cantidad, indices);
    }
    return resultado;
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_example_project_domain_GeneradorCiegas_formatearNativo(JNIEnv *env, jobject,
                                                               jint tamano, jint orientacion,
                                                               jstring cuerpo) {
    const char *entrada = env->GetStringUTFChars(cuerpo, nullptr);
    if (!entrada) return nullptr;
    char salida[1024];
    const auto estado = cuvo_bld_formatear(tamano, orientacion, entrada, salida, sizeof(salida));
    env->ReleaseStringUTFChars(cuerpo, entrada);
    if (estado == 2) return env->NewStringUTF("");
    return estado == 1 ? env->NewStringUTF(salida) : nullptr;
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_example_project_domain_Generador4x4_generarNativo(JNIEnv *env, jobject, jlong semilla,
                                                          jboolean ciegas, jobject cancelar) {
    const auto clase = env->GetObjectClass(cancelar);
    if (!clase) return nullptr;
    const auto metodo = env->GetMethodID(clase, "getAsBoolean", "()Z");
    if (!metodo) return nullptr;
    ConsultaCancelacion consulta{env, cancelar, metodo};
    char salida[1024];
    const auto estado = cuvo_444_generar(static_cast<uint64_t>(semilla), ciegas == JNI_TRUE,
                                        ConsultaCancelacion::activa, &consulta, salida, sizeof(salida));
    return estado == 1 ? env->NewStringUTF(salida) : nullptr;
}
