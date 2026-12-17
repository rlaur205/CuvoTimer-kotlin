# Graph Report - CuvoTimer-kotlin  (2026-12-17)

## Corpus Check
- 143 files · ~203,228 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 51 file(s) not represented in the graph (top: .xml 25, .ttf 13, .bin 5)
- WARNING: 51 of 213 files seen (24%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3020 nodes · 12272 edges · 126 communities (86 shown, 40 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 635 edges (avg confidence: 0.84)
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
- CommonComponents.kt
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
- HorizonteCronometro.kt
- CompetenciaViewModel
- CuentaViewModel
- Sesion
- TimerState
- CuentaGoogle.kt
- Forma
- TarjetaRetro
- SalasViewModel
- TiempoDetalleContent
- TimeCuberDomainTest
- EstadisticasScreen.kt
- CoordenadasColor
- Ruta
- .valorIndividual
- AjustesModelo.kt
- PrecisionAjuste
- U32
- EstiloTicket.kt
- Generador3x3
- ListaTiemposScreen
- ImportarTiemposContent
- Room View Model Tests
- GeneradorFto
- CompetenciaScreen
- DetalleSala
- FuenteTimerAjuste
- Alinear
- FTOCore.cpp
- TicketCronometro
- AppIcons
- BotonCompetencia
- ListaTiemposScreen.kt
- formatoPromedio
- ConsultaCancelacion
- FtoState
- TemaApp
- SquareOneCore.cpp
- TarjetaTema
- rememberHalftoneDotBrush
- .newsprintGrain
- Cancelacion
- TemaSala
- CompetenciaBackHandler.android.kt
- NxNCubeState
- Generador4x4
- CancelacionJNI
- Plumón Share Cards
- CuvoTimer para Android
- NativeScramblers
- MezclasCiegasCore.cpp
- TimeCuberDomainTest.kt
- PlatformBridge.android.kt
- Puzzle Icon Drawing
- WebSocketListener
- Bloques
- LienzoTarjeta
- FuenteTimerAjuste
- .texto
- Busqueda
- Random
- ScrambleDiagramaCanvas.kt
- Generadores5x5Megaminx
- RubikViewModel
- Theme Preview Types
- GeneradorFto
- MetricaItem
- textoApp
- GeneradorSquareOne.kt
- SalasScreen
- EstiloArcade.kt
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
9. `App()` - 48 edges
10. `CompetenciaScreen()` - 48 edges

## Surprising Connections (you probably didn't know these)
- `desviacion()` --calls--> `formatoDosDecimales()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/domain/EstadisticasCalculator.kt → androidApp/src/main/kotlin/org/example/project/domain/FormatoTiempos.kt
- `AppAndroidPreview()` --calls--> `App()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/MainActivity.kt → androidApp/src/main/kotlin/org/example/project/App.kt
- `PromediosSalaTest` --calls--> `JugadorRondaSala`  [INFERRED]
  androidApp/src/test/kotlin/org/example/project/salas/PromediosSalaTest.kt → androidApp/src/main/kotlin/org/example/project/salas/SalasApi.kt
- `validarPaginaHistorial()` --calls--> `SalaRespuestaInvalidaException`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/salas/SalasViewModel.kt → androidApp/src/main/kotlin/org/example/project/salas/SalasApi.kt
- `AjustesSalaScreen()` --calls--> `CederAnfitrionSala()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/salas/AjustesSalaScreen.kt → androidApp/src/main/kotlin/org/example/project/ui/salas/SalasScreen.kt

## Import Cycles
- None detected.

## Communities (126 total, 40 thin omitted)

### Community 0 - "InMemoryStorage"
Cohesion: 0.12
Nodes (7): InMemoryStorage, AjustesTemporizadorTest, IdiomaPreferenciaTest, ImportacionArchivosSinteticosTest, PaletasTemaTest, rubikDePrueba(), KeyValueStorage

### Community 3 - "AjustesScreen.kt"
Cohesion: 0.07
Nodes (9): TemaVisual, fondoArcade(), BotonTextoSuperior(), EncabezadoClasico(), clickableNoRipple(), bordeRasgadoInferior(), fondoPapelDiario(), recortePrensaDiario() (+1 more)

### Community 4 - "RubikViewModel.kt"
Cohesion: 0.07
Nodes (8): CuentaUiState, ColorListoAjuste, AMARILLO, AZUL, MORADO, NARANJA, VERDE, RelojCronometro

### Community 5 - "EstadisticasCronometro.kt"
Cohesion: 0.18
Nodes (21): tiempoCompactoCronometro(), BloqueEstadisticoCard(), BurbujaRecientesClasico(), cronometroEnDosColumnas(), escalaMetricasCronometro(), EstadisticasCronometro(), EstadisticasCronometroNormal(), EstadisticasCronometroNormalPreview() (+13 more)

### Community 6 - "CommonComponents.kt"
Cohesion: 0.10
Nodes (13): CotaSeccionPlano(), crearPathChaflan(), marcoCrucePlano(), placaChaflanPlano(), PlanoBotonAccion(), PlanoBotonHerramienta(), planoCapaColor(), planoCapaFondo() (+5 more)

### Community 7 - "App.kt"
Cohesion: 0.07
Nodes (24): App(), AppNormalNochePreview(), AppRetroClaroPreview(), AppRetroOscuroPreview(), diagnosticarCuenta(), limpiarCredencialGoogle(), obtenerTokenGoogle(), KeepScreenOnEffect() (+16 more)

### Community 8 - "IdiomaAjuste"
Cohesion: 0.07
Nodes (15): AppAndroidPreview(), MainActivity, IdiomaAjuste, CHINO_SIMPLIFICADO, CHINO_TRADICIONAL, ENGLISH, ESPANOL, FRANCES (+7 more)

### Community 9 - "U64"
Cohesion: 0.13
Nodes (13): canonico(), clave_reduccion(), Distancias, forma(), HashHexagonos, Hexagonos, aristas, centros (+5 more)

### Community 10 - "ImportadorTwistyTimer"
Cohesion: 0.08
Nodes (14): FuenteImportacion, CS_TIMER, CUBE_TIMER, TWISTY_TIMER, generarUuidDeterminista(), ImportacionException, ImportacionTiempos, RegistroImportado (+6 more)

### Community 11 - "TicketCronometro.kt"
Cohesion: 0.07
Nodes (6): PreviewSampleData, MotionSpecs, EstadoScramble, ERROR, LISTO, PREPARANDO

### Community 12 - "RubikUiState"
Cohesion: 0.09
Nodes (22): AjustesConfig, AjustesNormalPreview(), CronometroNormalSinScramblePreview(), CronometroScreen(), EstadoMezcla(), DiarioCeldaResumen(), DiarioCronometro(), DiarioOrnamentoPrensa() (+14 more)

### Community 14 - "IconoPuzzle"
Cohesion: 0.25
Nodes (15): contarCaracteresNombreSesion(), AdaptiveActionButton(), nombreEvento(), rememberBrutalPressOffset(), IconoPuzzle(), CrearSesionArcade(), CrearSesionContent(), CrearSesionDiario() (+7 more)

### Community 15 - "textoApp"
Cohesion: 0.13
Nodes (17): textoApp(), AutoFitRetroMetricValue(), DetalleTiemposPromedioContent(), EncabezadoHorizonteEstadistico(), EstadisticasBodyNormal(), EstadisticasBodyRetro(), EstadisticasNormalPreview(), EstadisticasScreen() (+9 more)

### Community 16 - "CancelacionJNI"
Cohesion: 0.16
Nodes (7): cuvo_sq1_cargar(), CancelacionJNI, consulta, env, metodo, Java_org_example_project_domain_GeneradorSquareOne_cargarNativo(), Java_org_example_project_domain_GeneradorSquareOne_generarNativo()

### Community 17 - "KeyValueStorage"
Cohesion: 0.07
Nodes (8): TamanoScramble, GRANDE, MEDIANO, PEQUENO, AndroidKeyValueStorage, KeyValueStorage, KeyValueStorage, KeyValueStorage

### Community 18 - "Rooms API and Rounds"
Cohesion: 0.07
Nodes (25): codigoSalaValido(), CrearRondaSolicitud, CrearSalaSolicitud, ErrorSalaRespuesta, EstadoRondaSolicitud, EstadoSalaRemoto, esUltimoGanador(), GestionAnfitrionSala (+17 more)

### Community 20 - "TemaApp.kt"
Cohesion: 0.13
Nodes (8): BloqueTema, PROGRESO, PROMEDIOS, RECORDS, RESUMEN, contrasteWcag(), EstiloBloqueTema, estiloCronometro()

### Community 21 - "CompetenciaSimulada"
Cohesion: 0.09
Nodes (33): CompetenciaSimulada, ConfiguracionCompetencia, FormatoCompetencia, AO5, MO3, marcaCompetencia(), MetaUltimoIntento, Asegurada (+25 more)

### Community 23 - "HorizonteCronometro.kt"
Cohesion: 0.33
Nodes (5): BotonHorizonte(), FilaMetricasHorizonte(), HorizonteCronometro(), RecientesHorizonte(), SeparadorVerticalHorizonte()

### Community 25 - "CompetenciaViewModel"
Cohesion: 0.13
Nodes (4): ArchivoCompetencias, CompetenciaUiState, CompetenciaViewModel, CompetenciaPersistenciaTest

### Community 26 - "CuentaViewModel"
Cohesion: 0.05
Nodes (21): CuentaApi, CuentaApiException, CuentaDesafio, CuentaHttpApi, CuentaRespuestaInvalidaException, CuentaSesion, CuentaUsuario, RespuestaError (+13 more)

### Community 27 - "Sesion"
Cohesion: 0.05
Nodes (36): ExportacionException, ExportadorTiempos, FormatoExportacion, CS_TIMER, CSV, TWISTY_TIMER, formatoDosDecimales(), sesionesOrdenadas() (+28 more)

### Community 28 - "TimerState"
Cohesion: 0.16
Nodes (5): ScrambleService, Cola, TimerState, currentEpochMillis(), RubikScrambleFlowTest

### Community 30 - "Forma"
Cohesion: 0.08
Nodes (23): Forma, cima, corte, distancia, fondo, giros, paridad, Giro (+15 more)

### Community 32 - "SalasViewModel"
Cohesion: 0.05
Nodes (19): ConexionSala, CONECTADA, CONECTANDO, DESCONECTADA, RECONECTANDO, DetalleJugadorSala, FirmaRecientesSala, firmaRecientesSala() (+11 more)

### Community 33 - "TiempoDetalleContent"
Cohesion: 0.28
Nodes (10): rememberAnimatedTemaVisual(), ScrambleDiagramaCanvas(), TiempoDetalleArcade(), TiempoDetalleContent(), TiempoDetalleDiario(), TiempoDetalleIlustrado(), TiempoDetalleNormalPreview(), TiempoDetallePlano() (+2 more)

### Community 35 - "EstadisticasScreen.kt"
Cohesion: 0.15
Nodes (11): grafica(), PuntoGrafica, formatoUnDecimal(), arcadeParAcento(), crearPathCirculoPixel(), staggeredEntrance(), tactilePressScale(), diarioParAcento() (+3 more)

### Community 36 - "CoordenadasColor"
Cohesion: 0.20
Nodes (9): CoordenadasColor, colores_del_par, giros_pares, giros_simples, indices, mascaras_id, pares, mascaras() (+1 more)

### Community 37 - "Ruta"
Cohesion: 0.14
Nodes (12): Giro, Giro4, ancho, capa, codigo, eje, firma, Ruta (+4 more)

### Community 40 - "PrecisionAjuste"
Cohesion: 0.50
Nodes (3): PrecisionAjuste, CENTESIMAS, MILESIMAS

### Community 41 - "U32"
Cohesion: 0.23
Nodes (7): CaminoCorto, bits, largo, conjugar(), inversa(), recolorear(), U32

### Community 42 - "EstiloTicket.kt"
Cohesion: 0.19
Nodes (23): colorearScrambleTicket(), crearPathBoletoCine(), crearPathBoletoDentado(), crearPathBoletoDentadoDoble(), crearPathBoletoPerforadoHorizontal(), crearPathBoletoPerforadoVertical(), crearPathTiraRifaHorizontal(), reciboDentadoDoble() (+15 more)

### Community 43 - "Generador3x3"
Cohesion: 0.15
Nodes (8): Generador3x3, Bloque, Busqueda, Estado, Fase, Lector, Modelo, Rotacion

### Community 44 - "ListaTiemposScreen"
Cohesion: 0.28
Nodes (19): fechaHistorial(), InsigniaPenalizacionHistorial(), ListaTiemposNormalPreview(), ListaTiemposScreen(), TiempoGridArcadeCell(), TiempoGridDiarioCell(), TiempoGridNormalCard(), TiempoGridPlanoCell() (+11 more)

### Community 45 - "ImportarTiemposContent"
Cohesion: 0.29
Nodes (6): FilaFuenteRetro(), FilaResumenImportacion(), formatoEntero(), ImportarTiemposContent(), ImportarTiemposNormalPreview(), ImportarTiemposSheet()

### Community 46 - "Room View Model Tests"
Cohesion: 0.20
Nodes (3): ResultadoRecienteSala, SalasViewModelTest, ApiFalsa

### Community 47 - "GeneradorFto"
Cohesion: 0.19
Nodes (12): GeneradorFto, a, aristas, b, bloques, esquinas, fase1, fase2 (+4 more)

### Community 48 - "CompetenciaScreen"
Cohesion: 0.11
Nodes (24): BotonGoogle(), CuentaScreen(), ArcadeTopHeader(), colorearScrambleArcade(), CompetenciaScreen(), AdaptiveIconButton(), AdaptiveTopBar(), TextoMezclaDiseno() (+16 more)

### Community 49 - "DetalleSala"
Cohesion: 0.32
Nodes (4): DatoSala(), DetalleSala(), formatoSala(), TarjetaJugadorSala()

### Community 50 - "FuenteTimerAjuste"
Cohesion: 0.11
Nodes (23): FuenteTimerAjuste, AVENIR_CONDENSED, AVENIR_NEXT, AVENIR_NEXT_MEDIA, DIN_ALTERNATE, DIN_CONDENSED, FUTURA, HELVETICA_FINA (+15 more)

### Community 51 - "Alinear"
Cohesion: 0.10
Nodes (20): Alinear, canonicas, CANT_SIM, giros_triplet, Posicion, bloques, centros, esquinas (+12 more)

### Community 52 - "FTOCore.cpp"
Cohesion: 0.09
Nodes (28): acortar(), aplicar(), Atajo, fin, inicio, pasos, Azar, buscarAtajo() (+20 more)

### Community 53 - "TicketCronometro"
Cohesion: 0.33
Nodes (6): CuponAccionHeader(), DivisorPunteadoCupon(), DivisorVerticalBoleto(), SlotBoletoCronometro(), TicketCronometro(), TiraRifaRecientesTicket()

### Community 54 - "AppIcons"
Cohesion: 0.18
Nodes (6): AppIcons, circuloPlumon(), contornoTinta(), divisorPlumon(), marcoPlumon(), trazoPlumon()

### Community 55 - "BotonCompetencia"
Cohesion: 0.38
Nodes (3): BotonCompetencia(), BotonIconoCompetencia(), IntentosCompetencia()

### Community 56 - "ListaTiemposScreen.kt"
Cohesion: 0.08
Nodes (7): arcadeTextoContraste(), marcoPixelArcade(), flechaOrden(), marcasCortePrensa(), fondoHorizonte(), fondoTicket(), ticketTextoContraste()

### Community 57 - "formatoPromedio"
Cohesion: 0.53
Nodes (3): formatoPromedio(), calcularPromediosSala(), PromediosSalaTest

### Community 58 - "ConsultaCancelacion"
Cohesion: 0.20
Nodes (5): ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_GeneradorFTO_generarNativo()

### Community 60 - "TemaApp"
Cohesion: 0.07
Nodes (28): TemaApp, ARENA, ATARDECER, AURORA, AZUL_NOCHE, BOSQUE, CARBON, CEREZA (+20 more)

### Community 61 - "SquareOneCore.cpp"
Cohesion: 0.08
Nodes (22): Giro, Giros, Pegatina, normal, punto, rotar(), Vector, acortar() (+14 more)

### Community 62 - "TarjetaTema"
Cohesion: 0.39
Nodes (5): MiniaturaTema(), TarjetaTema(), TemaSelectorContent(), TemaSelectorNormalEnglishPreview(), TemaSelectorSheet()

### Community 63 - "rememberHalftoneDotBrush"
Cohesion: 0.28
Nodes (8): BloqueConfiguracion(), BarraPrensaRegistroDiario(), DiarioBandaHalftone(), DiarioDragHandle(), DiarioEncabezadoSeccion(), DiarioEtiquetaImpresa(), MastheadDobleReglaDiario(), rememberHalftoneDotBrush()

### Community 65 - "Cancelacion"
Cohesion: 0.40
Nodes (4): Cancelacion, cancelado, contexto, visitas

### Community 66 - "TemaSala"
Cohesion: 0.33
Nodes (6): TemaSala, CLARO, CRONOMETRO, OSCURO, PERSONALIZADO, SISTEMA

### Community 72 - "Generador4x4"
Cohesion: 0.09
Nodes (22): Azar, Cancelacion, contexto, Cubo4, Estado4, Generador4x4, cierres, distancias (+14 more)

### Community 77 - "CancelacionJNI"
Cohesion: 0.12
Nodes (8): cuvo_444_generar(), ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_Generador4x4_generarNativo(), Java_org_example_project_domain_GeneradorCiegas_ajusteNativo(), Java_org_example_project_domain_GeneradorCiegas_formatearNativo()

### Community 80 - "CuvoTimer para Android"
Cohesion: 0.05
Nodes (56): Android document picker, Backup format compatibility, Category restrictions on backup exports, Champion, finalist and eliminated outcomes, Competition rounds and target times, Deterministic imported session identifiers, Former androidApp activity module, Former Compose Multiplatform architecture (+48 more)

### Community 81 - "NativeScramblers"
Cohesion: 0.18
Nodes (5): NativeScramblers, EstadoEsquinas, MapaEsquinas, Modelo, Vec3

### Community 89 - "MezclasCiegasCore.cpp"
Cohesion: 0.07
Nodes (27): Camino, cubo(), cuvo_bld_ajuste3(), cuvo_bld_formatear(), formatear(), Atajo, ajuste, camino (+19 more)

### Community 92 - "TimeCuberDomainTest.kt"
Cohesion: 0.14
Nodes (25): avg(), calcularAvg(), calcularMo3(), desviacion(), extremosDePromedio(), ExtremosPromedio, mediaTotal(), mejorTiempo() (+17 more)

### Community 94 - "PlatformBridge.android.kt"
Cohesion: 0.06
Nodes (15): GuardadoTextoViewModel, rememberGuardarTextoExportable(), AndroidPlatformContext, appVersionString(), findActivity(), leerTextoConLimite(), OcultarBarraEstado(), platformStorage() (+7 more)

### Community 95 - "Puzzle Icon Drawing"
Cohesion: 0.17
Nodes (10): buildCuadriculaPath(), buildFtoPath(), buildManoPath(), buildMegaminxPath(), buildOjoTachadoPath(), buildPyraminxPath(), buildSkewbPath(), buildSquare1Path() (+2 more)

### Community 97 - "WebSocketListener"
Cohesion: 0.15
Nodes (4): ConexionSocketSala, ConexionSocketSala, WebSocketListener, SalasSocketListener

### Community 99 - "Bloques"
Cohesion: 0.11
Nodes (14): Bloques, distancias, estados, giros, giros_forma, id_forma, ids, libre (+6 more)

### Community 101 - "FuenteTimerAjuste"
Cohesion: 0.15
Nodes (9): extremosParaCompartir(), formatoTiempo(), PenalizacionTiempo, DNF, MAS_DOS, NINGUNA, Tiempo, estadoDiagrama() (+1 more)

### Community 114 - "Busqueda"
Cohesion: 0.10
Nodes (26): aplicar(), Azar, Busqueda, camino, giroFinal, ordenCuadrado, segundaFase, cortable() (+18 more)

### Community 116 - "Random"
Cohesion: 0.14
Nodes (3): GeneradorPyraminx, NativeScramblersTest, Random

### Community 118 - "ScrambleDiagramaCanvas.kt"
Cohesion: 0.12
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

### Community 130 - "MetricaItem"
Cohesion: 0.07
Nodes (36): ArcadeEstadisticasScreen(), ArcadeHudConsoleOverview(), ArcadeHudSlot(), ArcadeLeaderboardCell(), ArcadeLeaderboardTable(), AutoFitArcadeValue(), GraficoProgresoArcade(), AutoFitDiarioValue() (+28 more)

### Community 134 - "textoApp"
Cohesion: 0.13
Nodes (18): adaptiveSliderColors(), AjustesScreen(), BrutalOptionChip(), DisenoPreviewCard(), DivisorAdaptive(), EncabezadoAjustes(), FilaToggleAdaptive(), FilaValorAdaptive() (+10 more)

### Community 136 - "GeneradorSquareOne.kt"
Cohesion: 0.13
Nodes (3): Generador4x4, GeneradorFTO, GeneradorSquareOne

### Community 139 - "SalasScreen"
Cohesion: 0.38
Nodes (6): AccionSala(), CederAnfitrionSala(), CompetirScreen(), IconoSala(), OpcionCompetir(), SalasScreen()

### Community 145 - "EstiloArcade.kt"
Cohesion: 0.33
Nodes (8): ArcadeBotonPixelCircular(), ArcadeBotonTextoPixel(), ArcadeDivisorPellets(), ArcadeEncabezadoPellet(), ArcadeEtiquetaPixel(), botonCirculoPixelFondo(), crearPathPixelRect(), placaPixelArcade()

### Community 148 - "AdaptiveCard"
Cohesion: 0.19
Nodes (19): ConfiguracionCompetenciaScreen(), finalidadMeta(), HistorialCompetenciasScreen(), AdaptiveCard(), AdaptiveEmptyState(), AdaptiveSectionHeader(), AdaptiveSegmentedControl(), AdaptiveSwitch() (+11 more)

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
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 629 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `textoApp()` connect `textoApp` to `MetricaItem`, `AjustesScreen.kt`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `textoApp`, `App.kt`, `IdiomaAjuste`, `CommonComponents.kt`, `ImportadorTwistyTimer`, `TicketCronometro.kt`, `RubikUiState`, `SalasScreen`, `IconoPuzzle`, `AdaptiveCard`, `CompetenciaSimulada`, `HorizonteCronometro.kt`, `CompetenciaViewModel`, `CuentaViewModel`, `Sesion`, `CuentaGoogle.kt`, `SalasViewModel`, `TiempoDetalleContent`, `EstadisticasScreen.kt`, `EstiloTicket.kt`, `ListaTiemposScreen`, `ImportarTiemposContent`, `Room View Model Tests`, `CompetenciaScreen`, `DetalleSala`, `TicketCronometro`, `ListaTiemposScreen.kt`, `TarjetaTema`, `TimeCuberDomainTest.kt`, `PlatformBridge.android.kt`, `ScrambleDiagramaCanvas.kt`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **Are the 30 inferred relationships involving `SalasViewModel` (e.g. with `.abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion()` and `.anfitrionConfiguraInspeccionDeLaSiguienteRondaSinCambiarLaActual()`) actually correct?**
  _`SalasViewModel` has 30 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DESCONECTADA`, `CONECTANDO`, `CONECTADA` to the rest of the system?**
  _328 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `InMemoryStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.1166429587482219 - nodes in this community are weakly interconnected._
- **Why does `Tiempo` connect `FuenteTimerAjuste` to `InMemoryStorage`, `.opacidad`, `MetricaItem`, `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `CommonComponents.kt`, `App.kt`, `TicketCronometro.kt`, `RubikUiState`, `TarjetaHorizonte`, `textoApp`, `CompetenciaSimulada`, `TarjetaArcade`, `InMemoryStorage`, `CompetenciaViewModel`, `Sesion`, `TimerState`, `TarjetaRetro`, `SalasViewModel`, `TiempoDetalleContent`, `TimeCuberDomainTest`, `EstadisticasScreen.kt`, `.valorIndividual`, `EstiloTicket.kt`, `ListaTiemposScreen`, `FuenteTimerAjuste`, `BotonCompetencia`, `ListaTiemposScreen.kt`, `formatoPromedio`, `Plumón Share Cards`, `TimeCuberDomainTest.kt`, `LienzoTarjeta`, `.texto`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `AjustesScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06588235294117648 - nodes in this community are weakly interconnected._
- **Why does `PenalizacionTiempo` connect `FuenteTimerAjuste` to `RubikViewModel.kt`, `EstadisticasCronometro.kt`, `CommonComponents.kt`, `ImportadorTwistyTimer`, `TicketCronometro.kt`, `CompetenciaSimulada`, `TarjetaArcade`, `InMemoryStorage`, `CompetenciaViewModel`, `Sesion`, `TimerState`, `SalasViewModel`, `TimeCuberDomainTest`, `EstadisticasScreen.kt`, `ListaTiemposScreen`, `Room View Model Tests`, `ListaTiemposScreen.kt`, `TimeCuberDomainTest.kt`, `LienzoTarjeta`, `.texto`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._