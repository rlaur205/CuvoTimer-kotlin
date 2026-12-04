# CuvoTimer para Android

CuvoTimer es un cronómetro de práctica para cubos y otros rompecabezas. Permite organizar resoluciones por sesiones, consultar estadísticas y simular competencias con metas por ronda. La aplicación Android utiliza código e interfaz compartidos mediante Kotlin Multiplatform y Compose Multiplatform.

## Funciones

- Cronómetro táctil con inspección opcional, mezclas y penalizaciones +2 y DNF.
- Sesiones por categoría, ordenables por fecha, categoría o cantidad, con lista de tiempos, estadísticas y gráfico de progreso.
- Simulador de competencias con una a cuatro rondas, metas, inspección obligatoria con avisos visuales a los 8 y 12 segundos e historial independiente.
- Importación de csTimer, CubeTime y Twisty Timer. Exportación a csTimer, CSV y Twisty Timer.
- Ajustes de apariencia Clásico o Retro y del temporizador. Los datos se guardan localmente.

## Capturas de Android

Capturas de la compilación local de desarrollo con datos ficticios. El diseño de ciertas pantallas está pendiente de publicación.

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

Kotlin 2.4.21, Compose Multiplatform 1.12.2, Material 3, corrutinas y serialización JSON. El proyecto usa Gradle 9.5.1 y Android Gradle Plugin 9.1.1.

- [`androidApp/`](androidApp/) contiene la aplicación y el punto de entrada Android.
- [`shared/`](shared/) contiene la interfaz Compose, modelos, lógica, persistencia y adaptadores de plataforma.
- [`iosApp/`](iosApp/) contiene el target técnico iOS de este proyecto multiplataforma.

## Compilación y pruebas

Se requiere Android SDK con plataforma 37 y JDK 21 para Gradle. El wrapper configura Gradle 9.5.1 y el proyecto compila a JVM 11. Configura el SDK en Android Studio o mediante `ANDROID_HOME`. La aplicación admite Android 7.0 (API 24) y posteriores.

Ejecuta estos comandos desde la raíz del repositorio.

```sh
./gradlew :androidApp:assembleDebug
./gradlew :shared:testAndroidHostTest
```

El APK de depuración se genera en `androidApp/build/outputs/apk/debug/`. También se puede abrir el proyecto en Android Studio y ejecutar `androidApp` en un dispositivo o emulador.

## Uso

Selecciona o crea una sesión y su categoría. Mantén pulsada el área del cronómetro hasta que esté lista, suelta para iniciar y toca para detener. Desde las pantallas de tiempos y estadísticas puedes consultar el historial. En ajustes encontrarás las opciones de importación y exportación. El simulador permite configurar metas por ronda y consultar sus resultados por separado.

Consulta el [informe técnico](informe.md) para conocer el funcionamiento y las limitaciones.
