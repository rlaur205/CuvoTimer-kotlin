# Graph Report - CuvoTimer-kotlin  (2026-12-16)

## Corpus Check
- 147 files · ~330,264 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 51 file(s) not represented in the graph (top: .xml 25, .ttf 13, .bin 5)
- WARNING: 51 of 222 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 5459 nodes · 17411 edges · 203 communities (161 shown, 42 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 1073 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1c2fa763`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Scramble Viewer Bundle
- Scramble Search Worker
- Scramble Engine Bundle
- TicketCronometro.kt
- TiempoDetalleSheet.kt
- Twisty Viewer Options
- Bundled Functions GA
- CuentaGoogle.kt
- Bundled Functions GA and RE
- Bundled Functions aA
- Time Import and Export
- KeyValueStorage
- App.kt
- Algorithm Tree Traversal
- _onChangeCallback
- Sesion
- Bundled Functions P
- PlatformBridge.android.kt
- Rooms API and Rounds
- Viewer Canvas and Input
- Sticker Geometry and SVG
- CompetenciaSimulada
- Bundled Functions g and bg
- Bundled Functions A and wl
- PenalizacionTiempo
- CuentaApi.kt
- RubikViewModel.kt
- TimerState
- Bundled Functions A and Il
- Forma
- Render Target Allocation
- SalasViewModel
- rs
- Sticker Creation and Caching
- CompetenciaViewModel
- Timer and Theme Tests
- Bundled Functions BM
- RubikUiState
- Bundled Functions Hg
- Geometry Bounds and Intersections
- Scene Graph Updates
- ScrambleDiagramaCanvas.kt
- Generador3x3
- ScrambleDiagramaCanvas.kt
- marcoPlumon
- Room View Model Tests
- Puzzle Orbit Definitions
- Vector Matrix Transformations
- .medir
- FuenteTimerAjuste
- ImportarTiemposSheet.kt
- Algorithm Transform Operations
- Bundled Functions Jy
- TiempoDetalleSheet.kt
- tiempoCompactoCronometro
- EstiloTicket.kt
- g
- Bundled Functions i3
- CuentaViewModel
- App Theme Catalog
- Puzzle Sticker Geometry
- Puzzle Orbit Headers
- EstiloDiario.kt
- Bundled Functions de
- Puzzle Geometry and Rotation
- Ji
- CuentaSessionStore.kt
- AjustesScreen.kt
- Generadores6x6y7x7
- CuentaViewModel
- Bundled Functions MM
- Generador4x4
- Algorithm Move Parsing
- ta
- Puzzle Orbit Format Export
- Derived Reactive Values
- CancelacionJNI
- pg
- Plumón Share Cards
- CuvoTimer Project Guide
- NativeScramblers
- Bundled Functions Ut
- Algorithm Parser Helpers
- .caja
- VisorScramble.kt
- CuvoTimer Technical Report
- TarjetaDiario
- Ji
- MezclasCiegasCore.cpp
- Classic Share Cards
- Algorithm Move Grammar
- TimeCuberDomainTest.kt
- Ki
- IdiomaAjuste
- Puzzle Icon Drawing
- Bundled Functions _n
- Room WebSocket Transport
- Scramble Build Dependencies
- Algorithm Identity and Moves
- Retro Share Cards
- Arcade Share Cards
- textoApp
- grafica
- Bundled Functions D2 and a
- Bundled Functions f3
- constructor
- applyTransformation
- set
- FuenteScrambleAjuste
- ScrambleWebEngine.kt
- R0
- LienzoTarjeta
- ArcadeEstadisticasScreen
- SquareOneCore.cpp
- na
- NativeScramblersTest
- Graphics Loading and Color
- TamanoScramble
- Bundled Functions u3
- AppTab
- Generadores5x5Megaminx
- CuentaDesafio
- Bundled Functions Uy
- TemaRetro
- TemaApp.kt
- Theme Preview Types
- Reductor
- Qy
- EstadisticasScreen
- Bundled Functions Hy
- Bundled Functions ky
- Theme Picker and Previews
- SalasViewModel.kt
- Puzzle Move Simulation
- GeneradorSquareOne.kt
- Camera Projection Settings
- Bundled Functions ry
- formatoPromedio
- Mozilla Public License
- Competition Persistence Design
- TicketCronometro
- Algorithm Playback Controls
- Bundled Functions N2
- Ruta
- DiarioEstadisticasScreen
- TimeCuberDomainTest
- CommonComponents.kt
- CompetenciaBackHandler.android.kt
- Graphify Repository Instructions
- Scramble Viewer HTML
- Bundled Functions G2
- Move Animation Timeline
- PlanoEstadisticasScreen
- ScrambleWebEngine
- oI
- Barlow Font License
- Google Sans Font License
- Jost Font License
- Nunito Font License
- Silkscreen Font License
- Modelo
- Engine Bundle License
- Search Worker License
- Scene Ray Intersections
- Bundled Functions Cu
- GeneradorCiegas
- Launcher Icon Density Variants
- Scramble Engine Smoke Test
- Puzzle Repetition Order
- A2
- Session Statistics Design
- Bundled Functions FM
- Bundled Functions nE
- Nonindexed Geometry Conversion
- Backup Export Restrictions
- Apple Sign In Logo
- Google Sign In Logo
- Brush Stroke Texture
- XHDPI Circular Launcher Icon
- XHDPI Square Launcher Icon
- XXHDPI Circular Launcher Icon
- XXHDPI Square Launcher Icon
- XXXHDPI Circular Launcher Icon
- XXXHDPI Square Launcher Icon
- TemaSala
- Gy
- Q2
- xu
- WebChromeClient

## God Nodes (most connected - your core abstractions)
1. `textoApp()` - 191 edges
2. `Tiempo` - 170 edges
3. `constructor()` - 105 edges
4. `RubikViewModel` - 82 edges
5. `SalasViewModel` - 72 edges
6. `PenalizacionTiempo` - 70 edges
7. `TemaVisual` - 63 edges
8. `TemaApp` - 61 edges
9. `FuenteTimerAjuste` - 58 edges
10. `App()` - 48 edges

## Surprising Connections (you probably didn't know these)
- `Scramble preview diagram` --conceptually_related_to--> `Scramble viewer host HTML`  [INFERRED]
  informe.md → androidApp/src/main/assets/scramble-viewer/index.html
- `setFromXRController()` --indirect_call--> `x0()`  [INFERRED]
  androidApp/src/main/assets/scramble-viewer/viewer.js → androidApp/src/main/assets/scramble-engine/engine.js
- `desviacion()` --calls--> `formatoDosDecimales()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/domain/EstadisticasCalculator.kt → androidApp/src/main/kotlin/org/example/project/domain/FormatoTiempos.kt
- `Practice competition simulator` --semantically_similar_to--> `Competition rounds and target times`  [INFERRED] [semantically similar]
  README.md → informe.md
- `Java_org_example_project_domain_GeneradorCiegas_ajusteNativo()` --calls--> `cuvo_bld_ajuste3()`  [INFERRED]
  androidApp/src/main/cpp/MezclasCiegasJNI.cpp → androidApp/src/main/cpp/MezclasCiegasCore.cpp

## Import Cycles
- None detected.

## Communities (203 total, 42 thin omitted)

### Community 0 - "Scramble Viewer Bundle"
Cohesion: 0.01
Nodes (101): addFoundation(), addMultiListener(), addMultiListener3(), aE(), all(), and(), animFrame(), attributeChangedCallback() (+93 more)

### Community 1 - "Scramble Search Worker"
Cohesion: 0.02
Nodes (89): all(), and(), bo(), cancelAny(), cancelQuantum(), childAlgNodes(), convert(), convertString() (+81 more)

### Community 2 - "Scramble Engine Bundle"
Cohesion: 0.02
Nodes (92): a2(), all(), and(), At(), b0(), c2(), cancelAny(), cancelQuantum() (+84 more)

### Community 3 - "TicketCronometro.kt"
Cohesion: 0.07
Nodes (15): grafica(), PuntoGrafica, formatoUnDecimal(), MotionSpecs, staggeredEntrance(), tactilePressScale(), GraficoProgresoCanvas(), GraficoProgresoPreview() (+7 more)

### Community 4 - "TiempoDetalleSheet.kt"
Cohesion: 0.07
Nodes (11): arcadeTextoContraste(), fondoArcade(), flechaOrden(), MenuOrden(), DiarioEtiquetaImpresa(), fondoPapelDiario(), recortePrensaDiario(), fondoHorizonte() (+3 more)

### Community 5 - "Twisty Viewer Options"
Cohesion: 0.03
Nodes (86): En(), addElement(), addHint(), B(), clone(), constructor(), Dt(), FS() (+78 more)

### Community 6 - "Bundled Functions GA"
Cohesion: 0.05
Nodes (86): AE(), An(), B(), Be(), Bn(), Br(), cC(), ce() (+78 more)

### Community 7 - "CuentaGoogle.kt"
Cohesion: 0.13
Nodes (4): CuentaGoogleException, diagnosticarCuenta(), limpiarCredencialGoogle(), obtenerTokenGoogle()

### Community 8 - "Bundled Functions GA and RE"
Cohesion: 0.07
Nodes (62): aE(), D(), E(), w(), aI(), aw(), ce(), cg() (+54 more)

### Community 9 - "Bundled Functions aA"
Cohesion: 0.05
Nodes (76): wB(), _0(), aA(), AQ(), B0(), BC(), BD(), C0() (+68 more)

### Community 10 - "Time Import and Export"
Cohesion: 0.08
Nodes (14): FuenteImportacion, CS_TIMER, CUBE_TIMER, TWISTY_TIMER, generarUuidDeterminista(), ImportacionException, ImportacionTiempos, RegistroImportado (+6 more)

### Community 11 - "KeyValueStorage"
Cohesion: 0.06
Nodes (4): AndroidKeyValueStorage, KeyValueStorage, KeyValueStorage, KeyValueStorage

### Community 12 - "App.kt"
Cohesion: 0.08
Nodes (11): PreviewSampleData, NavegacionSala(), PestanaSala, AJUSTES, CRONOMETRO, ESTADISTICAS, AccionSala(), CompetirScreen() (+3 more)

### Community 13 - "Algorithm Tree Traversal"
Cohesion: 0.06
Nodes (51): br(), Rn(), yi(), AM(), catch(), D6(), domult(), dosearch() (+43 more)

### Community 14 - "_onChangeCallback"
Cohesion: 0.04
Nodes (45): angleTo(), clampLength(), divideScalar(), dot(), ed(), fromArray(), fromBufferAttribute(), fs() (+37 more)

### Community 15 - "Sesion"
Cohesion: 0.06
Nodes (25): ExportacionException, ExportadorTiempos, FormatoExportacion, CS_TIMER, CSV, TWISTY_TIMER, formatoDosDecimales(), sesionesOrdenadas() (+17 more)

### Community 16 - "Bundled Functions P"
Cohesion: 0.06
Nodes (65): _0(), aA(), AD(), Ba(), bB(), BD(), BL(), Bs() (+57 more)

### Community 17 - "PlatformBridge.android.kt"
Cohesion: 0.10
Nodes (12): AndroidPlatformContext, appVersionString(), findActivity(), KeepScreenOnEffect(), leerTextoConLimite(), OcultarBarraEstado(), platformStorage(), rememberTextFilePicker() (+4 more)

### Community 18 - "Rooms API and Rounds"
Cohesion: 0.09
Nodes (23): codigoSalaValido(), CrearRondaSolicitud, CrearSalaSolicitud, ErrorSalaRespuesta, EstadoRondaSolicitud, EstadoSalaRemoto, esUltimoGanador(), jugadoresPorMedia() (+15 more)

### Community 19 - "Viewer Canvas and Input"
Cohesion: 0.05
Nodes (48): addCSS(), addListener(), addVantage(), algString(), bc(), camera(), canvasInfo(), a() (+40 more)

### Community 20 - "Sticker Geometry and SVG"
Cohesion: 0.05
Nodes (48): notationToExternal(), allstickers(), _B(), bt(), bw(), CB(), concat(), constructor() (+40 more)

### Community 21 - "CompetenciaSimulada"
Cohesion: 0.08
Nodes (36): CompetenciaSimulada, ConfiguracionCompetencia, FormatoCompetencia, AO5, MO3, marcaCompetencia(), MetaUltimoIntento, Asegurada (+28 more)

### Community 22 - "Bundled Functions g and bg"
Cohesion: 0.05
Nodes (57): G2(), k2(), vs(), ao(), ar(), bg(), #C(), catch() (+49 more)

### Community 23 - "Bundled Functions A and wl"
Cohesion: 0.07
Nodes (42): A(), Bw(), CL(), E(), e0(), EL(), experimentalConstructIdentity(), f() (+34 more)

### Community 25 - "PenalizacionTiempo"
Cohesion: 0.09
Nodes (9): ExtremosPromedio, exportarTextoPromedio(), extremosParaCompartir(), PenalizacionTiempo, DNF, MAS_DOS, NINGUNA, fuenteTimer() (+1 more)

### Community 26 - "CuentaApi.kt"
Cohesion: 0.12
Nodes (9): CuentaApi, CuentaHttpApi, CuentaRespuestaInvalidaException, CuentaSesion, CuentaUsuario, RespuestaError, RespuestaUsuario, SolicitudGoogle (+1 more)

### Community 27 - "RubikViewModel.kt"
Cohesion: 0.06
Nodes (6): CuentaUiState, GuardadoTextoViewModel, rememberGuardarTextoExportable(), GuardarTextoExportable, TextoExportable, RelojCronometro

### Community 28 - "TimerState"
Cohesion: 0.10
Nodes (6): ScrambleService, Cola, TimerState, currentEpochMillis(), RubikViewModel, RubikScrambleFlowTest

### Community 29 - "Bundled Functions A and Il"
Cohesion: 0.08
Nodes (44): eC(), A(), Ba(), Bl(), CC(), dg(), Dt(), _E() (+36 more)

### Community 30 - "Forma"
Cohesion: 0.08
Nodes (23): Forma, cima, corte, distancia, fondo, giros, paridad, Giro (+15 more)

### Community 31 - "Render Target Allocation"
Cohesion: 0.08
Nodes (35): dr(), Fr(), Pi(), _allocateTargets(), _applyPMREM(), at(), _blur(), Bn() (+27 more)

### Community 32 - "SalasViewModel"
Cohesion: 0.12
Nodes (6): App(), SalasViewModel, AvancePreparado, SalasSocketListener, Conexion, ResultadoPendiente

### Community 33 - "rs"
Cohesion: 0.07
Nodes (31): Aa(), Ac(), algToTransformation(), apply(), applyAlg(), applyMove(), applyTransformation(), compose() (+23 more)

### Community 34 - "Sticker Creation and Caching"
Cohesion: 0.09
Nodes (19): addTargetListener(), b3(), B_(), by(), ch(), createSticker(), Dy(), E6() (+11 more)

### Community 35 - "CompetenciaViewModel"
Cohesion: 0.13
Nodes (4): ArchivoCompetencias, CompetenciaUiState, CompetenciaViewModel, CompetenciaPersistenciaTest

### Community 36 - "Timer and Theme Tests"
Cohesion: 0.16
Nodes (6): InMemoryStorage, AjustesTemporizadorTest, ImportacionArchivosSinteticosTest, PaletasTemaTest, rubikDePrueba(), KeyValueStorage

### Community 37 - "Bundled Functions BM"
Cohesion: 0.09
Nodes (36): AB(), BM(), CM(), cs(), EM(), fs(), gM(), hM() (+28 more)

### Community 38 - "RubikUiState"
Cohesion: 0.09
Nodes (19): CronometroNormalSinScramblePreview(), CronometroScreen(), EstadoMezcla(), DiarioCeldaResumen(), DiarioCronometro(), DiarioOrnamentoPrensa(), RecientesDiarioCinta(), DiagramaAnclado() (+11 more)

### Community 39 - "Bundled Functions Hg"
Cohesion: 0.07
Nodes (34): _2(), b2(), dg(), Di(), Dt(), eQ(), et(), I() (+26 more)

### Community 40 - "Geometry Bounds and Intersections"
Cohesion: 0.06
Nodes (46): rr(), addGroup(), af(), Br(), C0(), clampPoint(), computeTangents(), computeVertexNormals() (+38 more)

### Community 41 - "Scene Graph Updates"
Cohesion: 0.05
Nodes (45): so(), add(), attach(), clear(), connect(), createCubie(), createCubieFoundation(), dispatchEvent() (+37 more)

### Community 42 - "ScrambleDiagramaCanvas.kt"
Cohesion: 0.19
Nodes (31): Tiempo, fechaHistorial(), DetalleTiemposPromedioContent(), ScrambleDiagramaCanvas(), InsigniaPenalizacionHistorial(), ListaTiemposNormalPreview(), ListaTiemposScreen(), TiempoGridArcadeCell() (+23 more)

### Community 43 - "Generador3x3"
Cohesion: 0.15
Nodes (8): Generador3x3, Bloque, Busqueda, Estado, Fase, Lector, Modelo, Rotacion

### Community 44 - "ScrambleDiagramaCanvas.kt"
Cohesion: 0.12
Nodes (14): FtoState, drawEstadoDiagrama(), drawFtoNet(), drawMegaminxNet(), drawNxNNet(), drawPentagonFace(), drawPyraFace(), drawPyraminxNet() (+6 more)

### Community 45 - "marcoPlumon"
Cohesion: 0.23
Nodes (5): circuloPlumon(), contornoTinta(), divisorPlumon(), marcoPlumon(), trazoPlumon()

### Community 46 - "Room View Model Tests"
Cohesion: 0.25
Nodes (3): ResultadoHistorialSala, SalasViewModelTest, ApiFalsa

### Community 47 - "Puzzle Orbit Definitions"
Cohesion: 0.12
Nodes (21): describeSet(), diffmvsets(), getKPuzzleDefinition(), getMovesAsPerms(), getmovesets(), getOrbitsDef(), getScramble(), header() (+13 more)

### Community 48 - "Vector Matrix Transformations"
Cohesion: 0.08
Nodes (31): applyAxisAngle(), applyEuler(), applyMatrix3(), applyMatrix4(), applyNormalMatrix(), applyQuaternion(), center(), computeBoundingBox() (+23 more)

### Community 50 - "FuenteTimerAjuste"
Cohesion: 0.11
Nodes (23): FuenteTimerAjuste, AVENIR_CONDENSED, AVENIR_NEXT, AVENIR_NEXT_MEDIA, DIN_ALTERNATE, DIN_CONDENSED, FUTURA, HELVETICA_FINA (+15 more)

### Community 51 - "ImportarTiemposSheet.kt"
Cohesion: 0.12
Nodes (15): FuenteSelectorContent(), FuenteSelectorPreview(), FuenteSelectorSheet(), IdiomaPreview(), IdiomaSelectorContent(), IdiomaSelectorSheet(), LicenciasSheet(), FilaFuenteRetro() (+7 more)

### Community 52 - "Algorithm Transform Operations"
Cohesion: 0.08
Nodes (27): algToTransformation(), apply(), applyAlg(), applyMove(), applyTransformation(), compose(), expand(), experimentalExpand() (+19 more)

### Community 53 - "Bundled Functions Jy"
Cohesion: 0.10
Nodes (11): te(), Jy(), $e(), fe(), Je(), n(), ne(), ot() (+3 more)

### Community 54 - "TiempoDetalleSheet.kt"
Cohesion: 0.28
Nodes (12): CotaSeccionPlano(), crearPathChaflan(), marcoCrucePlano(), placaChaflanPlano(), PlanoBotonAccion(), PlanoBotonHerramienta(), planoCapaColor(), planoCapaFondo() (+4 more)

### Community 55 - "tiempoCompactoCronometro"
Cohesion: 0.12
Nodes (24): tiempoCompactoCronometro(), BurbujaRecientesClasico(), cronometroEnDosColumnas(), escalaMetricasCronometro(), EstadisticasCronometro(), EstadisticasCronometroNormal(), EstadisticasCronometroNormalPreview(), EstadisticasCronometroRetro() (+16 more)

### Community 56 - "EstiloTicket.kt"
Cohesion: 0.21
Nodes (21): crearPathBoletoCine(), crearPathBoletoDentado(), crearPathBoletoDentadoDoble(), crearPathBoletoPerforadoHorizontal(), crearPathBoletoPerforadoVertical(), crearPathTiraRifaHorizontal(), reciboDentadoDoble(), tarjetaBoletoCine() (+13 more)

### Community 57 - "g"
Cohesion: 0.07
Nodes (44): Al(), aM(), ar(), as(), Aw(), basePG(), #C(), catch() (+36 more)

### Community 58 - "Bundled Functions i3"
Cohesion: 0.20
Nodes (27): i3(), A(), Ae(), Be(), C(), ce(), E(), fe() (+19 more)

### Community 60 - "App Theme Catalog"
Cohesion: 0.07
Nodes (28): TemaApp, ARENA, ATARDECER, AURORA, AZUL_NOCHE, BOSQUE, CARBON, CEREZA (+20 more)

### Community 61 - "Puzzle Sticker Geometry"
Cohesion: 0.10
Nodes (24): Ai(), allstickers(), Ci(), findface(), generate2dmapping(), generatesvg(), generateUserFriendly2D(), genperms() (+16 more)

### Community 62 - "Puzzle Orbit Headers"
Cohesion: 0.11
Nodes (22): Bv(), describeSet(), diffmvsets(), getKPuzzleDefinition(), getMovesAsPerms(), getmovesets(), getOrbitsDef(), getScramble() (+14 more)

### Community 63 - "EstiloDiario.kt"
Cohesion: 0.09
Nodes (20): ArcadeBotonPixelCircular(), ArcadeBotonTextoPixel(), ArcadeDivisorPellets(), ArcadeEncabezadoPellet(), ArcadeEtiquetaPixel(), arcadeParAcento(), botonCirculoPixelFondo(), crearPathCirculoPixel() (+12 more)

### Community 64 - "Bundled Functions de"
Cohesion: 0.08
Nodes (11): ay(), de(), se(), cy(), a(), s(), I2(), n3() (+3 more)

### Community 65 - "Puzzle Geometry and Rotation"
Cohesion: 0.10
Nodes (24): allstickers(), cE(), Da(), findface(), generate2dmapping(), generatesvg(), generateUserFriendly2D(), genperms() (+16 more)

### Community 66 - "Ji"
Cohesion: 0.09
Nodes (23): AC(), B(), bi(), bn(), IC(), Ji(), Jo(), kn() (+15 more)

### Community 67 - "CuentaSessionStore.kt"
Cohesion: 0.11
Nodes (3): CuentaKeystoreSessionStore, CuentaSesionIlegibleException, CuentaSessionStoreException

### Community 68 - "AjustesScreen.kt"
Cohesion: 0.06
Nodes (46): TemaVisual, adaptiveSliderColors(), AjustesNormalPreview(), AjustesScreen(), BrutalOptionChip(), DisenoPreviewCard(), DivisorAdaptive(), EncabezadoAjustes() (+38 more)

### Community 69 - "Generadores6x6y7x7"
Cohesion: 0.24
Nodes (5): Generadores6x6y7x7, Cubo, SEIS, SIETE, Modelo

### Community 70 - "CuentaViewModel"
Cohesion: 0.22
Nodes (4): CuentaApiException, CuentaViewModelTest, CuentaApiFalsa, SesionFalsa

### Community 71 - "Bundled Functions MM"
Cohesion: 0.13
Nodes (24): aM(), as(), CM(), dM(), FM(), gM(), hM(), IM() (+16 more)

### Community 72 - "Generador4x4"
Cohesion: 0.09
Nodes (22): Azar, Cancelacion, contexto, Cubo4, Estado4, Generador4x4, cierres, distancias (+14 more)

### Community 73 - "Algorithm Move Parsing"
Cohesion: 0.15
Nodes (22): Nt(), mustBeAtEndOfInput(), mustConsumeNext(), parseAlg(), parseAlgWithStopping(), parseAmount(), parseAmountAndTrackEmptyAbsAmount(), parseMove() (+14 more)

### Community 74 - "ta"
Cohesion: 0.07
Nodes (32): Al(), B2(), C2(), Ds(), FD(), hD(), I2(), J2() (+24 more)

### Community 75 - "Puzzle Orbit Format Export"
Cohesion: 0.12
Nodes (21): Bi(), describeSet(), diffmvsets(), getKPuzzleDefinition(), getMovesAsPerms(), getmovesets(), getOrbitsDef(), getScramble() (+13 more)

### Community 76 - "Derived Reactive Values"
Cohesion: 0.10
Nodes (21): as(), basePG(), Bw(), cs(), derive(), deriveFromPromiseOrValue(), EE(), jc() (+13 more)

### Community 77 - "CancelacionJNI"
Cohesion: 0.09
Nodes (16): cuvo_444_generar(), cuvo_bld_formatear(), ConsultaCancelacion, consulta, env, metodo, Java_org_example_project_domain_Generador4x4_generarNativo(), Java_org_example_project_domain_GeneradorCiegas_ajusteNativo() (+8 more)

### Community 78 - "pg"
Cohesion: 0.08
Nodes (29): appendDefinition(), EI(), expand(), experimentalExpand(), experimentalLeafMoves(), getMoveFromBits(), go(), identity() (+21 more)

### Community 80 - "CuvoTimer Project Guide"
Cohesion: 0.12
Nodes (22): Accounts service base URL, Android application module, Android Gradle debug build and unit tests, Android OAuth client registration, Android SDK 37.1 and minimum API 24, Clásico and Retro themes, csTimer, CubeTime and Twisty Timer imports, Cuvo public profile name (+14 more)

### Community 81 - "NativeScramblers"
Cohesion: 0.19
Nodes (5): NativeScramblers, EstadoEsquinas, MapaEsquinas, Modelo, Vec3

### Community 82 - "Bundled Functions Ut"
Cohesion: 0.19
Nodes (21): gy(), a4(), b4(), c4(), eo(), f4(), g4(), h4() (+13 more)

### Community 83 - "Algorithm Parser Helpers"
Cohesion: 0.18
Nodes (19): mustBeAtEndOfInput(), mustConsumeNext(), parseAlg(), parseAlgWithStopping(), parseAmount(), parseAmountAndTrackEmptyAbsAmount(), parseMove(), parseMoveImpl() (+11 more)

### Community 84 - ".caja"
Cohesion: 0.15
Nodes (3): rgb(), TarjetaHorizonte, TarjetaTerminal

### Community 85 - "VisorScramble.kt"
Cohesion: 0.17
Nodes (4): VisorScramble(), object@L52, WebView, WebViewClient

### Community 86 - "CuvoTimer Technical Report"
Cohesion: 0.14
Nodes (21): Android document picker, Backup format compatibility, Champion, finalist and eliminated outcomes, Competition rounds and target times, Deterministic imported session identifiers, Former androidApp activity module, Former Compose Multiplatform architecture, Former shared module and platform adapters (+13 more)

### Community 88 - "Ji"
Cohesion: 0.09
Nodes (26): AD(), basePG(), BM(), Ca(), Cl(), Dn(), Dr(), ei() (+18 more)

### Community 89 - "MezclasCiegasCore.cpp"
Cohesion: 0.08
Nodes (17): cuvo_bld_ajuste3(), Pegatina, normal, punto, prepararAjustes(), rotar(), Vector, HashEstado (+9 more)

### Community 91 - "Algorithm Move Grammar"
Cohesion: 0.18
Nodes (19): Bt(), mustBeAtEndOfInput(), mustConsumeNext(), parseAlg(), parseAlgWithStopping(), parseAmount(), parseAmountAndTrackEmptyAbsAmount(), parseMove() (+11 more)

### Community 92 - "TimeCuberDomainTest.kt"
Cohesion: 0.15
Nodes (24): avg(), calcularAvg(), calcularMo3(), desviacion(), extremosDePromedio(), mediaTotal(), mejorTiempo(), mejorVentanaPB() (+16 more)

### Community 93 - "Ki"
Cohesion: 0.10
Nodes (18): By(), deserialize(), dn(), Ey(), Fn(), IC(), iy(), Ji() (+10 more)

### Community 94 - "IdiomaAjuste"
Cohesion: 0.06
Nodes (20): AppNormalNochePreview(), AppRetroClaroPreview(), AppRetroOscuroPreview(), AppAndroidPreview(), MainActivity, AjustesConfig, IdiomaAjuste, CHINO_SIMPLIFICADO (+12 more)

### Community 95 - "Puzzle Icon Drawing"
Cohesion: 0.16
Nodes (10): buildCuadriculaPath(), buildFtoPath(), buildManoPath(), buildMegaminxPath(), buildOjoTachadoPath(), buildPyraminxPath(), buildSkewbPath(), buildSquare1Path() (+2 more)

### Community 96 - "Bundled Functions _n"
Cohesion: 0.13
Nodes (18): A0(), BC(), g0(), Hn(), Jn(), kB(), _n(), o0() (+10 more)

### Community 97 - "Room WebSocket Transport"
Cohesion: 0.14
Nodes (5): ConexionSocketSala, ConexionSocketSala, WebSocketListener, SalasSocketListener, SocketFalso

### Community 98 - "Scramble Build Dependencies"
Cohesion: 0.13
Nodes (13): dependencies, cubing@0.66.1, devDependencies, esbuild@0.25.12, name, private, scripts, build (+5 more)

### Community 99 - "Algorithm Identity and Moves"
Cohesion: 0.16
Nodes (16): appendDefinition(), av(), Cc(), experimentalAddAlgLeaf(), experimentalAddMove(), getMoveFromBits(), identity(), isIdentity() (+8 more)

### Community 102 - "textoApp"
Cohesion: 0.18
Nodes (23): contarCaracteresNombreSesion(), textoApp(), nombreEvento(), IconoPuzzle(), CrearSesionArcade(), CrearSesionContent(), CrearSesionDiario(), CrearSesionNormalPreview() (+15 more)

### Community 103 - "grafica"
Cohesion: 0.42
Nodes (7): AutoFitTerminalValue(), GraficoProgresoTerminal(), TerminalEstadisticasScreen(), TerminalHeroCell(), TerminalMatrixGrid(), TerminalMiniCell(), TerminalPaneHeader()

### Community 104 - "Bundled Functions D2 and a"
Cohesion: 0.30
Nodes (15): D2(), a(), c(), d(), E(), f(), g(), h() (+7 more)

### Community 105 - "Bundled Functions f3"
Cohesion: 0.30
Nodes (14): f3(), a(), c(), d(), f(), h(), i(), l() (+6 more)

### Community 106 - "constructor"
Cohesion: 0.12
Nodes (21): concat(), constructor(), a(), ct(), Dy(), _g(), Gw(), Hw() (+13 more)

### Community 107 - "applyTransformation"
Cohesion: 0.10
Nodes (20): aC(), algToTransformation(), apply(), applyAlg(), applyMove(), applyTransformation(), bQ(), compose() (+12 more)

### Community 108 - "set"
Cohesion: 0.09
Nodes (27): addFreshListener(), addRawListener(), canReuse(), canReuseValue(), experimentalDownloadScreenshot(), fl(), get(), getHSL() (+19 more)

### Community 109 - "FuenteScrambleAjuste"
Cohesion: 0.11
Nodes (17): FuenteAjuste, FuenteScrambleAjuste, AVENIR_COMPACTA, AVENIR_NEXT, COURIER_NEW, COURIER_NEW_NEGRITA, HELVETICA_NEUE, MENLO (+9 more)

### Community 111 - "R0"
Cohesion: 0.47
Nodes (4): R0(), i(), o(), r()

### Community 112 - "LienzoTarjeta"
Cohesion: 0.09
Nodes (3): formatoTiempo(), LienzoTarjeta, TarjetaTicket

### Community 113 - "ArcadeEstadisticasScreen"
Cohesion: 0.29
Nodes (7): ArcadeEstadisticasScreen(), ArcadeHudConsoleOverview(), ArcadeHudSlot(), ArcadeLeaderboardCell(), ArcadeLeaderboardTable(), AutoFitArcadeValue(), GraficoProgresoArcade()

### Community 114 - "SquareOneCore.cpp"
Cohesion: 0.09
Nodes (35): acortar(), agregar(), aplicar(), Atajo, fin, inicio, reemplazo, Azar (+27 more)

### Community 115 - "na"
Cohesion: 0.47
Nodes (6): BQ(), la(), mA(), na(), sl(), TC()

### Community 116 - "NativeScramblersTest"
Cohesion: 0.19
Nodes (3): GeneradorPyraminx, NativeScramblersTest, Random

### Community 117 - "Graphics Loading and Color"
Cohesion: 0.20
Nodes (12): convertSRGBToLinear(), copySRGBToLinear(), fn(), getDataURL(), d(), Jd(), load(), c() (+4 more)

### Community 118 - "TamanoScramble"
Cohesion: 0.29
Nodes (6): TamanoScramble, GRANDE, MEDIANO, PEQUENO, nombreFuente(), nombreTamano()

### Community 119 - "Bundled Functions u3"
Cohesion: 0.33
Nodes (9): u3(), c(), d(), f(), g(), h(), p(), u() (+1 more)

### Community 120 - "AppTab"
Cohesion: 0.33
Nodes (6): AppTab, AJUSTES, CRONOMETRO, ESTADISTICAS, SESIONES, TIEMPOS

### Community 123 - "Bundled Functions Uy"
Cohesion: 0.24
Nodes (6): Uy(), a(), l(), o(), zy(), e()

### Community 124 - "TemaRetro"
Cohesion: 0.11
Nodes (10): ColorListoAjuste, AMARILLO, AZUL, MORADO, NARANJA, VERDE, TemaRetro, CLARO (+2 more)

### Community 125 - "TemaApp.kt"
Cohesion: 0.14
Nodes (8): BloqueTema, PROGRESO, PROMEDIOS, RECORDS, RESUMEN, contrasteWcag(), EstiloBloqueTema, estiloCronometro()

### Community 126 - "Theme Preview Types"
Cohesion: 0.20
Nodes (10): TipoDisenoPreview, ARCADE, CLASICO, DIARIO, HORIZONTE, PLANO, PLUMON, RETRO (+2 more)

### Community 127 - "Reductor"
Cohesion: 0.13
Nodes (14): Camino, Atajo, ajuste, camino, cierre, fin, inicio, Reductor (+6 more)

### Community 128 - "Qy"
Cohesion: 0.60
Nodes (4): Qy(), E(), I(), M()

### Community 130 - "EstadisticasScreen"
Cohesion: 0.13
Nodes (21): AutoFitRetroMetricValue(), DetallePromedioState, EncabezadoHorizonteEstadistico(), EstadisticasBodyNormal(), EstadisticasBodyRetro(), EstadisticasNormalPreview(), EstadisticasScreen(), ExtremoPromedioBadge() (+13 more)

### Community 131 - "Bundled Functions Hy"
Cohesion: 0.22
Nodes (3): Hy(), Wy(), i()

### Community 132 - "Bundled Functions ky"
Cohesion: 0.25
Nodes (5): ky(), g(), I(), m(), y()

### Community 133 - "Theme Picker and Previews"
Cohesion: 0.39
Nodes (5): MiniaturaTema(), TarjetaTema(), TemaSelectorContent(), TemaSelectorNormalEnglishPreview(), TemaSelectorSheet()

### Community 134 - "SalasViewModel.kt"
Cohesion: 0.15
Nodes (11): ResultadoRecienteSala, ConexionSala, CONECTADA, CONECTANDO, DESCONECTADA, RECONECTANDO, DetalleJugadorSala, FirmaRecientesSala (+3 more)

### Community 135 - "Puzzle Move Simulation"
Cohesion: 0.32
Nodes (5): applyScramble(), applyToken(), CubeColorIndex, rotateFaceCCW(), rotateFaceCW()

### Community 136 - "GeneradorSquareOne.kt"
Cohesion: 0.18
Nodes (3): Generador4x4, GeneradorSquareOne, ScrambleGenerator

### Community 137 - "Camera Projection Settings"
Cohesion: 0.29
Nodes (7): clearViewOffset(), getFilmHeight(), getFilmWidth(), getFocalLength(), setFocalLength(), setViewOffset(), updateProjectionMatrix()

### Community 138 - "Bundled Functions ry"
Cohesion: 0.33
Nodes (3): ry(), c(), h()

### Community 139 - "formatoPromedio"
Cohesion: 0.23
Nodes (7): formatoPromedio(), calcularPromediosSala(), DatoSala(), DetalleSala(), formatoSala(), TarjetaJugadorSala(), PromediosSalaTest

### Community 140 - "Mozilla Public License"
Cohesion: 0.29
Nodes (7): Mozilla Foundation license stewardship, Mozilla Public License 2.0, MPL-covered software and modifications, MPL executable-form distribution, MPL larger work distribution, MPL notice preservation, MPL source-form distribution

### Community 141 - "Competition Persistence Design"
Cohesion: 0.29
Nodes (7): Independent competition persistence, Internal JSON storage and migration, Private SharedPreferences for small settings, Competition inspection warnings at 8 and 12 seconds, Independent competition history, Local app data, Practice competition simulator

### Community 142 - "TicketCronometro"
Cohesion: 0.16
Nodes (9): CuponAccionHeader(), DivisorPunteadoCupon(), DivisorVerticalBoleto(), SlotBoletoCronometro(), TicketCronometro(), TiraRifaRecientesTicket(), EtiquetaRecordCronometro(), TimerArea() (+1 more)

### Community 143 - "Algorithm Playback Controls"
Cohesion: 0.40
Nodes (6): jumpToEnd(), jumpToStart(), onPlayingProp(), pause(), play(), playPause()

### Community 144 - "Bundled Functions N2"
Cohesion: 0.40
Nodes (3): N2(), l(), o()

### Community 145 - "Ruta"
Cohesion: 0.14
Nodes (12): Giro, Giro4, ancho, capa, codigo, eje, firma, Ruta (+4 more)

### Community 146 - "DiarioEstadisticasScreen"
Cohesion: 0.27
Nodes (7): AutoFitDiarioValue(), DiarioChipLeyenda(), DiarioEstadisticasScreen(), DiarioGridTarjetas(), DiarioTarjetaMetrica(), DiarioTarjetaResumenBand(), GraficoProgresoDiario()

### Community 148 - "CommonComponents.kt"
Cohesion: 0.08
Nodes (27): BloqueConfiguracion(), HistorialCompetenciasScreen(), AdaptiveActionButton(), AdaptiveBottomBar(), AdaptiveCard(), AdaptiveEmptyState(), AdaptiveIconButton(), AdaptiveSectionHeader() (+19 more)

### Community 150 - "Graphify Repository Instructions"
Cohesion: 0.40
Nodes (5): AST-only graph refresh after code changes, Graph-first structural lookup, Graphify repository instructions, Project knowledge graph, Wiki navigation

### Community 151 - "Scramble Viewer HTML"
Cohesion: 0.40
Nodes (5): Hidden hint facelets, Scramble viewer host HTML, Transparent scramble viewer background, Viewer SVG viewport layout, Scramble preview diagram

### Community 152 - "Bundled Functions G2"
Cohesion: 0.60
Nodes (4): G2(), i(), n(), r()

### Community 153 - "Move Animation Timeline"
Cohesion: 0.40
Nodes (5): getAnimationTimelineLeaf(), getAnimLeaf(), moveDuration(), numAnimatedLeaves(), timestampToIndex()

### Community 154 - "PlanoEstadisticasScreen"
Cohesion: 0.38
Nodes (6): CuadranteMetricaPlano(), GraficoProgresoPlano(), PlanoEstadisticasScreen(), PlanoGridRecords(), PlanoResumenCuadrantes(), PlanoTablaPromedios()

### Community 155 - "ScrambleWebEngine"
Cohesion: 0.35
Nodes (3): ScrambleWebEngine, Bridge, Peticion

### Community 156 - "oI"
Cohesion: 0.33
Nodes (10): appendDefinition(), getMoveFromBits(), identity(), isIdentity(), multiplyByScalar(), oI(), sI(), toKPatternOrbitData() (+2 more)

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

### Community 162 - "Modelo"
Cohesion: 0.18
Nodes (10): cubo(), formatear(), Modelo, cantidad, Hash, identidad, mapas, nombres (+2 more)

### Community 163 - "Engine Bundle License"
Cohesion: 0.50
Nodes (4): @cubing/comlink-everywhere, Apache License 2.0, Google LLC copyright notice, Scramble engine bundled license notice

### Community 164 - "Search Worker License"
Cohesion: 0.50
Nodes (4): @cubing/comlink-everywhere, Apache License 2.0, Google LLC copyright notice, Search worker bundled license notice

### Community 165 - "Scene Ray Intersections"
Cohesion: 0.67
Nodes (4): _0(), intersectObject(), intersectObjects(), kf()

### Community 166 - "Bundled Functions Cu"
Cohesion: 0.67
Nodes (4): bu(), Cu(), Gc(), uE()

### Community 168 - "Launcher Icon Density Variants"
Cohesion: 0.50
Nodes (4): HDPI rounded-square Android launcher icon, HDPI circular Android launcher icon, MDPI rounded-square Android launcher icon, MDPI circular Android launcher icon

### Community 172 - "Puzzle Repetition Order"
Cohesion: 0.67
Nodes (3): Ev(), repetitionOrder(), Tc()

### Community 173 - "A2"
Cohesion: 0.70
Nodes (5): A2(), d(), g(), m(), y()

### Community 174 - "Session Statistics Design"
Cohesion: 0.67
Nodes (3): Sessions and progress statistics, Category-based practice sessions, Solve statistics and progress graph

### Community 195 - "TemaSala"
Cohesion: 0.33
Nodes (6): TemaSala, CLARO, CRONOMETRO, OSCURO, PERSONALIZADO, SISTEMA

### Community 199 - "Gy"
Cohesion: 0.33
Nodes (5): Gy(), a(), h_(), p_(), u_()

### Community 200 - "Q2"
Cohesion: 0.60
Nodes (4): Q2(), n(), r(), s()

### Community 201 - "xu"
Cohesion: 0.70
Nodes (5): xu(), c(), f(), h(), u()

## Knowledge Gaps
- **273 isolated node(s):** `punto`, `normal`, `cantidad`, `identidad`, `nombres` (+268 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1158 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `textoApp()` connect `textoApp` to `EstadisticasScreen`, `TicketCronometro.kt`, `TiempoDetalleSheet.kt`, `Theme Picker and Previews`, `SalasViewModel.kt`, `CuentaGoogle.kt`, `Time Import and Export`, `formatoPromedio`, `App.kt`, `TicketCronometro`, `Sesion`, `PlatformBridge.android.kt`, `Rooms API and Rounds`, `DiarioEstadisticasScreen`, `CommonComponents.kt`, `CompetenciaSimulada`, `PlanoEstadisticasScreen`, `RubikViewModel.kt`, `SalasViewModel`, `CompetenciaViewModel`, `RubikUiState`, `ScrambleDiagramaCanvas.kt`, `ScrambleDiagramaCanvas.kt`, `Room View Model Tests`, `ImportarTiemposSheet.kt`, `tiempoCompactoCronometro`, `CuentaViewModel`, `AjustesScreen.kt`, `TimeCuberDomainTest.kt`, `IdiomaAjuste`, `grafica`, `ArcadeEstadisticasScreen`, `TamanoScramble`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Are the 19 inferred relationships involving `constructor()` (e.g. with `js()` and `Ys()`) actually correct?**
  _`constructor()` has 19 INFERRED edges - model-reasoned connections that need verification._
- **What connects `punto`, `normal`, `cantidad` to the rest of the system?**
  _273 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Scramble Viewer Bundle` be split into smaller, more focused modules?**
  _Cohesion score 0.005260456761611496 - nodes in this community are weakly interconnected._
- **Why does `Tiempo` connect `ScrambleDiagramaCanvas.kt` to `EstadisticasScreen`, `TicketCronometro.kt`, `TiempoDetalleSheet.kt`, `SalasViewModel.kt`, `formatoPromedio`, `App.kt`, `TicketCronometro`, `Sesion`, `DiarioEstadisticasScreen`, `TimeCuberDomainTest`, `CommonComponents.kt`, `CompetenciaSimulada`, `Domain and Persistence Tests`, `PenalizacionTiempo`, `PlanoEstadisticasScreen`, `RubikViewModel.kt`, `TimerState`, `SalasViewModel`, `CompetenciaViewModel`, `Timer and Theme Tests`, `RubikUiState`, `.medir`, `FuenteTimerAjuste`, `tiempoCompactoCronometro`, `AjustesScreen.kt`, `Plumón Share Cards`, `.caja`, `TarjetaDiario`, `Classic Share Cards`, `TimeCuberDomainTest.kt`, `Retro Share Cards`, `Arcade Share Cards`, `grafica`, `LienzoTarjeta`, `ArcadeEstadisticasScreen`?**
  _High betweenness centrality (0.020) - this node is a cross-community bridge._
- **Are the 28 inferred relationships involving `SalasViewModel` (e.g. with `.abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion()` and `.anfitrionConfiguraInspeccionDeLaSiguienteRondaSinCambiarLaActual()`) actually correct?**
  _`SalasViewModel` has 28 INFERRED edges - model-reasoned connections that need verification._
- **Should `Scramble Search Worker` be split into smaller, more focused modules?**
  _Cohesion score 0.015526280414034144 - nodes in this community are weakly interconnected._