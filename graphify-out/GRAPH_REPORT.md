# Graph Report - CuvoTimer-kotlin  (2026-12-17)

## Corpus Check
- 143 files · ~203,232 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 51 file(s) not represented in the graph (top: .xml 25, .ttf 13, .bin 5)
- WARNING: 51 of 213 files seen (24%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3020 nodes · 12266 edges · 137 communities (89 shown, 48 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 629 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1f118707`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- InMemoryStorage
- .opacidad
- AjustesScreen.kt
- RubikViewModel.kt
- EstadisticasCronometro.kt
- App.kt
- IdiomaAjuste
- U64
- ImportadorTwistyTimer
- TicketCronometro.kt
- RubikUiState
- TarjetaHorizonte
- IconoPuzzle
- textoApp
- CancelacionJNI
- KeyValueStorage
- Rooms API and Rounds
- SocketFalso
- TemaApp.kt
- CompetenciaSimulada
- TarjetaArcade
- PlumonCronometro.kt
- CompetenciaViewModel
- CuentaViewModel
- ParidadAndroidTest.kt
- TimerState
- CuentaGoogle.kt
- Forma
- TarjetaRetro
- SalasViewModel
- TiempoDetalleContent
- TiempoDetalleSheet.kt
- DiarioEstadisticas.kt
- CoordenadasColor
- Ruta
- SalasApi.kt
- SalasViewModel.kt
- ExportadorTiempos.kt
- U32
- EstiloTicket.kt
- Generador3x3
- ListaTiemposScreen
- ImportarTiemposContent
- Room View Model Tests
- GeneradorFto
- CuentaAjustes.kt
- Sesion
- FuenteTimerAjuste
- Alinear
- FTOCore.cpp
- IdiomaAjuste
- TimerArea.kt
- CompetenciaScreen
- ListaTiemposScreen.kt
- formatoPromedio
- ConsultaCancelacion
- TamanoScramble
- TemaApp
- SquareOneCore.cpp
- .medir
- EstiloDiario.kt
- .newsprintGrain
- Cancelacion
- DiarioEstadisticasScreen
- CompetenciaBackHandler.android.kt
- Generadores6x6y7x7
- .inspeccionYResolucionUsanElRelojDelModeloSinUnaPantalla
- MemoriaSala
- grafica
- Generador4x4
- TerminalEstadisticasScreen
- Random
- ColorListoAjuste
- GeneradorFTO.kt
- CancelacionJNI
- Generador4x4.kt
- Plumón Share Cards
- CuvoTimer para Android
- NativeScramblers
- AppTab
- BloqueConfiguracion
- MezclasCiegasCore.cpp
- TimeCuberDomainTest.kt
- PlatformBridge.android.kt
- Puzzle Icon Drawing
- WebSocketListener
- Bloques
- LienzoTarjeta
- FuenteTimerAjuste
- TarjetaDiario
- Busqueda
- NativeScramblersTest
- ScrambleDiagramaCanvas.kt
- Generadores5x5Megaminx
- RubikViewModel
- Theme Preview Types
- GeneradorFto
- MetricaItem
- textoApp
- ScrambleGenerator
- SalasScreen
- AdaptiveCard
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
1. `textoApp()` - 196 edges
2. `Tiempo` - 170 edges
3. `SalasViewModel` - 87 edges
4. `RubikViewModel` - 82 edges
5. `PenalizacionTiempo` - 70 edges
6. `TemaVisual` - 63 edges
7. `TemaApp` - 61 edges
8. `FuenteTimerAjuste` - 58 edges
9. `CompetenciaScreen()` - 48 edges
10. `App()` - 48 edges

## Surprising Connections (you probably didn't know these)
- `desviacion()` --calls--> `formatoDosDecimales()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/domain/EstadisticasCalculator.kt → androidApp/src/main/kotlin/org/example/project/domain/FormatoTiempos.kt
- `compartirImagenPromedio()` --calls--> `TarjetaPlano`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/CompartirResultados.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaPlano.kt
- `compartirImagenTiempo()` --calls--> `TarjetaPlano`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/CompartirResultados.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaPlano.kt
- `TarjetaPlano` --calls--> `fuenteTimer()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaPlano.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaClasica.kt
- `compartirImagenPromedio()` --calls--> `TarjetaDiario`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/compartir/CompartirResultados.kt → androidApp/src/main/kotlin/org/example/project/ui/compartir/TarjetaDiario.kt

## Import Cycles
- None detected.

## Communities (137 total, 48 thin omitted)

### Community 0 - "InMemoryStorage"
Cohesion: 0.13
Nodes (6): InMemoryStorage, AjustesTemporizadorTest, IdiomaPreferenciaTest, ImportacionArchivosSinteticosTest, PaletasTemaTest, rubikDePrueba()

### Community 3 - "AjustesScreen.kt"
Cohesion: 0.11
Nodes (5): TemaVisual, EncabezadoClasico(), colorearScrambleDiario(), colorearScramblePlano(), colorearScrambleTicket()

### Community 4 - "RubikViewModel.kt"
Cohesion: 0.07
Nodes (6): CuentaUiState, GuardadoTextoViewModel, rememberGuardarTextoExportable(), GuardarTextoExportable, TextoExportable, RelojCronometro

### Community 5 - "EstadisticasCronometro.kt"
Cohesion: 0.18
Nodes (21): tiempoCompactoCronometro(), BurbujaRecientesClasico(), cronometroEnDosColumnas(), escalaMetricasCronometro(), EstadisticasCronometro(), EstadisticasCronometroNormal(), EstadisticasCronometroNormalPreview(), EstadisticasCronometroRetro() (+13 more)

### Community 7 - "App.kt"
Cohesion: 0.07
Nodes (13): AjustesSalaScreen(), NavegacionSala(), PestanaSala, AJUSTES, CRONOMETRO, ESTADISTICAS, TemaSala, CLARO (+5 more)

### Community 8 - "IdiomaAjuste"
Cohesion: 0.15
Nodes (3): AppAndroidPreview(), MainActivity, contextoConIdioma()

### Community 9 - "U64"
Cohesion: 0.13
Nodes (13): canonico(), clave_reduccion(), Distancias, forma(), HashHexagonos, Hexagonos, aristas, centros (+5 more)

### Community 10 - "ImportadorTwistyTimer"
Cohesion: 0.08
Nodes (14): FuenteImportacion, CS_TIMER, CUBE_TIMER, TWISTY_TIMER, generarUuidDeterminista(), ImportacionException, ImportacionTiempos, RegistroImportado (+6 more)

### Community 11 - "TicketCronometro.kt"
Cohesion: 0.10
Nodes (5): MotionSpecs, EstadoScramble, ERROR, LISTO, PREPARANDO

### Community 12 - "RubikUiState"
Cohesion: 0.07
Nodes (32): AppNormalNochePreview(), AppRetroClaroPreview(), AppRetroOscuroPreview(), AjustesConfig, PrecisionAjuste, CENTESIMAS, MILESIMAS, TimeCuberTheme() (+24 more)

### Community 13 - "TarjetaHorizonte"
Cohesion: 0.17
Nodes (3): rgb(), TarjetaHorizonte, TarjetaTerminal

### Community 14 - "IconoPuzzle"
Cohesion: 0.15
Nodes (20): contarCaracteresNombreSesion(), EventoOption, limitarNombreSesion(), PuzzleCatalog, PuzzleOption, generateUuid(), AdaptiveActionButton(), nombreEvento() (+12 more)

### Community 15 - "textoApp"
Cohesion: 0.19
Nodes (12): AutoFitRetroMetricValue(), DetallePromedioState, EncabezadoHorizonteEstadistico(), EstadisticasBodyNormal(), EstadisticasBodyRetro(), EstadisticasNormalPreview(), EstadisticasScreen(), ExtremoPromedioBadge() (+4 more)

### Community 16 - "CancelacionJNI"
Cohesion: 0.16
Nodes (7): cuvo_sq1_cargar(), CancelacionJNI, consulta, env, metodo, Java_org_example_project_domain_GeneradorSquareOne_cargarNativo(), Java_org_example_project_domain_GeneradorSquareOne_generarNativo()

### Community 17 - "KeyValueStorage"
Cohesion: 0.08
Nodes (4): AndroidKeyValueStorage, KeyValueStorage, KeyValueStorage, KeyValueStorage

### Community 18 - "Rooms API and Rounds"
Cohesion: 0.10
Nodes (12): CrearRondaSolicitud, EstadoRondaSolicitud, GestionAnfitrionSala, PaginaHistorialSala, ResultadoRondaSolicitud, RondaSala, SalaRespuestaInvalidaException, SalasApi (+4 more)

### Community 20 - "TemaApp.kt"
Cohesion: 0.12
Nodes (9): BloqueTema, PROGRESO, PROMEDIOS, RECORDS, RESUMEN, contrasteWcag(), EstiloBloqueTema, estiloCronometro() (+1 more)

### Community 21 - "CompetenciaSimulada"
Cohesion: 0.10
Nodes (23): CompetenciaSimulada, ConfiguracionCompetencia, FormatoCompetencia, AO5, MO3, marcaCompetencia(), MetaUltimoIntento, Asegurada (+15 more)

### Community 23 - "PlumonCronometro.kt"
Cohesion: 0.16
Nodes (7): BotonHorizonte(), FilaMetricasHorizonte(), HorizonteCronometro(), RecientesHorizonte(), SeparadorVerticalHorizonte(), BotonPlumon(), PlumonCronometro()

### Community 25 - "CompetenciaViewModel"
Cohesion: 0.18
Nodes (3): ArchivoCompetencias, CompetenciaUiState, CompetenciaViewModel

### Community 26 - "CuentaViewModel"
Cohesion: 0.05
Nodes (20): CuentaApi, CuentaApiException, CuentaDesafio, CuentaHttpApi, CuentaRespuestaInvalidaException, CuentaSesion, CuentaUsuario, RespuestaError (+12 more)

### Community 27 - "ParidadAndroidTest.kt"
Cohesion: 0.10
Nodes (14): formatoDosDecimales(), sesionesOrdenadas(), tiemposOrdenados(), CriterioSesiones, CANTIDAD, CATEGORIA, FECHA, CriterioTiempos (+6 more)

### Community 28 - "TimerState"
Cohesion: 0.13
Nodes (6): ScrambleService, Cola, TimerState, currentEpochMillis(), RubikScrambleFlowTest, KeyValueStorage

### Community 29 - "CuentaGoogle.kt"
Cohesion: 0.11
Nodes (5): App(), CuentaGoogleException, diagnosticarCuenta(), limpiarCredencialGoogle(), obtenerTokenGoogle()

### Community 30 - "Forma"
Cohesion: 0.08
Nodes (23): Forma, cima, corte, distancia, fondo, giros, paridad, Giro (+15 more)

### Community 32 - "SalasViewModel"
Cohesion: 0.11
Nodes (6): SalasViewModel, AvancePreparado, Conexion, ResultadoGuardado, ResultadoPendiente, SalaGuardada

### Community 33 - "TiempoDetalleContent"
Cohesion: 0.34
Nodes (9): ScrambleDiagramaCanvas(), TiempoDetalleArcade(), TiempoDetalleContent(), TiempoDetalleDiario(), TiempoDetalleIlustrado(), TiempoDetalleNormalPreview(), TiempoDetallePlano(), TiempoDetalleSheet() (+1 more)

### Community 35 - "DiarioEstadisticas.kt"
Cohesion: 0.17
Nodes (5): formatoUnDecimal(), clickableNoRipple(), staggeredEntrance(), tactilePressScale(), AppIcons

### Community 36 - "CoordenadasColor"
Cohesion: 0.20
Nodes (9): CoordenadasColor, colores_del_par, giros_pares, giros_simples, indices, mascaras_id, pares, mascaras() (+1 more)

### Community 37 - "Ruta"
Cohesion: 0.14
Nodes (12): Giro, Giro4, ancho, capa, codigo, eje, firma, Ruta (+4 more)

### Community 38 - "SalasApi.kt"
Cohesion: 0.08
Nodes (15): codigoSalaValido(), CrearSalaSolicitud, ErrorSalaRespuesta, EstadoSalaRemoto, esUltimoGanador(), jugadoresPorMedia(), jugadoresPorPuntos(), JugadorRondaSala (+7 more)

### Community 39 - "SalasViewModel.kt"
Cohesion: 0.13
Nodes (11): ResultadoRecienteSala, ConexionSala, CONECTADA, CONECTANDO, DESCONECTADA, RECONECTANDO, DetalleJugadorSala, FirmaRecientesSala (+3 more)

### Community 40 - "ExportadorTiempos.kt"
Cohesion: 0.18
Nodes (6): ExportacionException, ExportadorTiempos, FormatoExportacion, CS_TIMER, CSV, TWISTY_TIMER

### Community 41 - "U32"
Cohesion: 0.23
Nodes (7): CaminoCorto, bits, largo, conjugar(), inversa(), recolorear(), U32

### Community 42 - "EstiloTicket.kt"
Cohesion: 0.23
Nodes (22): crearPathBoletoCine(), crearPathBoletoDentado(), crearPathBoletoDentadoDoble(), crearPathBoletoPerforadoHorizontal(), crearPathBoletoPerforadoVertical(), crearPathTiraRifaHorizontal(), reciboDentadoDoble(), tarjetaBoletoCine() (+14 more)

### Community 43 - "Generador3x3"
Cohesion: 0.13
Nodes (8): Generador3x3, Bloque, Busqueda, Estado, Fase, Lector, Modelo, Rotacion

### Community 44 - "ListaTiemposScreen"
Cohesion: 0.27
Nodes (20): fechaHistorial(), DetalleTiemposPromedioContent(), InsigniaPenalizacionHistorial(), ListaTiemposNormalPreview(), ListaTiemposScreen(), TiempoGridArcadeCell(), TiempoGridDiarioCell(), TiempoGridNormalCard() (+12 more)

### Community 45 - "ImportarTiemposContent"
Cohesion: 0.29
Nodes (6): FilaFuenteRetro(), FilaResumenImportacion(), formatoEntero(), ImportarTiemposContent(), ImportarTiemposNormalPreview(), ImportarTiemposSheet()

### Community 46 - "Room View Model Tests"
Cohesion: 0.21
Nodes (3): ResultadoHistorialSala, SalasViewModelTest, ApiFalsa

### Community 47 - "GeneradorFto"
Cohesion: 0.19
Nodes (12): GeneradorFto, a, aristas, b, bloques, esquinas, fase1, fase2 (+4 more)

### Community 48 - "CuentaAjustes.kt"
Cohesion: 0.08
Nodes (40): BotonGoogle(), CuentaScreen(), ArcadeBotonPixelCircular(), ArcadeBotonTextoPixel(), ArcadeDivisorPellets(), ArcadeEncabezadoPellet(), ArcadeEtiquetaPixel(), arcadeParAcento() (+32 more)

### Community 49 - "Sesion"
Cohesion: 0.26
Nodes (11): Sesion, ExportarTiemposSheet(), SesionesNormalPreview(), SesionesScreen(), SesionRowArcadeCard(), SesionRowDiarioCard(), SesionRowNormalCard(), SesionRowPlanoCard() (+3 more)

### Community 50 - "FuenteTimerAjuste"
Cohesion: 0.11
Nodes (23): FuenteTimerAjuste, AVENIR_CONDENSED, AVENIR_NEXT, AVENIR_NEXT_MEDIA, DIN_ALTERNATE, DIN_CONDENSED, FUTURA, HELVETICA_FINA (+15 more)

### Community 51 - "Alinear"
Cohesion: 0.10
Nodes (20): Alinear, canonicas, CANT_SIM, giros_triplet, Posicion, bloques, centros, esquinas (+12 more)

### Community 52 - "FTOCore.cpp"
Cohesion: 0.09
Nodes (28): acortar(), aplicar(), Atajo, fin, inicio, pasos, Azar, buscarAtajo() (+20 more)

### Community 53 - "IdiomaAjuste"
Cohesion: 0.16
Nodes (12): IdiomaAjuste, CHINO_SIMPLIFICADO, CHINO_TRADICIONAL, ENGLISH, ESPANOL, FRANCES, PORTUGUES, SISTEMA (+4 more)

### Community 54 - "TimerArea.kt"
Cohesion: 0.08
Nodes (6): PreviewSampleData, circuloPlumon(), contornoTinta(), divisorPlumon(), marcoPlumon(), trazoPlumon()

### Community 55 - "CompetenciaScreen"
Cohesion: 0.14
Nodes (17): textoIntentoCompetencia(), textoMarcaCompetencia(), BotonCompetencia(), BotonIconoCompetencia(), CompetenciaScreen(), IntentosCompetencia(), BotonDialogoCompetencia(), DialogoResumenCompetencia() (+9 more)

### Community 56 - "ListaTiemposScreen.kt"
Cohesion: 0.08
Nodes (8): arcadeTextoContraste(), fondoArcade(), fondoPapelDiario(), fondoHorizonte(), fondoPlano(), planoTextoContraste(), fondoTicket(), ticketTextoContraste()

### Community 57 - "formatoPromedio"
Cohesion: 0.23
Nodes (7): formatoPromedio(), calcularPromediosSala(), DatoSala(), DetalleSala(), formatoSala(), TarjetaJugadorSala(), PromediosSalaTest

### Community 58 - "ConsultaCancelacion"
Cohesion: 0.20
Nodes (5): ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_GeneradorFTO_generarNativo()

### Community 59 - "TamanoScramble"
Cohesion: 0.15
Nodes (9): TamanoScramble, GRANDE, MEDIANO, PEQUENO, FuenteSelectorContent(), FuenteSelectorPreview(), FuenteSelectorSheet(), nombreFuente() (+1 more)

### Community 60 - "TemaApp"
Cohesion: 0.07
Nodes (33): TemaApp, ARENA, ATARDECER, AURORA, AZUL_NOCHE, BOSQUE, CARBON, CEREZA (+25 more)

### Community 61 - "SquareOneCore.cpp"
Cohesion: 0.08
Nodes (22): Giro, Giros, Pegatina, normal, punto, rotar(), Vector, acortar() (+14 more)

### Community 63 - "EstiloDiario.kt"
Cohesion: 0.21
Nodes (13): BarraPrensaRegistroDiario(), bordeRasgadoInferior(), DiarioBandaHalftone(), DiarioEncabezadoSeccion(), DiarioEtiquetaImpresa(), diarioParAcento(), DiarioSelloPrensa(), DiarioTopMasthead() (+5 more)

### Community 65 - "Cancelacion"
Cohesion: 0.40
Nodes (4): Cancelacion, cancelado, contexto, visitas

### Community 66 - "DiarioEstadisticasScreen"
Cohesion: 0.27
Nodes (7): AutoFitDiarioValue(), DiarioChipLeyenda(), DiarioEstadisticasScreen(), DiarioGridTarjetas(), DiarioTarjetaMetrica(), DiarioTarjetaResumenBand(), GraficoProgresoDiario()

### Community 68 - "Generadores6x6y7x7"
Cohesion: 0.23
Nodes (5): Generadores6x6y7x7, Cubo, SEIS, SIETE, Modelo

### Community 71 - "grafica"
Cohesion: 0.20
Nodes (6): grafica(), PuntoGrafica, GraficoProgresoCanvas(), GraficoProgresoPreview(), graduarEje(), GraficoProgresoPlumon()

### Community 72 - "Generador4x4"
Cohesion: 0.09
Nodes (22): Azar, Cancelacion, contexto, Cubo4, Estado4, Generador4x4, cierres, distancias (+14 more)

### Community 73 - "TerminalEstadisticasScreen"
Cohesion: 0.42
Nodes (7): AutoFitTerminalValue(), GraficoProgresoTerminal(), TerminalEstadisticasScreen(), TerminalHeroCell(), TerminalMatrixGrid(), TerminalMiniCell(), TerminalPaneHeader()

### Community 75 - "ColorListoAjuste"
Cohesion: 0.25
Nodes (6): ColorListoAjuste, AMARILLO, AZUL, MORADO, NARANJA, VERDE

### Community 77 - "CancelacionJNI"
Cohesion: 0.12
Nodes (8): cuvo_444_generar(), ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_Generador4x4_generarNativo(), Java_org_example_project_domain_GeneradorCiegas_ajusteNativo(), Java_org_example_project_domain_GeneradorCiegas_formatearNativo()

### Community 80 - "CuvoTimer para Android"
Cohesion: 0.05
Nodes (56): Android document picker, Backup format compatibility, Category restrictions on backup exports, Champion, finalist and eliminated outcomes, Competition rounds and target times, Deterministic imported session identifiers, Former androidApp activity module, Former Compose Multiplatform architecture (+48 more)

### Community 81 - "NativeScramblers"
Cohesion: 0.20
Nodes (5): NativeScramblers, EstadoEsquinas, MapaEsquinas, Modelo, Vec3

### Community 82 - "AppTab"
Cohesion: 0.33
Nodes (6): AppTab, AJUSTES, CRONOMETRO, ESTADISTICAS, SESIONES, TIEMPOS

### Community 89 - "MezclasCiegasCore.cpp"
Cohesion: 0.07
Nodes (27): Camino, cubo(), cuvo_bld_ajuste3(), cuvo_bld_formatear(), formatear(), Atajo, ajuste, camino (+19 more)

### Community 92 - "TimeCuberDomainTest.kt"
Cohesion: 0.15
Nodes (25): avg(), calcularAvg(), calcularMo3(), desviacion(), extremosDePromedio(), mediaTotal(), mejorTiempo(), mejorVentanaPB() (+17 more)

### Community 94 - "PlatformBridge.android.kt"
Cohesion: 0.10
Nodes (12): AndroidPlatformContext, appVersionString(), findActivity(), KeepScreenOnEffect(), leerTextoConLimite(), OcultarBarraEstado(), platformStorage(), rememberTextFilePicker() (+4 more)

### Community 95 - "Puzzle Icon Drawing"
Cohesion: 0.16
Nodes (10): buildCuadriculaPath(), buildFtoPath(), buildManoPath(), buildMegaminxPath(), buildOjoTachadoPath(), buildPyraminxPath(), buildSkewbPath(), buildSquare1Path() (+2 more)

### Community 99 - "Bloques"
Cohesion: 0.11
Nodes (14): Bloques, distancias, estados, giros, giros_forma, id_forma, ids, libre (+6 more)

### Community 101 - "FuenteTimerAjuste"
Cohesion: 0.15
Nodes (11): ExtremosPromedio, exportarTextoPromedio(), extremosParaCompartir(), formatoTiempo(), PenalizacionTiempo, DNF, MAS_DOS, NINGUNA (+3 more)

### Community 114 - "Busqueda"
Cohesion: 0.10
Nodes (26): aplicar(), Azar, Busqueda, camino, giroFinal, ordenCuadrado, segundaFase, cortable() (+18 more)

### Community 118 - "ScrambleDiagramaCanvas.kt"
Cohesion: 0.07
Nodes (24): FtoState, aplicarGirosTernarios(), CubeColorIndex, MegaminxState, NxNCubeState, PyraminxState, SkewbState, Square1State (+16 more)

### Community 124 - "RubikViewModel"
Cohesion: 0.08
Nodes (5): TemaRetro, CLARO, OSCURO, SISTEMA, RubikViewModel

### Community 126 - "Theme Preview Types"
Cohesion: 0.20
Nodes (10): TipoDisenoPreview, ARCADE, CLASICO, DIARIO, HORIZONTE, PLANO, PLUMON, RETRO (+2 more)

### Community 127 - "GeneradorFto"
Cohesion: 0.16
Nodes (10): Esquinas, estados, giros, ids, Final, anillos, distancias, giros (+2 more)

### Community 130 - "MetricaItem"
Cohesion: 0.12
Nodes (25): textoApp(), ArcadeEstadisticasScreen(), ArcadeHudConsoleOverview(), ArcadeHudSlot(), ArcadeLeaderboardCell(), ArcadeLeaderboardTable(), AutoFitArcadeValue(), GraficoProgresoArcade() (+17 more)

### Community 134 - "textoApp"
Cohesion: 0.20
Nodes (14): adaptiveSliderColors(), AjustesNormalPreview(), AjustesScreen(), BrutalOptionChip(), DisenoPreviewCard(), DivisorAdaptive(), EncabezadoAjustes(), FilaToggleAdaptive() (+6 more)

### Community 139 - "SalasScreen"
Cohesion: 0.38
Nodes (6): AccionSala(), CederAnfitrionSala(), CompetirScreen(), IconoSala(), OpcionCompetir(), SalasScreen()

### Community 148 - "AdaptiveCard"
Cohesion: 0.26
Nodes (18): AdaptiveBottomBar(), AdaptiveCard(), AdaptiveEmptyState(), AdaptiveSectionHeader(), AdaptiveSegmentedControl(), AdaptiveSwitch(), BloqueEstadisticoCard(), BrutalBox() (+10 more)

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
Cohesion: 0.09
Nodes (17): FuenteAjuste, FuenteScrambleAjuste, AVENIR_COMPACTA, AVENIR_NEXT, COURIER_NEW, COURIER_NEW_NEGRITA, HELVETICA_NEUE, MENLO (+9 more)

## Knowledge Gaps
- **328 isolated node(s):** `DESCONECTADA`, `CONECTANDO`, `CONECTADA`, `RECONECTANDO`, `Asegurada` (+323 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 636 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `textoApp()` connect `MetricaItem` to `AjustesScreen.kt`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `textoApp`, `App.kt`, `IdiomaAjuste`, `CommonComponents.kt`, `ImportadorTwistyTimer`, `TicketCronometro.kt`, `RubikUiState`, `SalasScreen`, `IconoPuzzle`, `textoApp`, `AdaptiveCard`, `CompetenciaSimulada`, `PlumonCronometro.kt`, `CompetenciaViewModel`, `CuentaViewModel`, `ParidadAndroidTest.kt`, `CuentaGoogle.kt`, `SalasViewModel`, `TiempoDetalleContent`, `TiempoDetalleSheet.kt`, `DiarioEstadisticas.kt`, `SalasViewModel.kt`, `ExportadorTiempos.kt`, `EstiloTicket.kt`, `ListaTiemposScreen`, `ImportarTiemposContent`, `Room View Model Tests`, `CuentaAjustes.kt`, `Sesion`, `IdiomaAjuste`, `TimerArea.kt`, `CompetenciaScreen`, `ListaTiemposScreen.kt`, `formatoPromedio`, `TamanoScramble`, `TemaApp`, `DiarioEstadisticasScreen`, `grafica`, `TerminalEstadisticasScreen`, `TimeCuberDomainTest.kt`, `PlatformBridge.android.kt`, `ScrambleDiagramaCanvas.kt`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Are the 30 inferred relationships involving `SalasViewModel` (e.g. with `.abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion()` and `.anfitrionConfiguraInspeccionDeLaSiguienteRondaSinCambiarLaActual()`) actually correct?**
  _`SalasViewModel` has 30 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DESCONECTADA`, `CONECTANDO`, `CONECTADA` to the rest of the system?**
  _328 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `InMemoryStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.12857142857142856 - nodes in this community are weakly interconnected._
- **Why does `Tiempo` connect `FuenteTimerAjuste` to `InMemoryStorage`, `.opacidad`, `MetricaItem`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `CommonComponents.kt`, `TicketCronometro.kt`, `RubikUiState`, `TarjetaHorizonte`, `IconoPuzzle`, `textoApp`, `CompetenciaSimulada`, `TarjetaArcade`, `InMemoryStorage`, `CompetenciaViewModel`, `ParidadAndroidTest.kt`, `TimerState`, `TarjetaRetro`, `SalasViewModel`, `TiempoDetalleContent`, `TiempoDetalleSheet.kt`, `DiarioEstadisticas.kt`, `SalasViewModel.kt`, `EstiloTicket.kt`, `ListaTiemposScreen`, `Sesion`, `FuenteTimerAjuste`, `TimerArea.kt`, `CompetenciaScreen`, `formatoPromedio`, `.medir`, `DiarioEstadisticasScreen`, `.inspeccionYResolucionUsanElRelojDelModeloSinUnaPantalla`, `grafica`, `TerminalEstadisticasScreen`, `Plumón Share Cards`, `TimeCuberDomainTest.kt`, `LienzoTarjeta`, `TarjetaDiario`, `ScrambleDiagramaCanvas.kt`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `AjustesScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10826210826210826 - nodes in this community are weakly interconnected._
- **Why does `SalasHttpApi` connect `Rooms API and Rounds` to `WebSocketListener`, `CuentaGoogle.kt`, `SalasApi.kt`, `App.kt`?**
  _High betweenness centrality (0.038) - this node is a cross-community bridge._