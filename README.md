# CuvoTimer para Android

CuvoTimer es un cronómetro de práctica para cubos y otros rompecabezas. Permite organizar resoluciones por sesiones, consultar estadísticas y simular competencias con metas por ronda. La aplicación Android está desarrollada con Kotlin y Jetpack Compose.

## Funciones

- Cronómetro táctil con inspección opcional, mezclas y penalizaciones +2 y DNF.
- Sesiones por categoría, ordenables por fecha, categoría o cantidad, con lista de tiempos, estadísticas y gráfico de progreso.
- Simulador de competencias con una a cuatro rondas, metas, inspección obligatoria con avisos visuales a los 8 y 12 segundos e historial independiente.
- Importación de csTimer, CubeTime y Twisty Timer. Exportación a csTimer, CSV y Twisty Timer.
- Ajustes de apariencia Clásico o Retro y del temporizador. Los datos se guardan localmente.

## Capturas de Android

Capturas de CuvoTimer para Android con datos ficticios.

<p>
<img src="docs/capturas/android/cronometro-retro.png" alt="Cronómetro Retro" width="200">
<img src="docs/capturas/android/cronometro-clasico.png" alt="Cronómetro Clásico" width="200">
</p>

<p>
<img src="docs/capturas/android/tiempos.png" alt="Tiempos Retro" width="200">
<img src="docs/capturas/android/tiempos-clasico.png" alt="Tiempos Clásico" width="200">
</p>

<p>
<img src="docs/capturas/android/estadisticas.png" alt="Estadísticas Retro" width="200">
<img src="docs/capturas/android/estadisticas-clasico.png" alt="Estadísticas Clásico" width="200">
</p>

<p>
<img src="docs/capturas/android/sesiones.png" alt="Sesiones Retro" width="200">
<img src="docs/capturas/android/sesiones-clasico.png" alt="Sesiones Clásico" width="200">
</p>

<p>
<img src="docs/capturas/android/ajustes.png" alt="Ajustes y estilos" width="200">
<img src="docs/capturas/android/diagrama.png" alt="Diagrama de mezcla" width="200">
</p>

<p>
<img src="docs/capturas/android/competencia-configuracion.png" alt="Configuración de competencia" width="200">
<img src="docs/capturas/android/competencia-cronometro.png" alt="Cronómetro de competencia" width="200">
</p>

## Tecnologías y estructura

La aplicación usa Kotlin, Jetpack Compose, Material 3, corrutinas y serialización JSON. El módulo `androidApp/` contiene la interfaz, la lógica, la persistencia, los recursos y las pruebas.

## Compilación y pruebas

Se requiere Android SDK con plataforma 37.1 (API 37, nivel menor 1) y JDK 21 para Gradle. El wrapper configura la versión de Gradle y el proyecto compila a JVM 11. Configura el SDK en Android Studio o mediante `ANDROID_HOME`. La aplicación admite Android 7.0 (API 24) y posteriores.

Ejecuta estos comandos desde la raíz del repositorio.

```sh
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:testDebugUnitTest
```

El APK de depuración se genera en `androidApp/build/outputs/apk/debug/`. También se puede abrir el proyecto en Android Studio y ejecutar `androidApp` en un dispositivo o emulador. Android Studio podría descargar dependencias durante la primera sincronización.

Para instalar esta versión como actualización y conservar los datos, debe mantener el identificador de aplicación `org.example.project` y firmarse con la misma clave que la versión instalada. También se conservan los nombres de las preferencias y los archivos de almacenamiento de la aplicación original.

## Configuración de servicios

Las URL públicas de Cuenta y Salas se generan en `BuildConfig.ACCOUNTS_BASE_URL` y `BuildConfig.ROOMS_BASE_URL`. En `debug` apuntan por defecto a `https://cuvotimer-accounts.cuvotimer-rooms.workers.dev` y `https://cuvotimer-rooms-staging.cuvotimer-rooms.workers.dev`, respectivamente. En `release` ambas quedan vacías hasta configurarlas.

Se pueden definir las propiedades Gradle `accountsUrlDebug`, `roomsUrlDebug`, `accountsUrlRelease` y `roomsUrlRelease` por variante, por ejemplo con `-PaccountsUrlRelease=https://ejemplo.com`. Estas URL se incorporan al APK y son públicas. La URL de Cuenta debe ser un origen HTTPS.

### Acceso con Google

En **Ajustes → Cuenta**, pulsa **Continuar con Google**. Si tu cuenta de Cuvo todavía no tiene un nombre público, la app te pedirá uno. Al volver a abrirla, consulta la sesión guardada en el servicio de Cuenta. Desde el perfil puedes editar el nombre, vincular una identidad de Google mediante el selector o cerrar la sesión de este dispositivo.

Para probar Google, registra un cliente OAuth de tipo Android en el mismo proyecto que usa iOS. Usa el paquete `org.example.project` y la huella SHA-1 de la firma de la variante. Puedes consultar la huella de depuración con `./gradlew :androidApp:signingReport`. [Configuración de OAuth para Android](https://codelabs.developers.google.com/sign-in-with-google-android)

`debug` usa el ID de cliente web del servicio compartido. Puedes cambiarlo con `googleWebClientIdDebug`. Para `release`, configura `googleWebClientIdRelease` con el ID de cliente web autorizado por el servicio de producción. Ambos valores son identificadores públicos que se incorporan al APK.

## Uso

Selecciona o crea una sesión y su categoría. Mantén pulsada el área del cronómetro hasta que esté lista, suelta para iniciar y toca para detener. Desde las pantallas de tiempos y estadísticas puedes consultar el historial. En ajustes encontrarás las opciones de importación y exportación. El simulador permite configurar metas por ronda y consultar sus resultados por separado.

Consulta el [informe técnico](informe.md) para conocer el funcionamiento y las limitaciones.
