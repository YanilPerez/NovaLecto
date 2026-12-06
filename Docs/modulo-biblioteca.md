# Módulo de Biblioteca — NovaLecto

## Resumen de implementación

Se implementó el módulo completo de **Biblioteca Digital** para perfiles infantiles (8+ años) siguiendo **Clean Architecture**, **MVVM**, **Compose Multiplatform**, **Koin** y **SQLDelight**, manteniendo la separación estricta por perfil infantil y sin incluir aún el lector de capítulos ni la importación de documentos.

## Arquitectura y cambios realizados

### 1. Dominio y datos (`commonMain`)
- **Modelos de biblioteca** (`composeApp/src/commonMain/kotlin/com/novalecto/domain/model/LibraryModels.kt`):
  - `LibrarySection` (`ALL`, `FAVORITES`, `RECENT`), `LibraryFilter`, `LibraryBookItem`, `LibraryCatalogSnapshot`, `BookDetailInfo` y `ResumeReadingResult`.
- **Casos de uso** (`composeApp/src/commonMain/kotlin/com/novalecto/domain/usecase/LibraryUseCases.kt`):
  - `ObserveLibraryCatalogUseCase`: obtiene los libros publicados y revisados desde `BookRepository` (`observePublishedBooks` y `searchPublishedByTitle` en SQLDelight, con respaldo insensible a tildes), excluye borradores o pendientes de revisión, aplica filtros de edad/género/dificultad y combina favoritos y lecturas recientes del perfil activo.
  - `ObserveBookDetailUseCase`: expone libro publicado, capítulos desde SQLDelight, estado de favorito y progreso de lectura del perfil activo.
  - `ToggleFavoriteBookUseCase`: agrega o quita libros publicados de `FavoriteBook` asociados al `profileId`.
  - `ContinueReadingBookUseCase`: registra o retoma `ReadingProgress` en SQLDelight (capítulo actual, porcentaje y `lastReadAt`) para habilitar "Recientemente leídos" y "Continuar lectura" sin abrir aún el lector completo.
- **Catálogo demostrativo** (`composeApp/src/commonMain/kotlin/com/novalecto/domain/model/DemoLibraryCatalog.kt` y `EnsureDemoLibraryUseCase`):
  - Se amplió con un libro en estado `REVIEWED` con `isReviewed = false` además del borrador `DRAFT`, junto con 6 libros publicados originales claramente etiquetados como `Colección NovaLecto (Demo)`.

### 2. Presentación y navegación (`commonMain`)
- **Portadas ilustradas y etiquetas** (`presentation/library/BookCoverArtwork.kt`, `presentation/library/BookLabels.kt`):
  - Portadas vectoriales dibujadas en `Canvas` (`BookCoverIllustration`) por cada clave `coverPath` y género literario (`Aventura`, `Fantasía`, `Misterio`, `Animales`, `Ciencia`), más etiquetas legibles de edad (`8 a 9 años`, `10 a 11 años`, `12 años o más`), dificultad y longitud.
- **Componentes compartidos** (`presentation/library/LibraryComponents.kt`, `presentation/designsystem/icons/NovaLectoIcons.kt`):
  - `LibraryBadgePill`, `FavoriteToggleIconButton`, `BookReadingProgressBlock` y `ResumeReadingPreviewDialog`.
- **Biblioteca** (`presentation/library/LibraryViewModel.kt`, `presentation/library/LibraryScreen.kt`):
  - Buscador visible por título, pestañas de sección (`Todos`, `Favoritos`, `Recientes`), carrusel horizontal `Recientemente leídos`, chips simples de filtro por edad, género y dificultad, tarjetas responsivas adaptables a 1, 2 o 3 columnas según ancho de pantalla, indicadores de progreso y alternancia de favoritos.
- **Detalle de libro** (`presentation/library/BookDetailViewModel.kt`, `presentation/library/BookDetailScreen.kt`):
  - Diseño adaptable (dos columnas en pantallas anchas, vertical en móviles) con portada ilustrada, autor, descripción, insignias de clasificación, barra de progreso, listado de capítulos con marcador del capítulo actual y acciones de favorito y comenzar/continuar lectura.
- **Integración en inicio, arranque y DI**:
  - `StartupViewModel` ejecuta `EnsureDemoLibraryUseCase` al iniciar la app.
  - `ChildHomeViewModel` y `ChildHomeScreen` integran barra de navegación inferior (`Inicio` / `Biblioteca`), acceso directo a la Biblioteca y tarjeta para retomar la última lectura.
  - `AppDestination`, `NovaLectoNavHost` y `AppModules` registran rutas y dependencias Koin de Biblioteca y Detalle.

## Pruebas y verificación

- **Pruebas nuevas** (`composeApp/src/androidUnitTest/kotlin/com/novalecto/domain/LibraryModuleIntegrationTest.kt`):
  - `publishedBooksExcludeDraftsAndPendingReviewAndSupportSearchAndFilters`: verifica exclusión de borradores y pendientes de revisión, búsqueda por título (directa e insensible a tildes) y filtros por edad, género y dificultad.
  - `favoritesRecentReadsAndContinueReadingAreIsolatedPerProfileAndPersistAcrossRestart`: verifica agregar/quitar favoritos, aislamiento entre perfiles al cambiar de perfil, lecturas recientes, continuar lectura y persistencia completa al cerrar y reabrir SQLite.
- **Comandos ejecutados**:
  - `./gradlew :composeApp:testDebugUnitTest :composeApp:assembleDebug` → `BUILD SUCCESSFUL` (11 pruebas en 5 suites, 0 fallos, 0 omitidas).
