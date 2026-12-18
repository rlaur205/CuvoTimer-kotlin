# Graph Report - CuvoTimer-kotlin  (2026-12-17)

## Corpus Check
- 143 files · ~206,347 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 51 file(s) not represented in the graph (top: .xml 25, .ttf 13, .bin 5)
- WARNING: 51 of 213 files seen (24%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3056 nodes · 12487 edges · 137 communities (96 shown, 41 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 648 edges (avg confidence: 0.84)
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
- ExportadorTiempos.kt
- IdiomaAjuste
- U64
- ImportadorTwistyTimer
- TicketCronometro.kt
- CrearSesionSheet.kt
- TarjetaHorizonte
- TarjetaRetro
- TarjetaDiario
- CancelacionJNI
- KeyValueStorage
- Rooms API and Rounds
- DiarioEstadisticasScreen
- TemaApp.kt
- CompetenciaSimulada
- IconoPuzzle
- ModeloTiempos.kt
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
- CuentaSessionStore
- CompetenciaScreen
- Sesion
- ColorListoAjuste
- EstiloTicket.kt
- Generador3x3
- ListaTiemposScreen
- ImportarTiemposContent
- Room View Model Tests
- GeneradorFto
- DetalleSala
- Square1State
- CompartirResultados.kt
- Alinear
- FTOCore.cpp
- rememberHalftoneDotBrush
- ParidadAndroidTest.kt
- TimerArea.kt
- ListaTiemposScreen.kt
- BotonCompetencia
- ConsultaCancelacion
- AjustesScreen
- TemaApp
- SquareOneCore.cpp
- FuenteTimerAjuste
- DiarioEstadisticas.kt
- textoApp
- Cancelacion
- MarcoPlumon.kt
- CuentaAjustes.kt
- PlumonCronometro.kt
- NxNCubeState
- SocketFalso
- TiempoDetalleContent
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
- Generadores6x6y7x7
- GeneradorSquareOne.kt
- Composable
- AjustesModelo.kt
- GraficoProgresoCanvas
- formatoPromedio
- MezclasCiegasCore.cpp
- PlanoEstadisticasScreen
- EstadoScramble
- TimeCuberDomainTest.kt
- FormatoCronometroTest.kt
- PlatformBridge.android.kt
- Puzzle Icon Drawing
- PrecisionAjuste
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
3. `SalasViewModel` - 112 edges
4. `RubikViewModel` - 82 edges
5. `PenalizacionTiempo` - 72 edges
6. `TemaVisual` - 63 edges
7. `TemaApp` - 61 edges
8. `ApiFalsa` - 58 edges
9. `FuenteTimerAjuste` - 58 edges
10. `SalasViewModelTest` - 57 edges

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

## Communities (137 total, 41 thin omitted)

### Community 0 - "InMemoryStorage"
Cohesion: 0.12
Nodes (7): InMemoryStorage, AjustesTemporizadorTest, IdiomaPreferenciaTest, ImportacionArchivosSinteticosTest, PaletasTemaTest, rubikDePrueba(), KeyValueStorage

### Community 1 - "App"
Cohesion: 0.10
Nodes (6): App(), NetworkCallback, CuentaGoogleException, diagnosticarCuenta(), limpiarCredencialGoogle(), obtenerTokenGoogle()

### Community 3 - "CommonComponents.kt"
Cohesion: 0.07
Nodes (11): ArcadeBotonPixelCircular(), ArcadeBotonTextoPixel(), ArcadeDivisorPellets(), ArcadeEncabezadoPellet(), ArcadeEtiquetaPixel(), botonCirculoPixelFondo(), crearPathCirculoPixel(), crearPathPixelRect() (+3 more)

### Community 4 - "RubikViewModel.kt"
Cohesion: 0.06
Nodes (7): ConexionSala, CONECTADA, CONECTANDO, DESCONECTADA, RECONECTANDO, penalizacionResultadoSala(), RelojCronometro

### Community 5 - "EstadisticasCronometro.kt"
Cohesion: 0.25
Nodes (18): tiempoCompactoCronometro(), BloqueEstadisticoCard(), BurbujaRecientesClasico(), cronometroEnDosColumnas(), escalaMetricasCronometro(), EstadisticasCronometro(), EstadisticasCronometroNormal(), EstadisticasCronometroNormalPreview() (+10 more)

### Community 6 - "RubikUiState"
Cohesion: 0.08
Nodes (31): mejorTiempo(), peorTiempo(), ArcadeCronometro(), DivisorVerticalArcade(), RecientesArcadeCinta(), SlotMarcadorArcade(), CronometroScreen(), DiarioCeldaResumen() (+23 more)

### Community 7 - "ExportadorTiempos.kt"
Cohesion: 0.12
Nodes (6): ExportacionException, ExportadorTiempos, FormatoExportacion, CS_TIMER, CSV, TWISTY_TIMER

### Community 8 - "IdiomaAjuste"
Cohesion: 0.16
Nodes (12): IdiomaAjuste, CHINO_SIMPLIFICADO, CHINO_TRADICIONAL, ENGLISH, ESPANOL, FRANCES, PORTUGUES, SISTEMA (+4 more)

### Community 9 - "U64"
Cohesion: 0.12
Nodes (16): CaminoCorto, bits, largo, canonico(), clave_reduccion(), Distancias, forma(), HashHexagonos (+8 more)

### Community 10 - "ImportadorTwistyTimer"
Cohesion: 0.10
Nodes (14): FuenteImportacion, CS_TIMER, CUBE_TIMER, TWISTY_TIMER, generarUuidDeterminista(), ImportacionException, ImportacionTiempos, RegistroImportado (+6 more)

### Community 12 - "CrearSesionSheet.kt"
Cohesion: 0.08
Nodes (13): BloqueConfiguracion(), colorearScramblePlano(), CotaSeccionPlano(), crearPathChaflan(), marcoCrucePlano(), placaChaflanPlano(), PlanoBotonAccion(), PlanoBotonHerramienta() (+5 more)

### Community 16 - "CancelacionJNI"
Cohesion: 0.16
Nodes (7): cuvo_sq1_cargar(), CancelacionJNI, consulta, env, metodo, Java_org_example_project_domain_GeneradorSquareOne_cargarNativo(), Java_org_example_project_domain_GeneradorSquareOne_generarNativo()

### Community 17 - "KeyValueStorage"
Cohesion: 0.07
Nodes (6): AndroidKeyValueStorage, resolverNombreArchivo(), KeyValueStorage, CompetenciaUiState, KeyValueStorage, KeyValueStorage

### Community 18 - "Rooms API and Rounds"
Cohesion: 0.06
Nodes (30): codigoSalaValido(), CrearRondaSolicitud, CrearSalaSolicitud, ErrorSalaRespuesta, EstadoRondaSolicitud, EstadoSalaRemoto, esUltimoGanador(), GestionAnfitrionSala (+22 more)

### Community 19 - "DiarioEstadisticasScreen"
Cohesion: 0.27
Nodes (7): AutoFitDiarioValue(), DiarioChipLeyenda(), DiarioEstadisticasScreen(), DiarioGridTarjetas(), DiarioTarjetaMetrica(), DiarioTarjetaResumenBand(), GraficoProgresoDiario()

### Community 21 - "CompetenciaSimulada"
Cohesion: 0.08
Nodes (35): CompetenciaSimulada, ConfiguracionCompetencia, FormatoCompetencia, AO5, MO3, marcaCompetencia(), MetaUltimoIntento, Asegurada (+27 more)

### Community 22 - "IconoPuzzle"
Cohesion: 0.20
Nodes (17): contarCaracteresNombreSesion(), PuzzleOption, BrutalOptionChip(), AdaptiveActionButton(), rememberAnimatedTemaVisual(), rememberBrutalPressOffset(), IconoPuzzle(), CrearSesionArcade() (+9 more)

### Community 23 - "ModeloTiempos.kt"
Cohesion: 0.11
Nodes (14): CriterioSesiones, CANTIDAD, CATEGORIA, FECHA, CriterioTiempos, FECHA, TIEMPO, EventoOption (+6 more)

### Community 26 - "CuentaViewModel"
Cohesion: 0.05
Nodes (20): CuentaApi, CuentaApiException, CuentaDesafio, CuentaHttpApi, CuentaRespuestaInvalidaException, CuentaSesion, CuentaUsuario, RespuestaError (+12 more)

### Community 28 - "TimerState"
Cohesion: 0.16
Nodes (5): ScrambleService, Cola, TimerState, currentEpochMillis(), RubikScrambleFlowTest

### Community 29 - "CompetenciaViewModel"
Cohesion: 0.18
Nodes (3): ArchivoCompetencias, CompetenciaViewModel, CompetenciaPersistenciaTest

### Community 30 - "Forma"
Cohesion: 0.08
Nodes (23): Forma, cima, corte, distancia, fondo, giros, paridad, Giro (+15 more)

### Community 31 - "MainActivity.kt"
Cohesion: 0.14
Nodes (3): AppAndroidPreview(), MainActivity, contextoConIdioma()

### Community 32 - "SalasViewModel"
Cohesion: 0.08
Nodes (8): SalasUiState, SalasViewModel, AvancePreparado, SalasSocketListener, Conexion, ResultadoGuardado, ResultadoPendiente, SalaGuardada

### Community 33 - "AjustesSalaScreen"
Cohesion: 0.13
Nodes (13): AjustesSalaScreen(), NavegacionSala(), PestanaSala, AJUSTES, CRONOMETRO, ESTADISTICAS, TemaSala, CLARO (+5 more)

### Community 34 - "AdaptiveCard"
Cohesion: 0.27
Nodes (16): AdaptiveCard(), AdaptiveEmptyState(), AdaptiveSegmentedControl(), AdaptiveSwitch(), BrutalBox(), BrutalCard(), BrutalCenteredTagDivider(), BrutalIconBadge() (+8 more)

### Community 35 - "App.kt"
Cohesion: 0.07
Nodes (15): AppNormalNochePreview(), AppRetroClaroPreview(), AppRetroOscuroPreview(), AjustesConfig, AjustesNormalPreview(), CompetenciaBackHandler(), AdaptiveBottomBar(), AppTab (+7 more)

### Community 36 - "CoordenadasColor"
Cohesion: 0.20
Nodes (9): CoordenadasColor, colores_del_par, giros_pares, giros_simples, indices, mascaras_id, pares, mascaras() (+1 more)

### Community 37 - "Ruta"
Cohesion: 0.14
Nodes (12): Giro, Giro4, ancho, capa, codigo, eje, firma, Ruta (+4 more)

### Community 39 - "CompetenciaScreen"
Cohesion: 0.14
Nodes (22): BotonGoogle(), CuentaScreen(), ArcadeTopHeader(), CompetenciaScreen(), AdaptiveIconButton(), AdaptiveTopBar(), BotonTextoSuperior(), DiarioSelloPrensa() (+14 more)

### Community 40 - "Sesion"
Cohesion: 0.26
Nodes (11): Sesion, ExportarTiemposSheet(), SesionesNormalPreview(), SesionesScreen(), SesionRowArcadeCard(), SesionRowDiarioCard(), SesionRowNormalCard(), SesionRowPlanoCard() (+3 more)

### Community 41 - "ColorListoAjuste"
Cohesion: 0.20
Nodes (6): ColorListoAjuste, AMARILLO, AZUL, MORADO, NARANJA, VERDE

### Community 42 - "EstiloTicket.kt"
Cohesion: 0.24
Nodes (19): crearPathBoletoCine(), crearPathBoletoDentado(), crearPathBoletoDentadoDoble(), crearPathBoletoPerforadoHorizontal(), crearPathBoletoPerforadoVertical(), reciboDentadoDoble(), tarjetaBoletoCine(), tarjetaBoletoDentado() (+11 more)

### Community 43 - "Generador3x3"
Cohesion: 0.11
Nodes (9): Generador3x3, Bloque, Busqueda, Estado, Fase, Lector, Modelo, Rotacion (+1 more)

### Community 44 - "ListaTiemposScreen"
Cohesion: 0.28
Nodes (19): fechaHistorial(), InsigniaPenalizacionHistorial(), ListaTiemposNormalPreview(), ListaTiemposScreen(), TiempoGridArcadeCell(), TiempoGridDiarioCell(), TiempoGridNormalCard(), TiempoGridPlanoCell() (+11 more)

### Community 45 - "ImportarTiemposContent"
Cohesion: 0.29
Nodes (6): FilaFuenteRetro(), FilaResumenImportacion(), formatoEntero(), ImportarTiemposContent(), ImportarTiemposNormalPreview(), ImportarTiemposSheet()

### Community 46 - "Room View Model Tests"
Cohesion: 0.15
Nodes (3): SalasViewModelTest, ApiFalsa, MemoriaSala

### Community 47 - "GeneradorFto"
Cohesion: 0.11
Nodes (19): Cancelacion, contexto, Estado, aristas, centros_a, centros_b, esquinas, GeneradorFto (+11 more)

### Community 48 - "DetalleSala"
Cohesion: 0.29
Nodes (3): DatoSala(), formatoSala(), TarjetaJugadorSala()

### Community 49 - "Square1State"
Cohesion: 0.24
Nodes (5): aplicarGirosTernarios(), CubeColorIndex, PyraminxState, SkewbState, Square1State

### Community 50 - "CompartirResultados.kt"
Cohesion: 0.44
Nodes (7): compartirArchivo(), compartirImagenPromedio(), compartirImagenTiempo(), compartirTextoPromedio(), guardarImagen(), guardarTarjetaRenderizada(), ResultadosFileProvider

### Community 51 - "Alinear"
Cohesion: 0.09
Nodes (24): Alinear, canonicas, CANT_SIM, giros_triplet, Posicion, bloques, centros, esquinas (+16 more)

### Community 52 - "FTOCore.cpp"
Cohesion: 0.10
Nodes (24): acortar(), aplicar(), Atajo, fin, inicio, pasos, Azar, buscarAtajo() (+16 more)

### Community 53 - "rememberHalftoneDotBrush"
Cohesion: 0.21
Nodes (9): BarraPrensaRegistroDiario(), bordeRasgadoInferior(), DiarioBandaHalftone(), DiarioPatternCache, marcasCortePrensa(), MastheadDobleReglaDiario(), ranuraPunteadaDiario(), rememberHalftoneDotBrush() (+1 more)

### Community 54 - "ParidadAndroidTest.kt"
Cohesion: 0.21
Nodes (5): formatoDosDecimales(), sesionesOrdenadas(), tiemposOrdenados(), OrdenLista, ParidadAndroidTest

### Community 55 - "TimerArea.kt"
Cohesion: 0.06
Nodes (4): EncabezadoAjustes(), AdaptiveSectionHeader(), DiarioEncabezadoSeccion(), TerminalPaneHeader()

### Community 56 - "ListaTiemposScreen.kt"
Cohesion: 0.11
Nodes (16): TemaVisual, arcadeTextoContraste(), colorearScrambleArcade(), fondoArcade(), PreviewSampleData, colorearScrambleDiario(), DiarioEtiquetaImpresa(), fondoPapelDiario() (+8 more)

### Community 57 - "BotonCompetencia"
Cohesion: 0.38
Nodes (3): BotonCompetencia(), BotonIconoCompetencia(), IntentosCompetencia()

### Community 58 - "ConsultaCancelacion"
Cohesion: 0.15
Nodes (5): ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_GeneradorFTO_generarNativo()

### Community 59 - "AjustesScreen"
Cohesion: 0.09
Nodes (22): CuentaUiState, TamanoScramble, GRANDE, MEDIANO, PEQUENO, GuardarTextoExportable, adaptiveSliderColors(), AjustesScreen() (+14 more)

### Community 60 - "TemaApp"
Cohesion: 0.07
Nodes (33): TemaApp, ARENA, ATARDECER, AURORA, AZUL_NOCHE, BOSQUE, CARBON, CEREZA (+25 more)

### Community 61 - "SquareOneCore.cpp"
Cohesion: 0.08
Nodes (21): Pegatina, normal, punto, rotar(), Vector, acortar(), agregar(), Atajo (+13 more)

### Community 62 - "FuenteTimerAjuste"
Cohesion: 0.12
Nodes (16): FuenteTimerAjuste, AVENIR_CONDENSED, AVENIR_NEXT, AVENIR_NEXT_MEDIA, DIN_ALTERNATE, DIN_CONDENSED, FUTURA, HELVETICA_FINA (+8 more)

### Community 63 - "DiarioEstadisticas.kt"
Cohesion: 0.15
Nodes (6): grafica(), formatoUnDecimal(), arcadeParAcento(), staggeredEntrance(), tactilePressScale(), diarioParAcento()

### Community 64 - "textoApp"
Cohesion: 0.14
Nodes (18): textoApp(), HistorialCompetenciasScreen(), ArcadeEstadisticasScreen(), ArcadeHudConsoleOverview(), ArcadeHudSlot(), ArcadeLeaderboardCell(), ArcadeLeaderboardTable(), AutoFitArcadeValue() (+10 more)

### Community 65 - "Cancelacion"
Cohesion: 0.40
Nodes (4): Cancelacion, cancelado, contexto, visitas

### Community 66 - "MarcoPlumon.kt"
Cohesion: 0.30
Nodes (4): circuloPlumon(), contornoTinta(), divisorPlumon(), trazoPlumon()

### Community 67 - "CuentaAjustes.kt"
Cohesion: 0.12
Nodes (6): DivisorAdaptive(), flechaOrden(), DiarioDragHandle(), AppIcons, PlanoDivisorTecnico(), TicketDivisorPunteado()

### Community 68 - "PlumonCronometro.kt"
Cohesion: 0.24
Nodes (5): BotonHorizonte(), FilaMetricasHorizonte(), HorizonteCronometro(), RecientesHorizonte(), SeparadorVerticalHorizonte()

### Community 71 - "TiempoDetalleContent"
Cohesion: 0.35
Nodes (10): ScrambleDiagramaCanvas(), TiempoDetalleArcade(), TiempoDetalleContent(), TiempoDetalleDiario(), TiempoDetalleIlustrado(), TiempoDetalleNormalPreview(), TiempoDetallePlano(), TiempoDetalleSheet() (+2 more)

### Community 72 - "Generador4x4"
Cohesion: 0.09
Nodes (22): Azar, Cancelacion, contexto, Cubo4, Estado4, Generador4x4, cierres, distancias (+14 more)

### Community 73 - "TerminalEstadisticasScreen"
Cohesion: 0.42
Nodes (7): AutoFitTerminalValue(), GraficoProgresoTerminal(), TerminalEstadisticasScreen(), TerminalHeroCell(), TerminalMatrixGrid(), TerminalMiniCell(), TerminalPaneHeader()

### Community 75 - "EstadisticasBodyNormal"
Cohesion: 0.15
Nodes (20): BloqueTema, PROGRESO, PROMEDIOS, RECORDS, RESUMEN, EstiloBloqueTema, AutoFitRetroMetricValue(), DetallePromedioState (+12 more)

### Community 77 - "CancelacionJNI"
Cohesion: 0.14
Nodes (9): cuvo_444_generar(), cuvo_bld_ajuste3(), ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_Generador4x4_generarNativo(), Java_org_example_project_domain_GeneradorCiegas_ajusteNativo() (+1 more)

### Community 80 - "CuvoTimer para Android"
Cohesion: 0.05
Nodes (56): Android document picker, Backup format compatibility, Category restrictions on backup exports, Champion, finalist and eliminated outcomes, Competition rounds and target times, Deterministic imported session identifiers, Former androidApp activity module, Former Compose Multiplatform architecture (+48 more)

### Community 81 - "NativeScramblers"
Cohesion: 0.18
Nodes (5): NativeScramblers, EstadoEsquinas, MapaEsquinas, Modelo, Vec3

### Community 82 - "Generadores6x6y7x7"
Cohesion: 0.23
Nodes (5): Generadores6x6y7x7, Cubo, SEIS, SIETE, Modelo

### Community 83 - "GeneradorSquareOne.kt"
Cohesion: 0.11
Nodes (3): GeneradorFTO, GeneradorSquareOne, ScrambleGenerator

### Community 84 - "Composable"
Cohesion: 0.32
Nodes (4): CuponAccionHeader(), DivisorPunteadoCupon(), DivisorVerticalBoleto(), SlotBoletoCronometro()

### Community 86 - "GraficoProgresoCanvas"
Cohesion: 0.20
Nodes (5): PuntoGrafica, GraficoProgresoCanvas(), GraficoProgresoPreview(), graduarEje(), GraficoProgresoPlumon()

### Community 87 - "formatoPromedio"
Cohesion: 0.47
Nodes (4): formatoPromedio(), calcularPromediosSala(), DetalleSala(), PromediosSalaTest

### Community 89 - "MezclasCiegasCore.cpp"
Cohesion: 0.07
Nodes (26): Camino, cubo(), cuvo_bld_formatear(), formatear(), Atajo, ajuste, camino, cierre (+18 more)

### Community 90 - "PlanoEstadisticasScreen"
Cohesion: 0.38
Nodes (6): CuadranteMetricaPlano(), GraficoProgresoPlano(), PlanoEstadisticasScreen(), PlanoGridRecords(), PlanoResumenCuadrantes(), PlanoTablaPromedios()

### Community 91 - "EstadoScramble"
Cohesion: 0.33
Nodes (5): EstadoMezcla(), EstadoScramble, ERROR, LISTO, PREPARANDO

### Community 92 - "TimeCuberDomainTest.kt"
Cohesion: 0.20
Nodes (18): avg(), calcularAvg(), calcularMo3(), desviacion(), extremosDePromedio(), ExtremosPromedio, mediaTotal(), mejorVentanaPB() (+10 more)

### Community 94 - "PlatformBridge.android.kt"
Cohesion: 0.07
Nodes (14): GuardadoTextoViewModel, rememberGuardarTextoExportable(), AndroidPlatformContext, appVersionString(), findActivity(), KeepScreenOnEffect(), leerTextoConLimite(), OcultarBarraEstado() (+6 more)

### Community 95 - "Puzzle Icon Drawing"
Cohesion: 0.12
Nodes (9): buildCuadriculaPath(), buildFtoPath(), buildManoPath(), buildMegaminxPath(), buildOjoTachadoPath(), buildPyraminxPath(), buildSkewbPath(), buildSquare1Path() (+1 more)

### Community 96 - "PrecisionAjuste"
Cohesion: 0.50
Nodes (3): PrecisionAjuste, CENTESIMAS, MILESIMAS

### Community 97 - "WebSocketListener"
Cohesion: 0.13
Nodes (5): ConexionSocketSala, SalasApiException, ConexionSocketSala, WebSocketListener, SalasSocketListener

### Community 99 - "Bloques"
Cohesion: 0.11
Nodes (13): Bloques, distancias, estados, giros, giros_forma, id_forma, ids, libre (+5 more)

### Community 100 - ".texto"
Cohesion: 0.14
Nodes (3): LienzoTarjeta, TarjetaTerminal, TarjetaTicket

### Community 101 - "FuenteTimerAjuste"
Cohesion: 0.16
Nodes (11): extremosParaCompartir(), formatoTiempo(), PenalizacionTiempo, DNF, MAS_DOS, NINGUNA, Tiempo, reconstruirTiempoSala() (+3 more)

### Community 114 - "Busqueda"
Cohesion: 0.11
Nodes (25): aplicar(), Azar, Busqueda, camino, giroFinal, ordenCuadrado, segundaFase, cortable() (+17 more)

### Community 118 - "ScrambleDiagramaCanvas.kt"
Cohesion: 0.20
Nodes (15): MegaminxState, CaraMegaminx, drawEstadoDiagrama(), drawFtoNet(), drawMegaminxNet(), drawNxNNet(), drawPentagonFace(), drawPyraFace() (+7 more)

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
Cohesion: 0.35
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
- **328 isolated node(s):** `DESCONECTADA`, `CONECTANDO`, `CONECTADA`, `RECONECTANDO`, `Asegurada` (+323 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 638 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `textoApp()` connect `textoApp` to `App`, `CommonComponents.kt`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `RubikUiState`, `ExportadorTiempos.kt`, `IdiomaAjuste`, `ImportadorTwistyTimer`, `TicketCronometro.kt`, `CrearSesionSheet.kt`, `RondaSalaScreen`, `DiarioEstadisticasScreen`, `CompetenciaSimulada`, `IconoPuzzle`, `ModeloTiempos.kt`, `CuentaViewModel`, `CompetenciaViewModel`, `MainActivity.kt`, `SalasViewModel`, `AjustesSalaScreen`, `App.kt`, `CompetenciaScreen`, `Sesion`, `ListaTiemposScreen`, `ImportarTiemposContent`, `Room View Model Tests`, `DetalleSala`, `TimerArea.kt`, `ListaTiemposScreen.kt`, `AjustesScreen`, `TemaApp`, `DiarioEstadisticas.kt`, `CuentaAjustes.kt`, `PlumonCronometro.kt`, `TiempoDetalleContent`, `TerminalEstadisticasScreen`, `EstadisticasBodyNormal`, `GraficoProgresoCanvas`, `formatoPromedio`, `PlanoEstadisticasScreen`, `EstadoScramble`, `PlatformBridge.android.kt`, `WebSocketListener`, `ScrambleDiagramaCanvas.kt`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **Are the 46 inferred relationships involving `SalasViewModel` (e.g. with `.abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion()` and `.alReabrirLaRondaRecuperaElResultadoOficialSinReenviarlo()`) actually correct?**
  _`SalasViewModel` has 46 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DESCONECTADA`, `CONECTANDO`, `CONECTADA` to the rest of the system?**
  _328 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `InMemoryStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.12012012012012012 - nodes in this community are weakly interconnected._
- **Why does `Tiempo` connect `FuenteTimerAjuste` to `InMemoryStorage`, `.opacidad`, `CommonComponents.kt`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `RubikUiState`, `TarjetaHorizonte`, `TarjetaRetro`, `TarjetaDiario`, `KeyValueStorage`, `DiarioEstadisticasScreen`, `CompetenciaSimulada`, `ModeloTiempos.kt`, `InMemoryStorage`, `TarjetaArcade`, `.medir`, `TimerState`, `CompetenciaViewModel`, `SalasViewModel`, `Sesion`, `ListaTiemposScreen`, `CompartirResultados.kt`, `ParidadAndroidTest.kt`, `TimerArea.kt`, `ListaTiemposScreen.kt`, `BotonCompetencia`, `DiarioEstadisticas.kt`, `textoApp`, `TiempoDetalleContent`, `TerminalEstadisticasScreen`, `EstadisticasBodyNormal`, `TimeCuberDomainTest`, `Plumón Share Cards`, `GraficoProgresoCanvas`, `formatoPromedio`, `LienzoTarjeta.kt`, `PlanoEstadisticasScreen`, `TimeCuberDomainTest.kt`, `FormatoCronometroTest.kt`, `.texto`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `App` be split into smaller, more focused modules?**
  _Cohesion score 0.09846153846153846 - nodes in this community are weakly interconnected._
- **Why does `PenalizacionTiempo` connect `FuenteTimerAjuste` to `CommonComponents.kt`, `RubikViewModel.kt`, `ExportadorTiempos.kt`, `ImportadorTwistyTimer`, `TicketCronometro.kt`, `TarjetaHorizonte`, `TarjetaDiario`, `CompetenciaSimulada`, `ModeloTiempos.kt`, `InMemoryStorage`, `TarjetaArcade`, `.medir`, `TimerState`, `CompetenciaViewModel`, `SalasViewModel`, `ListaTiemposScreen`, `Room View Model Tests`, `ParidadAndroidTest.kt`, `TimerArea.kt`, `ListaTiemposScreen.kt`, `DiarioEstadisticas.kt`, `PlumonCronometro.kt`, `TimeCuberDomainTest`, `TimeCuberDomainTest.kt`, `FormatoCronometroTest.kt`, `.texto`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._