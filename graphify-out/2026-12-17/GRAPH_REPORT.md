# Graph Report - CuvoTimer-kotlin  (2026-12-17)

## Corpus Check
- 143 files · ~206,187 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 51 file(s) not represented in the graph (top: .xml 25, .ttf 13, .bin 5)
- WARNING: 51 of 213 files seen (24%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3055 nodes · 12484 edges · 132 communities (87 shown, 45 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 656 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `69f07ed9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- InMemoryStorage
- App
- .opacidad
- CommonComponents.kt
- RubikViewModel.kt
- EstadisticasCronometro.kt
- RubikUiState
- withcontext
- IdiomaAjuste
- U64
- ImportadorTwistyTimer
- AjustesScreen.kt
- EstiloPlano.kt
- TarjetaHorizonte
- LienzoTarjeta
- TarjetaDiario
- CancelacionJNI
- KeyValueStorage
- Rooms API and Rounds
- MetricaItem
- TemaApp.kt
- CompetenciaSimulada
- IconoPuzzle
- Sesion
- TarjetaArcade
- CuentaViewModel
- .medir
- TimerState
- CompetenciaViewModel
- Forma
- MainActivity.kt
- SalasViewModel
- AjustesSalaScreen
- AdaptiveCard
- App.kt
- CoordenadasColor
- Ruta
- CuentaSessionStore.kt
- CompetenciaScreen
- GuardarTextoExportable.android.kt
- ColorListoAjuste
- EstiloTicket.kt
- Generador3x3
- ListaTiemposScreen
- ImportarTiemposContent
- Room View Model Tests
- GeneradorFto
- DetalleSala
- U32
- CompartirResultados.kt
- Alinear
- FTOCore.cpp
- EstiloDiario.kt
- IdiomaApp.kt
- TimerArea.kt
- ListaTiemposScreen.kt
- BotonCompetencia
- ConsultaCancelacion
- AjustesScreen
- TemaApp
- SquareOneCore.cpp
- exportarTextoPromedio
- EstiloArcade.kt
- ArcadeEstadisticasScreen
- Cancelacion
- MarcoPlumon.kt
- AppIcons
- TarjetaTema
- NxNCubeState
- .ronda
- .newsprintGrain
- Generador4x4
- TerminalEstadisticasScreen
- Random
- EstadisticasBodyNormal
- TimeCuberDomainTest
- CancelacionJNI
- FtoState
- Plumón Share Cards
- CuvoTimer para Android
- NativeScramblers
- GeneradorSquareOne.kt
- TicketCronometro
- AjustesModelo.kt
- MezclasCiegasCore.cpp
- TimeCuberDomainTest.kt
- PlatformBridge.android.kt
- Puzzle Icon Drawing
- WebSocketListener
- Bloques
- .texto
- FuenteTimerAjuste
- Busqueda
- ScrambleDiagramaCanvas.kt
- Generadores5x5Megaminx
- RubikViewModel
- Theme Preview Types
- GeneradorFto
- Generador4x4.kt
- RondaSalaScreen
- Graphify Repository Instructions
- Barlow Font License
- Google Sans Font License
- Jost Font License
- Nunito Font License
- Silkscreen Font License
- GeneradorCiegas
- Launcher Icon Density Variants
- Apple Sign In Logo
- Google Sign In Logo
- Brush Stroke Texture
- XHDPI Circular Launcher Icon
- XHDPI Square Launcher Icon
- XXHDPI Circular Launcher Icon
- XXHDPI Square Launcher Icon
- XXXHDPI Circular Launcher Icon
- XXXHDPI Square Launcher Icon
- FuenteScrambleAjuste

## God Nodes (most connected - your core abstractions)
1. `textoApp()` - 200 edges
2. `Tiempo` - 170 edges
3. `SalasViewModel` - 111 edges
4. `RubikViewModel` - 82 edges
5. `PenalizacionTiempo` - 72 edges
6. `TemaVisual` - 63 edges
7. `TemaApp` - 61 edges
8. `FuenteTimerAjuste` - 58 edges
9. `ApiFalsa` - 57 edges
10. `SalasViewModelTest` - 56 edges

## Surprising Connections (you probably didn't know these)
- `desviacion()` --calls--> `formatoDosDecimales()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/domain/EstadisticasCalculator.kt → androidApp/src/main/kotlin/org/example/project/domain/FormatoTiempos.kt
- `PromediosSalaTest` --calls--> `JugadorRondaSala`  [INFERRED]
  androidApp/src/test/kotlin/org/example/project/salas/PromediosSalaTest.kt → androidApp/src/main/kotlin/org/example/project/salas/SalasApi.kt
- `compartirImagenPromedio()` --calls--> `TarjetaTerminal`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/CompartirResultados.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaTerminal.kt
- `compartirImagenTiempo()` --calls--> `TarjetaTerminal`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/CompartirResultados.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaTerminal.kt
- `TarjetaTerminal` --calls--> `fuenteTimer()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaTerminal.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaClasica.kt

## Import Cycles
- None detected.

## Communities (132 total, 45 thin omitted)

### Community 0 - "InMemoryStorage"
Cohesion: 0.11
Nodes (7): InMemoryStorage, AjustesTemporizadorTest, IdiomaPreferenciaTest, ImportacionArchivosSinteticosTest, PaletasTemaTest, ParidadAndroidTest, rubikDePrueba()

### Community 1 - "App"
Cohesion: 0.10
Nodes (6): App(), NetworkCallback, CuentaGoogleException, diagnosticarCuenta(), limpiarCredencialGoogle(), obtenerTokenGoogle()

### Community 4 - "RubikViewModel.kt"
Cohesion: 0.09
Nodes (4): PrecisionAjuste, CENTESIMAS, MILESIMAS, RelojCronometro

### Community 5 - "EstadisticasCronometro.kt"
Cohesion: 0.11
Nodes (23): tiempoCompactoCronometro(), BurbujaRecientesClasico(), cronometroEnDosColumnas(), escalaMetricasCronometro(), EstadisticasCronometro(), EstadisticasCronometroNormalPreview(), FilaMetricasNormal(), FilaMetricasRetroMenta() (+15 more)

### Community 6 - "RubikUiState"
Cohesion: 0.09
Nodes (26): AppNormalNochePreview(), AppRetroClaroPreview(), AppRetroOscuroPreview(), AjustesConfig, TimeCuberTheme(), ArcadeCronometro(), DivisorVerticalArcade(), RecientesArcadeCinta() (+18 more)

### Community 7 - "withcontext"
Cohesion: 0.18
Nodes (4): AndroidPlatformContext, appVersionString(), resolverNombreArchivo(), resolverTamanoArchivo()

### Community 8 - "IdiomaAjuste"
Cohesion: 0.16
Nodes (12): IdiomaAjuste, CHINO_SIMPLIFICADO, CHINO_TRADICIONAL, ENGLISH, ESPANOL, FRANCES, PORTUGUES, SISTEMA (+4 more)

### Community 9 - "U64"
Cohesion: 0.13
Nodes (13): canonico(), clave_reduccion(), Distancias, forma(), HashHexagonos, Hexagonos, aristas, centros (+5 more)

### Community 10 - "ImportadorTwistyTimer"
Cohesion: 0.05
Nodes (20): ExportacionException, ExportadorTiempos, FormatoExportacion, CS_TIMER, CSV, TWISTY_TIMER, FuenteImportacion, CS_TIMER (+12 more)

### Community 11 - "AjustesScreen.kt"
Cohesion: 0.11
Nodes (9): grafica(), formatoUnDecimal(), MotionSpecs, staggeredEntrance(), tactilePressScale(), EstadoScramble, ERROR, LISTO (+1 more)

### Community 12 - "EstiloPlano.kt"
Cohesion: 0.27
Nodes (14): colorearScramblePlano(), CotaSeccionPlano(), crearPathChaflan(), fondoPlano(), marcoCrucePlano(), placaChaflanPlano(), PlanoBotonAccion(), PlanoBotonHerramienta() (+6 more)

### Community 16 - "CancelacionJNI"
Cohesion: 0.16
Nodes (7): cuvo_sq1_cargar(), CancelacionJNI, consulta, env, metodo, Java_org_example_project_domain_GeneradorSquareOne_cargarNativo(), Java_org_example_project_domain_GeneradorSquareOne_generarNativo()

### Community 17 - "KeyValueStorage"
Cohesion: 0.08
Nodes (5): AndroidKeyValueStorage, platformStorage(), KeyValueStorage, KeyValueStorage, KeyValueStorage

### Community 18 - "Rooms API and Rounds"
Cohesion: 0.07
Nodes (29): codigoSalaValido(), CrearRondaSolicitud, CrearSalaSolicitud, ErrorSalaRespuesta, EstadoRondaSolicitud, EstadoSalaRemoto, esUltimoGanador(), GestionAnfitrionSala (+21 more)

### Community 19 - "MetricaItem"
Cohesion: 0.11
Nodes (22): AutoFitDiarioValue(), DiarioChipLeyenda(), DiarioEstadisticasScreen(), DiarioGridTarjetas(), DiarioTarjetaMetrica(), DiarioTarjetaResumenBand(), GraficoProgresoDiario(), MetricaItem (+14 more)

### Community 20 - "TemaApp.kt"
Cohesion: 0.13
Nodes (8): BloqueTema, PROGRESO, PROMEDIOS, RECORDS, RESUMEN, contrasteWcag(), EstiloBloqueTema, estiloCronometro()

### Community 21 - "CompetenciaSimulada"
Cohesion: 0.08
Nodes (34): CompetenciaSimulada, FormatoCompetencia, AO5, MO3, marcaCompetencia(), MetaUltimoIntento, Asegurada, Inalcanzable (+26 more)

### Community 22 - "IconoPuzzle"
Cohesion: 0.21
Nodes (16): contarCaracteresNombreSesion(), AdaptiveActionButton(), nombreEvento(), rememberAnimatedTemaVisual(), rememberBrutalPressOffset(), IconoPuzzle(), CrearSesionArcade(), CrearSesionContent() (+8 more)

### Community 23 - "Sesion"
Cohesion: 0.08
Nodes (28): formatoDosDecimales(), sesionesOrdenadas(), tiemposOrdenados(), CriterioSesiones, CANTIDAD, CATEGORIA, FECHA, CriterioTiempos (+20 more)

### Community 26 - "CuentaViewModel"
Cohesion: 0.08
Nodes (16): CuentaApi, CuentaApiException, CuentaDesafio, CuentaHttpApi, CuentaRespuestaInvalidaException, CuentaSesion, CuentaUsuario, RespuestaError (+8 more)

### Community 28 - "TimerState"
Cohesion: 0.13
Nodes (6): ScrambleService, Cola, TimerState, currentEpochMillis(), RubikScrambleFlowTest, KeyValueStorage

### Community 29 - "CompetenciaViewModel"
Cohesion: 0.12
Nodes (5): ConfiguracionCompetencia, ArchivoCompetencias, CompetenciaUiState, CompetenciaViewModel, CompetenciaPersistenciaTest

### Community 30 - "Forma"
Cohesion: 0.08
Nodes (23): Forma, cima, corte, distancia, fondo, giros, paridad, Giro (+15 more)

### Community 32 - "SalasViewModel"
Cohesion: 0.06
Nodes (17): CuentaSessionStore, ConexionSala, CONECTADA, CONECTANDO, DESCONECTADA, RECONECTANDO, DetalleJugadorSala, penalizacionResultadoSala() (+9 more)

### Community 33 - "AjustesSalaScreen"
Cohesion: 0.20
Nodes (8): AjustesSalaScreen(), TemaSala, CLARO, CRONOMETRO, OSCURO, PERSONALIZADO, SISTEMA, TituloAjusteSala()

### Community 34 - "AdaptiveCard"
Cohesion: 0.21
Nodes (22): ConfiguracionCompetenciaScreen(), finalidadMeta(), AdaptiveBottomBar(), AdaptiveCard(), AdaptiveEmptyState(), AdaptiveIconButton(), AdaptiveSectionHeader(), AdaptiveSegmentedControl() (+14 more)

### Community 35 - "App.kt"
Cohesion: 0.06
Nodes (12): CompetenciaBackHandler(), AppTab, AJUSTES, CRONOMETRO, ESTADISTICAS, SESIONES, TIEMPOS, NavegacionSala() (+4 more)

### Community 36 - "CoordenadasColor"
Cohesion: 0.20
Nodes (9): CoordenadasColor, colores_del_par, giros_pares, giros_simples, indices, mascaras_id, pares, mascaras() (+1 more)

### Community 37 - "Ruta"
Cohesion: 0.14
Nodes (12): Giro, Giro4, ancho, capa, codigo, eje, firma, Ruta (+4 more)

### Community 38 - "CuentaSessionStore.kt"
Cohesion: 0.09
Nodes (4): CuentaKeystoreSessionStore, CuentaSesionIlegibleException, CuentaSessionStoreException, CuentaSessionStore

### Community 39 - "CompetenciaScreen"
Cohesion: 0.13
Nodes (21): BotonGoogle(), CuentaScreen(), ArcadeTopHeader(), CompetenciaScreen(), AdaptiveTopBar(), BotonTextoSuperior(), DiarioTopMasthead(), PlanoTopHeader() (+13 more)

### Community 40 - "GuardarTextoExportable.android.kt"
Cohesion: 0.21
Nodes (4): GuardadoTextoViewModel, rememberGuardarTextoExportable(), GuardarTextoExportable, TextoExportable

### Community 41 - "ColorListoAjuste"
Cohesion: 0.29
Nodes (6): ColorListoAjuste, AMARILLO, AZUL, MORADO, NARANJA, VERDE

### Community 42 - "EstiloTicket.kt"
Cohesion: 0.22
Nodes (22): colorearScrambleTicket(), crearPathBoletoCine(), crearPathBoletoDentado(), crearPathBoletoDentadoDoble(), crearPathBoletoPerforadoHorizontal(), crearPathBoletoPerforadoVertical(), fondoTicket(), reciboDentadoDoble() (+14 more)

### Community 43 - "Generador3x3"
Cohesion: 0.15
Nodes (8): Generador3x3, Bloque, Busqueda, Estado, Fase, Lector, Modelo, Rotacion

### Community 44 - "ListaTiemposScreen"
Cohesion: 0.19
Nodes (33): Tiempo, textoApp(), fechaHistorial(), DetalleTiemposPromedioContent(), ScrambleDiagramaCanvas(), estadoClasificacion(), InsigniaPenalizacionHistorial(), ListaTiemposNormalPreview() (+25 more)

### Community 45 - "ImportarTiemposContent"
Cohesion: 0.29
Nodes (6): FilaFuenteRetro(), FilaResumenImportacion(), formatoEntero(), ImportarTiemposContent(), ImportarTiemposNormalPreview(), ImportarTiemposSheet()

### Community 46 - "Room View Model Tests"
Cohesion: 0.20
Nodes (3): SalasViewModelTest, ApiFalsa, MemoriaSala

### Community 47 - "GeneradorFto"
Cohesion: 0.19
Nodes (12): GeneradorFto, a, aristas, b, bloques, esquinas, fase1, fase2 (+4 more)

### Community 48 - "DetalleSala"
Cohesion: 0.32
Nodes (4): DatoSala(), DetalleSala(), formatoSala(), TarjetaJugadorSala()

### Community 49 - "U32"
Cohesion: 0.23
Nodes (7): CaminoCorto, bits, largo, conjugar(), inversa(), recolorear(), U32

### Community 50 - "CompartirResultados.kt"
Cohesion: 0.33
Nodes (7): compartirArchivo(), compartirImagenPromedio(), compartirImagenTiempo(), compartirTextoPromedio(), guardarImagen(), guardarTarjetaRenderizada(), ResultadosFileProvider

### Community 51 - "Alinear"
Cohesion: 0.10
Nodes (20): Alinear, canonicas, CANT_SIM, giros_triplet, Posicion, bloques, centros, esquinas (+12 more)

### Community 52 - "FTOCore.cpp"
Cohesion: 0.09
Nodes (28): acortar(), aplicar(), Atajo, fin, inicio, pasos, Azar, buscarAtajo() (+20 more)

### Community 53 - "EstiloDiario.kt"
Cohesion: 0.18
Nodes (16): TemaVisual, BarraPrensaRegistroDiario(), bordeRasgadoInferior(), colorearScrambleDiario(), DiarioBandaHalftone(), DiarioEncabezadoSeccion(), DiarioEtiquetaImpresa(), diarioParAcento() (+8 more)

### Community 55 - "TimerArea.kt"
Cohesion: 0.05
Nodes (3): DivisorAdaptive(), PreviewSampleData, EncabezadoClasico()

### Community 56 - "ListaTiemposScreen.kt"
Cohesion: 0.08
Nodes (6): arcadeTextoContraste(), flechaOrden(), DiarioDragHandle(), fondoHorizonte(), marcoPlumon(), ticketTextoContraste()

### Community 57 - "BotonCompetencia"
Cohesion: 0.38
Nodes (3): BotonCompetencia(), BotonIconoCompetencia(), IntentosCompetencia()

### Community 58 - "ConsultaCancelacion"
Cohesion: 0.20
Nodes (5): ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_GeneradorFTO_generarNativo()

### Community 59 - "AjustesScreen"
Cohesion: 0.09
Nodes (23): CuentaUiState, TamanoScramble, GRANDE, MEDIANO, PEQUENO, adaptiveSliderColors(), AjustesNormalPreview(), AjustesScreen() (+15 more)

### Community 60 - "TemaApp"
Cohesion: 0.07
Nodes (28): TemaApp, ARENA, ATARDECER, AURORA, AZUL_NOCHE, BOSQUE, CARBON, CEREZA (+20 more)

### Community 61 - "SquareOneCore.cpp"
Cohesion: 0.08
Nodes (22): Giro, Giros, Pegatina, normal, punto, rotar(), Vector, acortar() (+14 more)

### Community 63 - "EstiloArcade.kt"
Cohesion: 0.18
Nodes (14): ArcadeBotonPixelCircular(), ArcadeBotonTextoPixel(), ArcadeDivisorPellets(), ArcadeEncabezadoPellet(), ArcadeEtiquetaPixel(), arcadeParAcento(), botonCirculoPixelFondo(), colorearScrambleArcade() (+6 more)

### Community 64 - "ArcadeEstadisticasScreen"
Cohesion: 0.29
Nodes (7): ArcadeEstadisticasScreen(), ArcadeHudConsoleOverview(), ArcadeHudSlot(), ArcadeLeaderboardCell(), ArcadeLeaderboardTable(), AutoFitArcadeValue(), GraficoProgresoArcade()

### Community 65 - "Cancelacion"
Cohesion: 0.40
Nodes (4): Cancelacion, cancelado, contexto, visitas

### Community 66 - "MarcoPlumon.kt"
Cohesion: 0.30
Nodes (4): circuloPlumon(), contornoTinta(), divisorPlumon(), trazoPlumon()

### Community 68 - "TarjetaTema"
Cohesion: 0.39
Nodes (5): MiniaturaTema(), TarjetaTema(), TemaSelectorContent(), TemaSelectorNormalEnglishPreview(), TemaSelectorSheet()

### Community 72 - "Generador4x4"
Cohesion: 0.09
Nodes (22): Azar, Cancelacion, contexto, Cubo4, Estado4, Generador4x4, cierres, distancias (+14 more)

### Community 73 - "TerminalEstadisticasScreen"
Cohesion: 0.42
Nodes (7): AutoFitTerminalValue(), GraficoProgresoTerminal(), TerminalEstadisticasScreen(), TerminalHeroCell(), TerminalMatrixGrid(), TerminalMiniCell(), TerminalPaneHeader()

### Community 74 - "Random"
Cohesion: 0.15
Nodes (3): GeneradorPyraminx, NativeScramblersTest, Random

### Community 75 - "EstadisticasBodyNormal"
Cohesion: 0.11
Nodes (15): PuntoGrafica, AutoFitRetroMetricValue(), EncabezadoHorizonteEstadistico(), EstadisticasBodyNormal(), EstadisticasBodyRetro(), EstadisticasNormalPreview(), ExtremoPromedioBadge(), GridNormalDosColumnas() (+7 more)

### Community 77 - "CancelacionJNI"
Cohesion: 0.12
Nodes (8): cuvo_444_generar(), ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_Generador4x4_generarNativo(), Java_org_example_project_domain_GeneradorCiegas_ajusteNativo(), Java_org_example_project_domain_GeneradorCiegas_formatearNativo()

### Community 80 - "CuvoTimer para Android"
Cohesion: 0.05
Nodes (56): Android document picker, Backup format compatibility, Category restrictions on backup exports, Champion, finalist and eliminated outcomes, Competition rounds and target times, Deterministic imported session identifiers, Former androidApp activity module, Former Compose Multiplatform architecture (+48 more)

### Community 81 - "NativeScramblers"
Cohesion: 0.17
Nodes (5): NativeScramblers, EstadoEsquinas, MapaEsquinas, Modelo, Vec3

### Community 84 - "TicketCronometro"
Cohesion: 0.16
Nodes (9): CuponAccionHeader(), DivisorPunteadoCupon(), DivisorVerticalBoleto(), SlotBoletoCronometro(), TicketCronometro(), TiraRifaRecientesTicket(), EtiquetaRecordCronometro(), TimerArea() (+1 more)

### Community 89 - "MezclasCiegasCore.cpp"
Cohesion: 0.07
Nodes (27): Camino, cubo(), cuvo_bld_ajuste3(), cuvo_bld_formatear(), formatear(), Atajo, ajuste, camino (+19 more)

### Community 92 - "TimeCuberDomainTest.kt"
Cohesion: 0.14
Nodes (28): avg(), calcularAvg(), calcularMo3(), desviacion(), extremosDePromedio(), mediaTotal(), mejorTiempo(), mejorVentanaPB() (+20 more)

### Community 94 - "PlatformBridge.android.kt"
Cohesion: 0.13
Nodes (7): findActivity(), KeepScreenOnEffect(), leerTextoConLimite(), OcultarBarraEstado(), rememberTextFilePicker(), SystemBarsEffect(), ArchivoTextoSeleccionado

### Community 95 - "Puzzle Icon Drawing"
Cohesion: 0.17
Nodes (10): buildCuadriculaPath(), buildFtoPath(), buildManoPath(), buildMegaminxPath(), buildOjoTachadoPath(), buildPyraminxPath(), buildSkewbPath(), buildSquare1Path() (+2 more)

### Community 97 - "WebSocketListener"
Cohesion: 0.13
Nodes (5): ConexionSocketSala, SalasApiException, ConexionSocketSala, WebSocketListener, SalasSocketListener

### Community 99 - "Bloques"
Cohesion: 0.11
Nodes (14): Bloques, distancias, estados, giros, giros_forma, id_forma, ids, libre (+6 more)

### Community 101 - "FuenteTimerAjuste"
Cohesion: 0.10
Nodes (25): ExtremosPromedio, extremosParaCompartir(), formatoTiempo(), FuenteTimerAjuste, AVENIR_CONDENSED, AVENIR_NEXT, AVENIR_NEXT_MEDIA, DIN_ALTERNATE (+17 more)

### Community 114 - "Busqueda"
Cohesion: 0.10
Nodes (26): aplicar(), Azar, Busqueda, camino, giroFinal, ordenCuadrado, segundaFase, cortable() (+18 more)

### Community 118 - "ScrambleDiagramaCanvas.kt"
Cohesion: 0.13
Nodes (20): aplicarGirosTernarios(), CubeColorIndex, MegaminxState, PyraminxState, SkewbState, Square1State, CaraMegaminx, drawEstadoDiagrama() (+12 more)

### Community 121 - "Generadores5x5Megaminx"
Cohesion: 0.11
Nodes (7): EstadoPegatinasScramble, Generadores5x5Megaminx, Generadores6x6y7x7, Cubo, SEIS, SIETE, Modelo

### Community 124 - "RubikViewModel"
Cohesion: 0.08
Nodes (5): TemaRetro, CLARO, OSCURO, SISTEMA, RubikViewModel

### Community 126 - "Theme Preview Types"
Cohesion: 0.20
Nodes (10): TipoDisenoPreview, ARCADE, CLASICO, DIARIO, HORIZONTE, PLANO, PLUMON, RETRO (+2 more)

### Community 127 - "GeneradorFto"
Cohesion: 0.16
Nodes (10): Esquinas, estados, giros, ids, Final, anillos, distancias, giros (+2 more)

### Community 139 - "RondaSalaScreen"
Cohesion: 0.38
Nodes (6): AccionSala(), CederAnfitrionSala(), CompetirScreen(), IconoSala(), OpcionCompetir(), SalasScreen()

### Community 150 - "Graphify Repository Instructions"
Cohesion: 0.40
Nodes (5): AST-only graph refresh after code changes, Graph-first structural lookup, Graphify repository instructions, Project knowledge graph, Wiki navigation

### Community 157 - "Barlow Font License"
Cohesion: 0.40
Nodes (3): Barlow, Barlow font license, SIL Open Font License 1.1

### Community 158 - "Google Sans Font License"
Cohesion: 0.40
Nodes (3): Google Sans, Google Sans font license, SIL Open Font License 1.1

### Community 159 - "Jost Font License"
Cohesion: 0.40
Nodes (3): Jost, Jost font license, SIL Open Font License 1.1

### Community 160 - "Nunito Font License"
Cohesion: 0.40
Nodes (3): Nunito, Nunito font license, SIL Open Font License 1.1

### Community 161 - "Silkscreen Font License"
Cohesion: 0.40
Nodes (3): SIL Open Font License 1.1, Silkscreen, Silkscreen font license

### Community 168 - "Launcher Icon Density Variants"
Cohesion: 0.50
Nodes (4): HDPI rounded-square Android launcher icon, HDPI circular Android launcher icon, MDPI rounded-square Android launcher icon, MDPI circular Android launcher icon

### Community 197 - "FuenteScrambleAjuste"
Cohesion: 0.12
Nodes (16): FuenteScrambleAjuste, AVENIR_COMPACTA, AVENIR_NEXT, COURIER_NEW, COURIER_NEW_NEGRITA, HELVETICA_NEUE, MENLO, MENLO_NEGRITA (+8 more)

## Knowledge Gaps
- **328 isolated node(s):** `DESCONECTADA`, `CONECTANDO`, `CONECTADA`, `RECONECTANDO`, `DNF` (+323 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 632 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **45 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `textoApp()` connect `ListaTiemposScreen` to `App`, `CommonComponents.kt`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `RubikUiState`, `withcontext`, `IdiomaAjuste`, `ImportadorTwistyTimer`, `AjustesScreen.kt`, `RondaSalaScreen`, `MetricaItem`, `CompetenciaSimulada`, `IconoPuzzle`, `Sesion`, `CuentaViewModel`, `CompetenciaViewModel`, `SalasViewModel`, `AjustesSalaScreen`, `AdaptiveCard`, `App.kt`, `CompetenciaScreen`, `ImportarTiemposContent`, `Room View Model Tests`, `DetalleSala`, `IdiomaApp.kt`, `TimerArea.kt`, `ListaTiemposScreen.kt`, `AjustesScreen`, `ArcadeEstadisticasScreen`, `TarjetaTema`, `.ronda`, `TerminalEstadisticasScreen`, `EstadisticasBodyNormal`, `TicketCronometro`, `TimeCuberDomainTest.kt`, `WebSocketListener`, `ScrambleDiagramaCanvas.kt`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Are the 45 inferred relationships involving `SalasViewModel` (e.g. with `.abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion()` and `.anfitrionConfiguraInspeccionDeLaSiguienteRondaSinCambiarLaActual()`) actually correct?**
  _`SalasViewModel` has 45 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DESCONECTADA`, `CONECTANDO`, `CONECTADA` to the rest of the system?**
  _328 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `InMemoryStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.11097560975609756 - nodes in this community are weakly interconnected._
- **Why does `Tiempo` connect `ListaTiemposScreen` to `InMemoryStorage`, `.opacidad`, `CommonComponents.kt`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `RubikUiState`, `AjustesScreen.kt`, `TarjetaHorizonte`, `LienzoTarjeta`, `TarjetaDiario`, `MetricaItem`, `CompetenciaSimulada`, `Sesion`, `InMemoryStorage`, `TarjetaArcade`, `.medir`, `TimerState`, `CompetenciaViewModel`, `SalasViewModel`, `CompartirResultados.kt`, `TimerArea.kt`, `ListaTiemposScreen.kt`, `BotonCompetencia`, `exportarTextoPromedio`, `ArcadeEstadisticasScreen`, `TerminalEstadisticasScreen`, `EstadisticasBodyNormal`, `TimeCuberDomainTest`, `Plumón Share Cards`, `TicketCronometro`, `TimeCuberDomainTest.kt`, `.texto`, `FuenteTimerAjuste`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `App` be split into smaller, more focused modules?**
  _Cohesion score 0.09846153846153846 - nodes in this community are weakly interconnected._
- **Why does `TemaApp` connect `TemaApp` to `InMemoryStorage`, `AjustesSalaScreen`, `App.kt`, `TarjetaTema`, `CommonComponents.kt`, `RubikUiState`, `EstadisticasCronometro.kt`, `RubikViewModel.kt`, `AjustesScreen.kt`, `TemaApp.kt`, `AjustesModelo.kt`, `ScrambleDiagramaCanvas.kt`, `TimerArea.kt`, `ListaTiemposScreen.kt`, `InMemoryStorage`, `AjustesScreen`, `RubikViewModel`, `Puzzle Icon Drawing`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._