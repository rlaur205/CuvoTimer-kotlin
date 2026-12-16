# Graph Report - CuvoTimer-kotlin  (2026-12-16)

## Corpus Check
- 133 files · ~320,248 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 46 file(s) not represented in the graph (top: .xml 25, .ttf 13, .properties 3)
- WARNING: 46 of 202 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 5115 nodes · 16712 edges · 202 communities (160 shown, 42 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 1053 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `808d51ea`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Scramble Viewer Bundle
- Scramble Search Worker
- Scramble Engine Bundle
- CrearSesionSheet.kt
- ListaTiemposScreen.kt
- Twisty Viewer Options
- Bundled Functions GA
- Timer State and Scrambles
- Bundled Functions GA and RE
- Bundled Functions aA
- Time Import and Export
- EstadisticasScreen.kt
- SalasScreen.kt
- Algorithm Tree Traversal
- toJSON
- CuentaGoogle.kt
- Bundled Functions P
- PlatformBridge.android.kt
- Rooms API and Rounds
- Viewer Canvas and Input
- Sticker Geometry and SVG
- Simulated Competition Rounds
- Bundled Functions g and bg
- Bundled Functions A and wl
- Domain and Persistence Tests
- Tiempo
- Account HTTP API
- Timer and Rooms Integration
- Algorithm Traversal Helpers
- Bundled Functions A and Il
- WebView
- Render Target Allocation
- Room Round Timing
- Competition Settings Storage
- Sticker Creation and Caching
- CompetenciaViewModel
- Timer and Theme Tests
- Bundled Functions BM
- RubikUiState
- Bundled Functions Hg
- Geometry Bounds and Intersections
- Scene Graph Updates
- Scramble State Diagrams
- Native Puzzle Scramblers
- AjustesSalaScreen.kt
- AjustesScreen.kt
- Room View Model Tests
- Puzzle Orbit Definitions
- Vector Matrix Transformations
- .medir
- Timer Fonts and Cards
- Newspaper Theme Components
- Algorithm Transform Operations
- Bundled Functions Jy
- Ticket Theme Components
- EstadisticasCronometroNormal
- Encrypted Account Session Storage
- Bundled Functions uA and E2
- Bundled Functions i3
- Scramble Font Settings
- App Theme Catalog
- Puzzle Sticker Geometry
- Puzzle Orbit Headers
- Solve History and Averages
- Bundled Functions de
- Puzzle Geometry and Rotation
- Bundled Functions Ji
- Account View Model Tests
- ExportadorTiempos.kt
- EstadisticasScreen
- P
- Bundled Functions MM
- Settings Theme Transitions
- Algorithm Move Parsing
- ta
- Puzzle Orbit Format Export
- Derived Reactive Values
- ScrambleWebEngine
- CuentaAjustes.kt
- Plumón Share Cards
- CuvoTimer Project Guide
- IconoPuzzle
- Bundled Functions Ut
- Algorithm Parser Helpers
- Horizonte Share Cards
- VisorScramble.kt
- CuvoTimer Technical Report
- set
- Sesion
- textoApp
- Classic Share Cards
- Algorithm Move Grammar
- avg
- ParidadAndroidTest.kt
- IdiomaAjuste
- Puzzle Icon Drawing
- Bundled Functions _n
- Room WebSocket Transport
- Scramble Build Dependencies
- Algorithm Identity and Moves
- Retro Share Cards
- Arcade Share Cards
- TimerArea
- TiempoDetalleContent
- Bundled Functions D2 and a
- Bundled Functions f3
- DiarioEstadisticasScreen
- mejorTiempo
- Scramble Generator Tests
- MainActivity.kt
- ArcadeEstadisticasScreen
- Account State and Actions
- LienzoTarjeta
- GuardarTextoExportable.android.kt
- TarjetaDiario
- TerminalEstadisticasScreen
- Bundled Functions D2 and gt
- Graphics Loading and Color
- PenalizacionTiempo
- Bundled Functions u3
- TicketCronometro
- ColorListoAjuste
- Puzzle Sticker Masks
- Bundled Functions Uy
- RubikViewModel
- TemaApp.kt
- Theme Preview Types
- ImportarTiemposContent
- DiarioCronometro
- HorizonteCronometro
- MetricaItem
- Bundled Functions Hy
- Bundled Functions ky
- Theme Picker and Previews
- Ki
- Puzzle Move Simulation
- oI
- Camera Projection Settings
- Bundled Functions ry
- formatoPromedio
- Mozilla Public License
- Competition Persistence Design
- Bundled Functions Gy
- Algorithm Playback Controls
- Bundled Functions N2
- Bundled Functions Py
- Bundled Functions R0
- Bundled Functions ty
- CommonComponents.kt
- PlumonCronometro
- Graphify Repository Instructions
- Scramble Viewer HTML
- Bundled Functions G2
- Move Animation Timeline
- Bundled Functions Q2
- Bundled Rendering Functions
- Room Connection States
- Barlow Font License
- Google Sans Font License
- Jost Font License
- Nunito Font License
- Silkscreen Font License
- CuentaDesafio
- Engine Bundle License
- Search Worker License
- Scene Ray Intersections
- Bundled Functions Cu
- AppTab
- Launcher Icon Density Variants
- Scramble Engine Smoke Test
- Puzzle Repetition Order
- AjustesModelo.kt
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
- isIdentical
- .cargarRecientes
- xu
- CompetenciaBackHandler.android.kt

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
10. `CompetenciaScreen()` - 48 edges

## Surprising Connections (you probably didn't know these)
- `Scramble preview diagram` --conceptually_related_to--> `Scramble viewer host HTML`  [INFERRED]
  informe.md → androidApp/src/main/assets/scramble-viewer/index.html
- `rememberTextFilePicker()` --calls--> `ArchivoTextoSeleccionado`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/platform/PlatformBridge.android.kt → androidApp/src/main/kotlin/org/example/project/platform/PlatformBridge.kt
- `Practice competition simulator` --semantically_similar_to--> `Competition rounds and target times`  [INFERRED] [semantically similar]
  README.md → informe.md
- `ArcadeCronometro()` --calls--> `TimerArea()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/cronometro/ArcadeCronometro.kt → androidApp/src/main/kotlin/org/example/project/ui/cronometro/TimerArea.kt
- `CronometroScreen()` --calls--> `TimerArea()`  [INFERRED]
  androidApp/src/main/kotlin/org/example/project/ui/cronometro/CronometroScreen.kt → androidApp/src/main/kotlin/org/example/project/ui/cronometro/TimerArea.kt

## Import Cycles
- None detected.

## Communities (202 total, 42 thin omitted)

### Community 0 - "Scramble Viewer Bundle"
Cohesion: 0.01
Nodes (104): addFoundation(), addMultiListener(), addMultiListener3(), aE(), all(), and(), animFrame(), attributeChangedCallback() (+96 more)

### Community 1 - "Scramble Search Worker"
Cohesion: 0.02
Nodes (87): vs(), Al(), all(), and(), cancelAny(), cancelQuantum(), childAlgNodes(), convert() (+79 more)

### Community 2 - "Scramble Engine Bundle"
Cohesion: 0.01
Nodes (106): all(), and(), apply(), applyAlg(), applyMove(), applyTransformation(), bQ(), Bw() (+98 more)

### Community 3 - "CrearSesionSheet.kt"
Cohesion: 0.11
Nodes (8): tiempoCompactoCronometro(), PuzzleCatalog, MotionSpecs, AppIcons, EstadoScramble, ERROR, LISTO, PREPARANDO

### Community 4 - "ListaTiemposScreen.kt"
Cohesion: 0.07
Nodes (8): arcadeTextoContraste(), BotonCompetencia(), BotonIconoCompetencia(), IntentosCompetencia(), PreviewSampleData, fondoHorizonte(), fondoPlano(), ticketTextoContraste()

### Community 5 - "Twisty Viewer Options"
Cohesion: 0.02
Nodes (87): En(), addElement(), addHint(), B(), clone(), constructor(), Dt(), FS() (+79 more)

### Community 6 - "Bundled Functions GA"
Cohesion: 0.06
Nodes (76): An(), B(), Bn(), Br(), cC(), ce(), cg(), Cn() (+68 more)

### Community 7 - "Timer State and Scrambles"
Cohesion: 0.15
Nodes (5): ScrambleService, Cola, TimerState, currentEpochMillis(), RubikScrambleFlowTest

### Community 8 - "Bundled Functions GA and RE"
Cohesion: 0.06
Nodes (82): aE(), D(), E(), w(), aI(), aw(), br(), catch() (+74 more)

### Community 9 - "Bundled Functions aA"
Cohesion: 0.05
Nodes (63): aA(), AQ(), B0(), BC(), BQ(), C0(), CD(), d() (+55 more)

### Community 10 - "Time Import and Export"
Cohesion: 0.08
Nodes (14): FuenteImportacion, CS_TIMER, CUBE_TIMER, TWISTY_TIMER, generarUuidDeterminista(), ImportacionException, ImportacionTiempos, RegistroImportado (+6 more)

### Community 11 - "EstadisticasScreen.kt"
Cohesion: 0.07
Nodes (13): grafica(), PuntoGrafica, formatoUnDecimal(), BotonTextoSuperior(), EncabezadoClasico(), clickableNoRipple(), rememberAnimatedTemaVisual(), staggeredEntrance() (+5 more)

### Community 12 - "SalasScreen.kt"
Cohesion: 0.06
Nodes (55): TemaVisual, CuentaScreen(), ArcadeBotonPixelCircular(), ArcadeBotonTextoPixel(), ArcadeEncabezadoPellet(), ArcadeEtiquetaPixel(), arcadeParAcento(), ArcadeTopHeader() (+47 more)

### Community 13 - "Algorithm Tree Traversal"
Cohesion: 0.04
Nodes (63): Aa(), Ac(), algToTransformation(), AM(), apply(), applyAlg(), applyMove(), applyTransformation() (+55 more)

### Community 14 - "toJSON"
Cohesion: 0.10
Nodes (18): fl(), getHex(), getHexString(), getHSL(), gf(), Hd(), lerpHSL(), Nt() (+10 more)

### Community 15 - "CuentaGoogle.kt"
Cohesion: 0.13
Nodes (4): CuentaGoogleException, diagnosticarCuenta(), limpiarCredencialGoogle(), obtenerTokenGoogle()

### Community 16 - "Bundled Functions P"
Cohesion: 0.06
Nodes (62): _0(), aA(), AD(), Ba(), bB(), BD(), BL(), Bs() (+54 more)

### Community 17 - "PlatformBridge.android.kt"
Cohesion: 0.11
Nodes (11): AndroidPlatformContext, appVersionString(), findActivity(), KeepScreenOnEffect(), leerTextoConLimite(), OcultarBarraEstado(), platformStorage(), rememberTextFilePicker() (+3 more)

### Community 18 - "Rooms API and Rounds"
Cohesion: 0.09
Nodes (25): codigoSalaValido(), CrearRondaSolicitud, CrearSalaSolicitud, ErrorSalaRespuesta, EstadoRondaSolicitud, EstadoSalaRemoto, esUltimoGanador(), jugadoresPorMedia() (+17 more)

### Community 19 - "Viewer Canvas and Input"
Cohesion: 0.05
Nodes (48): addCSS(), addListener(), addVantage(), algString(), bc(), camera(), canvasInfo(), a() (+40 more)

### Community 20 - "Sticker Geometry and SVG"
Cohesion: 0.05
Nodes (46): notationToExternal(), allstickers(), _B(), bt(), bw(), CB(), concat(), constructor() (+38 more)

### Community 21 - "Simulated Competition Rounds"
Cohesion: 0.09
Nodes (34): CompetenciaSimulada, ConfiguracionCompetencia, FormatoCompetencia, AO5, MO3, marcaCompetencia(), MetaUltimoIntento, Asegurada (+26 more)

### Community 22 - "Bundled Functions g and bg"
Cohesion: 0.07
Nodes (39): G2(), k2(), ao(), ar(), bg(), #C(), ct(), C() (+31 more)

### Community 23 - "Bundled Functions A and wl"
Cohesion: 0.07
Nodes (47): A(), a2(), AE(), CL(), E(), e0(), EL(), f() (+39 more)

### Community 25 - "Tiempo"
Cohesion: 0.17
Nodes (7): exportarTextoPromedio(), extremosParaCompartir(), formatoTiempo(), Tiempo, fuenteTimer(), estadoDiagrama(), ExportadorTextoPromedioTest

### Community 26 - "Account HTTP API"
Cohesion: 0.12
Nodes (9): CuentaApi, CuentaHttpApi, CuentaRespuestaInvalidaException, CuentaSesion, CuentaUsuario, RespuestaError, RespuestaUsuario, SolicitudGoogle (+1 more)

### Community 27 - "Timer and Rooms Integration"
Cohesion: 0.06
Nodes (3): CuentaUiState, CompetenciaUiState, RelojCronometro

### Community 28 - "Algorithm Traversal Helpers"
Cohesion: 0.05
Nodes (58): aC(), Al(), algToTransformation(), aM(), Aw(), basePG(), By(), #C() (+50 more)

### Community 29 - "Bundled Functions A and Il"
Cohesion: 0.07
Nodes (50): eC(), A(), Ba(), Bl(), CC(), dg(), Dt(), E() (+42 more)

### Community 31 - "Render Target Allocation"
Cohesion: 0.07
Nodes (38): dr(), Fr(), Pi(), _allocateTargets(), _applyPMREM(), at(), _blur(), Bn() (+30 more)

### Community 32 - "Room Round Timing"
Cohesion: 0.12
Nodes (6): App(), SalasViewModel, AvancePreparado, SalasSocketListener, Conexion, ResultadoPendiente

### Community 33 - "Competition Settings Storage"
Cohesion: 0.08
Nodes (5): AndroidKeyValueStorage, ArchivoTextoSeleccionado, KeyValueStorage, KeyValueStorage, KeyValueStorage

### Community 34 - "Sticker Creation and Caching"
Cohesion: 0.09
Nodes (19): addTargetListener(), b3(), B_(), by(), ch(), createSticker(), Dy(), E6() (+11 more)

### Community 35 - "CompetenciaViewModel"
Cohesion: 0.18
Nodes (3): ArchivoCompetencias, CompetenciaViewModel, CompetenciaPersistenciaTest

### Community 36 - "Timer and Theme Tests"
Cohesion: 0.14
Nodes (6): InMemoryStorage, AjustesTemporizadorTest, ImportacionArchivosSinteticosTest, PaletasTemaTest, rubikDePrueba(), KeyValueStorage

### Community 37 - "Bundled Functions BM"
Cohesion: 0.09
Nodes (36): AB(), BM(), CM(), cs(), EM(), fs(), gM(), hM() (+28 more)

### Community 38 - "RubikUiState"
Cohesion: 0.15
Nodes (14): AppNormalNochePreview(), AppRetroClaroPreview(), AppRetroOscuroPreview(), AjustesConfig, CronometroNormalSinScramblePreview(), CronometroScreen(), EstadoMezcla(), DiagramaAnclado() (+6 more)

### Community 39 - "Bundled Functions Hg"
Cohesion: 0.06
Nodes (38): _2(), b2(), Be(), dg(), Di(), Dt(), eQ(), et() (+30 more)

### Community 40 - "Geometry Bounds and Intersections"
Cohesion: 0.06
Nodes (41): rr(), addGroup(), af(), Br(), C0(), clampPoint(), computeTangents(), computeVertexNormals() (+33 more)

### Community 41 - "Scene Graph Updates"
Cohesion: 0.05
Nodes (42): so(), add(), attach(), clear(), connect(), createCubie(), createCubieFoundation(), dispatchEvent() (+34 more)

### Community 42 - "Scramble State Diagrams"
Cohesion: 0.12
Nodes (14): FtoState, drawEstadoDiagrama(), drawFtoNet(), drawMegaminxNet(), drawNxNNet(), drawPentagonFace(), drawPyraFace(), drawPyraminxNet() (+6 more)

### Community 43 - "Native Puzzle Scramblers"
Cohesion: 0.15
Nodes (6): NativeScramblers, EstadoEsquinas, MapaEsquinas, Modelo, Vec3, NativeScramblersTest

### Community 44 - "AjustesSalaScreen.kt"
Cohesion: 0.07
Nodes (6): NavegacionSala(), PestanaSala, AJUSTES, CRONOMETRO, ESTADISTICAS, TituloAjusteSala()

### Community 45 - "AjustesScreen.kt"
Cohesion: 0.11
Nodes (5): circuloPlumon(), contornoTinta(), divisorPlumon(), marcoPlumon(), trazoPlumon()

### Community 46 - "Room View Model Tests"
Cohesion: 0.21
Nodes (3): ResultadoRecienteSala, SalasViewModelTest, ApiFalsa

### Community 47 - "Puzzle Orbit Definitions"
Cohesion: 0.12
Nodes (21): describeSet(), diffmvsets(), getKPuzzleDefinition(), getMovesAsPerms(), getmovesets(), getOrbitsDef(), getScramble(), header() (+13 more)

### Community 48 - "Vector Matrix Transformations"
Cohesion: 0.04
Nodes (61): angleTo(), applyAxisAngle(), applyEuler(), applyMatrix3(), applyMatrix4(), applyNormalMatrix(), applyQuaternion(), center() (+53 more)

### Community 50 - "Timer Fonts and Cards"
Cohesion: 0.10
Nodes (23): FuenteTimerAjuste, AVENIR_CONDENSED, AVENIR_NEXT, AVENIR_NEXT_MEDIA, DIN_ALTERNATE, DIN_CONDENSED, FUTURA, HELVETICA_FINA (+15 more)

### Community 51 - "Newspaper Theme Components"
Cohesion: 0.18
Nodes (15): BarraPrensaRegistroDiario(), bordeRasgadoInferior(), DiarioBandaHalftone(), DiarioEncabezadoSeccion(), DiarioEtiquetaImpresa(), diarioParAcento(), DiarioPatternCache, DiarioSelloPrensa() (+7 more)

### Community 52 - "Algorithm Transform Operations"
Cohesion: 0.07
Nodes (30): isIdentical(), isIdentityTransformation(), algToTransformation(), apply(), applyAlg(), applyMove(), applyTransformation(), compose() (+22 more)

### Community 53 - "Bundled Functions Jy"
Cohesion: 0.10
Nodes (11): te(), Jy(), $e(), fe(), Je(), n(), ne(), ot() (+3 more)

### Community 54 - "Ticket Theme Components"
Cohesion: 0.25
Nodes (21): crearPathBoletoCine(), crearPathBoletoDentado(), crearPathBoletoDentadoDoble(), crearPathBoletoPerforadoHorizontal(), crearPathBoletoPerforadoVertical(), crearPathTiraRifaHorizontal(), fondoTicket(), reciboDentadoDoble() (+13 more)

### Community 55 - "EstadisticasCronometroNormal"
Cohesion: 0.23
Nodes (15): BurbujaRecientesClasico(), cronometroEnDosColumnas(), escalaMetricasCronometro(), EstadisticasCronometro(), EstadisticasCronometroNormal(), EstadisticasCronometroNormalPreview(), EstadisticasCronometroRetro(), FilaMetricasNormal() (+7 more)

### Community 56 - "Encrypted Account Session Storage"
Cohesion: 0.11
Nodes (3): CuentaKeystoreSessionStore, CuentaSesionIlegibleException, CuentaSessionStoreException

### Community 57 - "Bundled Functions uA and E2"
Cohesion: 0.09
Nodes (28): ar(), as(), b0(), E2(), fA(), H0(), ha(), HD() (+20 more)

### Community 58 - "Bundled Functions i3"
Cohesion: 0.20
Nodes (27): i3(), A(), Ae(), Be(), C(), ce(), E(), fe() (+19 more)

### Community 59 - "Scramble Font Settings"
Cohesion: 0.12
Nodes (16): FuenteScrambleAjuste, AVENIR_COMPACTA, AVENIR_NEXT, COURIER_NEW, COURIER_NEW_NEGRITA, HELVETICA_NEUE, MENLO, MENLO_NEGRITA (+8 more)

### Community 60 - "App Theme Catalog"
Cohesion: 0.07
Nodes (28): TemaApp, ARENA, ATARDECER, AURORA, AZUL_NOCHE, BOSQUE, CARBON, CEREZA (+20 more)

### Community 61 - "Puzzle Sticker Geometry"
Cohesion: 0.09
Nodes (25): Ai(), allstickers(), Ci(), findface(), fo(), generate2dmapping(), generatesvg(), generateUserFriendly2D() (+17 more)

### Community 62 - "Puzzle Orbit Headers"
Cohesion: 0.11
Nodes (22): Bv(), describeSet(), diffmvsets(), getKPuzzleDefinition(), getMovesAsPerms(), getmovesets(), getOrbitsDef(), getScramble() (+14 more)

### Community 63 - "Solve History and Averages"
Cohesion: 0.28
Nodes (19): fechaHistorial(), InsigniaPenalizacionHistorial(), ListaTiemposNormalPreview(), ListaTiemposScreen(), TiempoGridArcadeCell(), TiempoGridDiarioCell(), TiempoGridNormalCard(), TiempoGridPlanoCell() (+11 more)

### Community 64 - "Bundled Functions de"
Cohesion: 0.09
Nodes (15): A2(), d(), g(), m(), y(), ay(), de(), se() (+7 more)

### Community 65 - "Puzzle Geometry and Rotation"
Cohesion: 0.10
Nodes (24): allstickers(), cE(), Da(), findface(), generate2dmapping(), generatesvg(), generateUserFriendly2D(), genperms() (+16 more)

### Community 66 - "Bundled Functions Ji"
Cohesion: 0.08
Nodes (27): AC(), B(), bi(), bn(), bo(), _E(), IC(), Ji() (+19 more)

### Community 67 - "Account View Model Tests"
Cohesion: 0.22
Nodes (4): CuentaApiException, CuentaViewModelTest, CuentaApiFalsa, SesionFalsa

### Community 68 - "ExportadorTiempos.kt"
Cohesion: 0.16
Nodes (6): ExportacionException, ExportadorTiempos, FormatoExportacion, CS_TIMER, CSV, TWISTY_TIMER

### Community 69 - "EstadisticasScreen"
Cohesion: 0.18
Nodes (13): AutoFitRetroMetricValue(), DetallePromedioState, DetalleTiemposPromedioContent(), EncabezadoHorizonteEstadistico(), EstadisticasBodyNormal(), EstadisticasBodyRetro(), EstadisticasNormalPreview(), EstadisticasScreen() (+5 more)

### Community 70 - "P"
Cohesion: 0.07
Nodes (40): wB(), _0(), AD(), basePG(), BD(), BM(), Ca(), Cl() (+32 more)

### Community 71 - "Bundled Functions MM"
Cohesion: 0.13
Nodes (24): aM(), as(), CM(), dM(), FM(), gM(), hM(), IM() (+16 more)

### Community 72 - "Settings Theme Transitions"
Cohesion: 0.19
Nodes (13): adaptiveSliderColors(), AjustesNormalPreview(), AjustesScreen(), BrutalOptionChip(), DisenoPreviewCard(), EncabezadoAjustes(), FilaToggleAdaptive(), FilaValorAdaptive() (+5 more)

### Community 73 - "Algorithm Move Parsing"
Cohesion: 0.14
Nodes (23): Nt(), St(), mustBeAtEndOfInput(), mustConsumeNext(), parseAlg(), parseAlgWithStopping(), parseAmount(), parseAmountAndTrackEmptyAbsAmount() (+15 more)

### Community 74 - "ta"
Cohesion: 0.09
Nodes (29): B2(), C2(), Ds(), FD(), hD(), I2(), J2(), ja() (+21 more)

### Community 75 - "Puzzle Orbit Format Export"
Cohesion: 0.09
Nodes (29): appendDefinition(), Bi(), describeSet(), diffmvsets(), EI(), getKPuzzleDefinition(), getMoveFromBits(), getMovesAsPerms() (+21 more)

### Community 76 - "Derived Reactive Values"
Cohesion: 0.11
Nodes (19): as(), basePG(), Bw(), cs(), derive(), deriveFromPromiseOrValue(), EE(), jc() (+11 more)

### Community 77 - "ScrambleWebEngine"
Cohesion: 0.35
Nodes (3): ScrambleWebEngine, Bridge, Peticion

### Community 78 - "CuentaAjustes.kt"
Cohesion: 0.10
Nodes (15): DivisorAdaptive(), BotonGoogle(), FuenteSelectorContent(), FuenteSelectorPreview(), FuenteSelectorSheet(), IdiomaPreview(), IdiomaSelectorContent(), IdiomaSelectorSheet() (+7 more)

### Community 80 - "CuvoTimer Project Guide"
Cohesion: 0.12
Nodes (22): Accounts service base URL, Android application module, Android Gradle debug build and unit tests, Android OAuth client registration, Android SDK 37.1 and minimum API 24, Clásico and Retro themes, csTimer, CubeTime and Twisty Timer imports, Cuvo public profile name (+14 more)

### Community 81 - "IconoPuzzle"
Cohesion: 0.24
Nodes (15): contarCaracteresNombreSesion(), PuzzleOption, AdaptiveActionButton(), rememberBrutalPressOffset(), IconoPuzzle(), CrearSesionArcade(), CrearSesionContent(), CrearSesionDiario() (+7 more)

### Community 82 - "Bundled Functions Ut"
Cohesion: 0.19
Nodes (21): gy(), a4(), b4(), c4(), eo(), f4(), g4(), h4() (+13 more)

### Community 83 - "Algorithm Parser Helpers"
Cohesion: 0.10
Nodes (31): expand(), experimentalExpand(), experimentalLeafMoves(), invert(), modified(), mt(), mustBeAtEndOfInput(), mustConsumeNext() (+23 more)

### Community 85 - "VisorScramble.kt"
Cohesion: 0.16
Nodes (4): VisorScramble(), object@L52, WebView, WebViewClient

### Community 86 - "CuvoTimer Technical Report"
Cohesion: 0.14
Nodes (21): Android document picker, Backup format compatibility, Champion, finalist and eliminated outcomes, Competition rounds and target times, Deterministic imported session identifiers, Former androidApp activity module, Former Compose Multiplatform architecture, Former shared module and platform adapters (+13 more)

### Community 87 - "set"
Cohesion: 0.12
Nodes (20): addFreshListener(), addRawListener(), canReuse(), canReuseValue(), experimentalDownloadScreenshot(), get(), K6(), markStale() (+12 more)

### Community 88 - "Sesion"
Cohesion: 0.24
Nodes (11): Sesion, ExportarTiemposSheet(), SesionesNormalPreview(), SesionesScreen(), SesionRowArcadeCard(), SesionRowDiarioCard(), SesionRowNormalCard(), SesionRowPlanoCard() (+3 more)

### Community 89 - "textoApp"
Cohesion: 0.15
Nodes (13): TamanoScramble, GRANDE, MEDIANO, PEQUENO, EventoOption, textoApp(), SelectorVarianteTema(), nombreFuente() (+5 more)

### Community 91 - "Algorithm Move Grammar"
Cohesion: 0.18
Nodes (19): Bt(), mustBeAtEndOfInput(), mustConsumeNext(), parseAlg(), parseAlgWithStopping(), parseAmount(), parseAmountAndTrackEmptyAbsAmount(), parseMove() (+11 more)

### Community 92 - "avg"
Cohesion: 0.30
Nodes (15): avg(), calcularAvg(), calcularMo3(), mediaTotal(), mejorVentanaPB(), mo3(), pbAvg(), pbMo3() (+7 more)

### Community 93 - "ParidadAndroidTest.kt"
Cohesion: 0.09
Nodes (15): desviacion(), formatoDosDecimales(), sesionesOrdenadas(), tiemposOrdenados(), CriterioSesiones, CANTIDAD, CATEGORIA, FECHA (+7 more)

### Community 94 - "IdiomaAjuste"
Cohesion: 0.15
Nodes (10): IdiomaAjuste, CHINO_SIMPLIFICADO, CHINO_TRADICIONAL, ENGLISH, ESPANOL, FRANCES, PORTUGUES, SISTEMA (+2 more)

### Community 95 - "Puzzle Icon Drawing"
Cohesion: 0.17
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

### Community 102 - "TimerArea"
Cohesion: 0.12
Nodes (10): PrecisionAjuste, CENTESIMAS, MILESIMAS, PlanoCronometro(), ReglaRecientesPlano(), SlotCotaCronometroPlano(), EtiquetaRecordCronometro(), TimerArea() (+2 more)

### Community 103 - "TiempoDetalleContent"
Cohesion: 0.35
Nodes (10): ScrambleDiagramaCanvas(), TiempoDetalleArcade(), TiempoDetalleContent(), TiempoDetalleDiario(), TiempoDetalleIlustrado(), TiempoDetalleNormalPreview(), TiempoDetallePlano(), TiempoDetalleSheet() (+2 more)

### Community 104 - "Bundled Functions D2 and a"
Cohesion: 0.30
Nodes (15): D2(), a(), c(), d(), E(), f(), g(), h() (+7 more)

### Community 105 - "Bundled Functions f3"
Cohesion: 0.30
Nodes (14): f3(), a(), c(), d(), f(), h(), i(), l() (+6 more)

### Community 106 - "DiarioEstadisticasScreen"
Cohesion: 0.27
Nodes (7): AutoFitDiarioValue(), DiarioChipLeyenda(), DiarioEstadisticasScreen(), DiarioGridTarjetas(), DiarioTarjetaMetrica(), DiarioTarjetaResumenBand(), GraficoProgresoDiario()

### Community 107 - "mejorTiempo"
Cohesion: 0.26
Nodes (8): extremosDePromedio(), ExtremosPromedio, mejorTiempo(), peorTiempo(), ArcadeCronometro(), DivisorVerticalArcade(), RecientesArcadeCinta(), SlotMarcadorArcade()

### Community 109 - "MainActivity.kt"
Cohesion: 0.15
Nodes (3): AppAndroidPreview(), MainActivity, contextoConIdioma()

### Community 110 - "ArcadeEstadisticasScreen"
Cohesion: 0.29
Nodes (7): ArcadeEstadisticasScreen(), ArcadeHudConsoleOverview(), ArcadeHudSlot(), ArcadeLeaderboardCell(), ArcadeLeaderboardTable(), AutoFitArcadeValue(), GraficoProgresoArcade()

### Community 113 - "GuardarTextoExportable.android.kt"
Cohesion: 0.23
Nodes (4): GuardadoTextoViewModel, rememberGuardarTextoExportable(), GuardarTextoExportable, TextoExportable

### Community 115 - "TerminalEstadisticasScreen"
Cohesion: 0.42
Nodes (7): AutoFitTerminalValue(), GraficoProgresoTerminal(), TerminalEstadisticasScreen(), TerminalHeroCell(), TerminalMatrixGrid(), TerminalMiniCell(), TerminalPaneHeader()

### Community 116 - "Bundled Functions D2 and gt"
Cohesion: 0.25
Nodes (9): At(), c2(), D2(), gt(), L2(), M2(), t2(), w2() (+1 more)

### Community 117 - "Graphics Loading and Color"
Cohesion: 0.20
Nodes (12): convertSRGBToLinear(), copySRGBToLinear(), fn(), getDataURL(), d(), Jd(), load(), c() (+4 more)

### Community 118 - "PenalizacionTiempo"
Cohesion: 0.24
Nodes (6): PenalizacionTiempo, DNF, MAS_DOS, NINGUNA, nombrePenalizacion(), FormatoCronometroTest

### Community 119 - "Bundled Functions u3"
Cohesion: 0.33
Nodes (9): u3(), c(), d(), f(), g(), h(), p(), u() (+1 more)

### Community 120 - "TicketCronometro"
Cohesion: 0.33
Nodes (6): CuponAccionHeader(), DivisorPunteadoCupon(), DivisorVerticalBoleto(), SlotBoletoCronometro(), TicketCronometro(), TiraRifaRecientesTicket()

### Community 121 - "ColorListoAjuste"
Cohesion: 0.20
Nodes (6): ColorListoAjuste, AMARILLO, AZUL, MORADO, NARANJA, VERDE

### Community 122 - "Puzzle Sticker Masks"
Cohesion: 0.22
Nodes (6): ed(), fs(), hx(), stickeringMask(), vE(), y()

### Community 123 - "Bundled Functions Uy"
Cohesion: 0.24
Nodes (6): Uy(), a(), l(), o(), zy(), e()

### Community 124 - "RubikViewModel"
Cohesion: 0.08
Nodes (5): TemaRetro, CLARO, OSCURO, SISTEMA, RubikViewModel

### Community 125 - "TemaApp.kt"
Cohesion: 0.13
Nodes (8): BloqueTema, PROGRESO, PROMEDIOS, RECORDS, RESUMEN, contrasteWcag(), EstiloBloqueTema, estiloCronometro()

### Community 126 - "Theme Preview Types"
Cohesion: 0.20
Nodes (10): TipoDisenoPreview, ARCADE, CLASICO, DIARIO, HORIZONTE, PLANO, PLUMON, RETRO (+2 more)

### Community 127 - "ImportarTiemposContent"
Cohesion: 0.29
Nodes (6): FilaFuenteRetro(), FilaResumenImportacion(), formatoEntero(), ImportarTiemposContent(), ImportarTiemposNormalPreview(), ImportarTiemposSheet()

### Community 128 - "DiarioCronometro"
Cohesion: 0.33
Nodes (5): DiarioCeldaResumen(), DiarioCronometro(), DiarioOrnamentoPrensa(), FolioMetricasDiario(), RecientesDiarioCinta()

### Community 129 - "HorizonteCronometro"
Cohesion: 0.33
Nodes (5): BotonHorizonte(), FilaMetricasHorizonte(), HorizonteCronometro(), RecientesHorizonte(), SeparadorVerticalHorizonte()

### Community 130 - "MetricaItem"
Cohesion: 0.19
Nodes (15): MetricaItem, CuadranteMetricaPlano(), GraficoProgresoPlano(), PlanoEstadisticasScreen(), PlanoGridRecords(), PlanoResumenCuadrantes(), PlanoTablaPromedios(), GraficoProgresoTicket() (+7 more)

### Community 131 - "Bundled Functions Hy"
Cohesion: 0.22
Nodes (3): Hy(), Wy(), i()

### Community 132 - "Bundled Functions ky"
Cohesion: 0.25
Nodes (5): ky(), g(), I(), m(), y()

### Community 133 - "Theme Picker and Previews"
Cohesion: 0.39
Nodes (5): MiniaturaTema(), TarjetaTema(), TemaSelectorContent(), TemaSelectorNormalEnglishPreview(), TemaSelectorSheet()

### Community 134 - "Ki"
Cohesion: 0.17
Nodes (11): deserialize(), dn(), Fn(), IC(), Ji(), Jo(), Ki(), serialize() (+3 more)

### Community 135 - "Puzzle Move Simulation"
Cohesion: 0.32
Nodes (5): applyScramble(), applyToken(), CubeColorIndex, rotateFaceCCW(), rotateFaceCW()

### Community 136 - "oI"
Cohesion: 0.33
Nodes (10): appendDefinition(), getMoveFromBits(), identity(), isIdentity(), multiplyByScalar(), oI(), sI(), toKPatternOrbitData() (+2 more)

### Community 137 - "Camera Projection Settings"
Cohesion: 0.29
Nodes (7): clearViewOffset(), getFilmHeight(), getFilmWidth(), getFocalLength(), setFocalLength(), setViewOffset(), updateProjectionMatrix()

### Community 138 - "Bundled Functions ry"
Cohesion: 0.33
Nodes (3): ry(), c(), h()

### Community 140 - "Mozilla Public License"
Cohesion: 0.29
Nodes (7): Mozilla Foundation license stewardship, Mozilla Public License 2.0, MPL-covered software and modifications, MPL executable-form distribution, MPL larger work distribution, MPL notice preservation, MPL source-form distribution

### Community 141 - "Competition Persistence Design"
Cohesion: 0.29
Nodes (7): Independent competition persistence, Internal JSON storage and migration, Private SharedPreferences for small settings, Competition inspection warnings at 8 and 12 seconds, Independent competition history, Local app data, Practice competition simulator

### Community 142 - "Bundled Functions Gy"
Cohesion: 0.33
Nodes (5): Gy(), a(), h_(), p_(), u_()

### Community 143 - "Algorithm Playback Controls"
Cohesion: 0.40
Nodes (6): jumpToEnd(), jumpToStart(), onPlayingProp(), pause(), play(), playPause()

### Community 144 - "Bundled Functions N2"
Cohesion: 0.40
Nodes (3): N2(), l(), o()

### Community 146 - "Bundled Functions R0"
Cohesion: 0.47
Nodes (4): R0(), i(), o(), r()

### Community 147 - "Bundled Functions ty"
Cohesion: 0.47
Nodes (5): ty(), a(), c(), f(), o()

### Community 148 - "CommonComponents.kt"
Cohesion: 0.12
Nodes (18): HistorialCompetenciasScreen(), AdaptiveBottomBar(), AdaptiveCard(), AdaptiveEmptyState(), AdaptiveIconButton(), AdaptiveSectionHeader(), BloqueEstadisticoCard(), BrutalBox() (+10 more)

### Community 149 - "PlumonCronometro"
Cohesion: 0.33
Nodes (4): BotonPlumon(), FilaMetricasPlumon(), PlumonCronometro(), RecientesPlumon()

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

### Community 154 - "Bundled Functions Q2"
Cohesion: 0.60
Nodes (4): Q2(), n(), r(), s()

### Community 155 - "Bundled Rendering Functions"
Cohesion: 0.60
Nodes (4): Qy(), E(), I(), M()

### Community 156 - "Room Connection States"
Cohesion: 0.40
Nodes (5): ConexionSala, CONECTADA, CONECTANDO, DESCONECTADA, RECONECTANDO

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

### Community 167 - "AppTab"
Cohesion: 0.33
Nodes (6): AppTab, AJUSTES, CRONOMETRO, ESTADISTICAS, SESIONES, TIEMPOS

### Community 168 - "Launcher Icon Density Variants"
Cohesion: 0.50
Nodes (4): HDPI rounded-square Android launcher icon, HDPI circular Android launcher icon, MDPI rounded-square Android launcher icon, MDPI circular Android launcher icon

### Community 172 - "Puzzle Repetition Order"
Cohesion: 0.67
Nodes (3): Ev(), repetitionOrder(), Tc()

### Community 174 - "Session Statistics Design"
Cohesion: 0.67
Nodes (3): Sessions and progress statistics, Category-based practice sessions, Solve statistics and progress graph

### Community 195 - "TemaSala"
Cohesion: 0.33
Nodes (6): TemaSala, CLARO, CRONOMETRO, OSCURO, PERSONALIZADO, SISTEMA

### Community 196 - "isIdentical"
Cohesion: 0.33
Nodes (6): gv(), isIdentical(), isIdentityTransformation(), mv(), pv(), yv()

### Community 197 - ".cargarRecientes"
Cohesion: 0.40
Nodes (4): FirmaRecientesSala, firmaRecientesSala(), RecientesRecuperadosSala, validarPaginaHistorial()

### Community 198 - "xu"
Cohesion: 0.70
Nodes (5): xu(), c(), f(), h(), u()

## Knowledge Gaps
- **191 isolated node(s):** `Asegurada`, `Inalcanzable`, `Dnf`, `Marca`, `Pendiente` (+186 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1044 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `constructor()` connect `Twisty Viewer Options` to `Scramble Viewer Bundle`, `Bundled Functions de`, `Puzzle Geometry and Rotation`, `Bundled Functions GA and RE`, `Scene Graph Updates`, `Geometry Bounds and Intersections`, `Camera Projection Settings`, `Derived Reactive Values`, `Algorithm Tree Traversal`, `Viewer Canvas and Input`, `Bundled Functions Jy`, `Graphics Loading and Color`, `Bundled Functions A and wl`, `Puzzle Sticker Masks`, `Algorithm Traversal Helpers`, `Bundled Functions A and Il`, `Puzzle Orbit Headers`, `Render Target Allocation`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **Are the 19 inferred relationships involving `constructor()` (e.g. with `js()` and `Ys()`) actually correct?**
  _`constructor()` has 19 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Asegurada`, `Inalcanzable`, `Dnf` to the rest of the system?**
  _191 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Scramble Viewer Bundle` be split into smaller, more focused modules?**
  _Cohesion score 0.005251502689022461 - nodes in this community are weakly interconnected._
- **Why does `textoApp()` connect `textoApp` to `DiarioCronometro`, `HorizonteCronometro`, `MetricaItem`, `CrearSesionSheet.kt`, `ListaTiemposScreen.kt`, `Theme Picker and Previews`, `Time Import and Export`, `EstadisticasScreen.kt`, `SalasScreen.kt`, `CuentaGoogle.kt`, `PlatformBridge.android.kt`, `CommonComponents.kt`, `Simulated Competition Rounds`, `PlumonCronometro`, `Timer and Rooms Integration`, `Room Round Timing`, `CompetenciaViewModel`, `RubikUiState`, `Scramble State Diagrams`, `AjustesSalaScreen.kt`, `AjustesScreen.kt`, `Room View Model Tests`, `EstadisticasCronometroNormal`, `Solve History and Averages`, `ExportadorTiempos.kt`, `.cargarRecientes`, `EstadisticasScreen`, `Settings Theme Transitions`, `CuentaAjustes.kt`, `IconoPuzzle`, `Sesion`, `IdiomaAjuste`, `TimerArea`, `TiempoDetalleContent`, `DiarioEstadisticasScreen`, `mejorTiempo`, `MainActivity.kt`, `ArcadeEstadisticasScreen`, `Account State and Actions`, `TerminalEstadisticasScreen`, `PenalizacionTiempo`, `TicketCronometro`, `ImportarTiemposContent`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Are the 28 inferred relationships involving `SalasViewModel` (e.g. with `.abrirEstadisticasDuranteElSolveNoReiniciaLaMedicion()` and `.anfitrionConfiguraInspeccionDeLaSiguienteRondaSinCambiarLaActual()`) actually correct?**
  _`SalasViewModel` has 28 INFERRED edges - model-reasoned connections that need verification._
- **Should `Scramble Search Worker` be split into smaller, more focused modules?**
  _Cohesion score 0.01568627450980392 - nodes in this community are weakly interconnected._