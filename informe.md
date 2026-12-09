# Informe técnico de CuvoTimer Android

Este informe describe el proyecto multiplataforma anterior y se conserva como referencia histórica. Consulta el README para la estructura y los comandos actuales.

## Alcance y tecnología

CuvoTimer es una aplicación de cronometraje y análisis de resoluciones. `androidApp` aloja la actividad Android y `shared` reúne la interfaz Compose Multiplatform, los modelos, la lógica y los adaptadores de plataforma. El proyecto incluye además un target técnico `iosApp`.

El catálogo de versiones configura Kotlin 2.4.21, Compose Multiplatform 1.12.2 y Android Gradle Plugin 9.1.1. Android usa API mínima 24, compilación y target 37, y bytecode JVM 11. El wrapper usa Gradle 9.5.1 y configura JDK 21 para el daemon.

## Interfaz y cronómetro

La interfaz ofrece cronómetro, tiempos, sesiones, estadísticas y ajustes. El cronómetro admite mantener pulsado para iniciar, inspección opcional, visualización de mezcla y diagrama, y preferencias de apariencia Clásico o Retro. Los tiempos registran duración, fecha, mezcla y categoría. Pueden tener penalización +2 o DNF. El catálogo incluye cubos de 2×2 a 7×7, variantes a ciegas y una mano, Pyraminx, Megaminx, Skewb y Square-1.

Capturas de CuvoTimer para Android con datos ficticios.

<p>
<img src="docs/capturas/android/cronometro-retro.png" alt="Cronómetro Retro" width="200">
<img src="docs/capturas/android/cronometro-clasico.png" alt="Cronómetro Clásico" width="200">
</p>

<p>
<img src="docs/capturas/android/ajustes.png" alt="Ajustes y estilos" width="200">
<img src="docs/capturas/android/diagrama.png" alt="Diagrama de mezcla" width="200">
</p>

## Sesiones y estadísticas

Las resoluciones se agrupan en sesiones asociadas a una categoría. La aplicación permite gestionar sesiones, ordenarlas por fecha, categoría o cantidad, y consultar y ordenar los tiempos. Las pantallas de estadísticas muestran resúmenes y un gráfico de progreso a partir de los datos de la sesión.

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

## Simulador de competencias

Se configura una categoría y entre una y cuatro metas, una por ronda. La clasificación exige un promedio estrictamente inferior a la meta. Para 6×6 y 7×7 se usa Mo3. Para las demás categorías disponibles se usa Ao5, que descarta el mejor y el peor intento. Las categorías a ciegas quedan fuera del simulador.

La inspección de 15 segundos es obligatoria y muestra avisos visuales a los 8 y 12 segundos. Los intentos aceptan +2 y DNF. Antes del último intento se puede mostrar la marca necesaria, o indicar que la meta está asegurada o es inalcanzable. Tras confirmar una ronda, la competencia avanza o termina según el resultado. El resumen distingue campeón, finalista y eliminado. La competencia activa y su historial se conservan de forma independiente de las sesiones de práctica.

<p>
<img src="docs/capturas/android/competencia-configuracion.png" alt="Configuración de competencia" width="200">
<img src="docs/capturas/android/competencia-cronometro.png" alt="Cronómetro de competencia" width="200">
</p>

## Importación y exportación

La importación abre un archivo mediante el selector de Android y procesa respaldos de csTimer (`.txt` o `.json`), CubeTime en formato JSON de csTimer y Twisty Timer (`.txt` o `.csv`). El análisis informa de sesiones o tiempos omitidos y utiliza identificadores deterministas para detectar sesiones ya importadas.

La exportación genera JSON de csTimer, CSV general o respaldo de Twisty Timer y permite elegir el destino mediante el selector de documentos de Android. Los formatos tienen restricciones de categorías y valores. La exportación de Twisty Timer omite categorías no compatibles y la de csTimer rechaza datos que no puede representar.

## Almacenamiento

En Android, las preferencias pequeñas se guardan en `SharedPreferences` privadas. Los datos grandes serializados se guardan como JSON en el almacenamiento interno de la aplicación, con escritura temporal y migración desde preferencias cuando corresponde. Las sesiones y las competencias tienen claves independientes. El almacenamiento implementado es local.

## Estructura y verificación

- [`androidApp/src/main/`](androidApp/src/main/) contiene la actividad, el manifiesto y los recursos Android.
- [`shared/src/commonMain/`](shared/src/commonMain/) contiene la interfaz, los modelos y la lógica de estadísticas, mezclas, importación y exportación.
- [`shared/src/androidMain/`](shared/src/androidMain/) contiene el almacenamiento y los selectores de archivos de Android.
- [`shared/src/commonTest/`](shared/src/commonTest/) y [`shared/src/androidHostTest/`](shared/src/androidHostTest/) contienen pruebas compartidas y de archivos de importación.

Las tareas de compilación y pruebas son `./gradlew :androidApp:assembleDebug` y `./gradlew :shared:testAndroidHostTest`. Requieren un entorno Android y JDK configurados.

## Limitaciones

- El simulador es una práctica local. Sus metas y resultados no son una competencia oficial ni se agregan a las sesiones normales.
- El selector de idioma se presenta como preferencia local y no cambia el idioma completo de la aplicación.
- La interoperabilidad depende de las categorías y valores admitidos por cada formato. Conviene revisar los avisos de importación y exportación.
