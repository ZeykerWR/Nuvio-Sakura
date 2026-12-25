# Instrucciones compartidas para Nuvio Sakura

Codex y Claude usan este archivo como guía común. Lee [README.md](README.md) para entender el producto, [ROADMAP.md](ROADMAP.md) para conocer el estado y [CONTRIBUTING.md](CONTRIBUTING.md) para trabajar en paralelo y verificar los cambios.

## Antes de editar

1. Inspecciona `git status -sb`, `git branch --show-current`, `git worktree list` y las ramas o PR activas. Conserva siempre los cambios ajenos.
2. Define una tarea con objetivo comprobable, responsable, rama y rutas previstas. Consulta la incidencia o PR de la otra persona o agente. Si no tienes acceso a GitHub, documenta el alcance en la entrega local.
3. Usa una rama y un directorio independientes por tarea. Si dos tareas tocan el mismo contrato o pantalla, separa primero la interfaz compartida o acuerda el orden de integración. Nunca restaures, limpies o sobrescribas trabajo ajeno para resolver un conflicto.
4. Modifica solo las rutas necesarias. Evita reformateos globales. Coordina cambios en Gradle, manifiestos, navegación, modelos compartidos, recursos de traducción y flujos de CI.

## Decisiones de producto

- Aplicación Android dedicada al anime. Mantén la fluidez, la estética, el reproductor y los complementos de Enhanced. Reutiliza las capas existentes de Kotlin y Compose.
- Conserva `com.zeykerwr.nuvio.sakura` con sufijo `.debug` en pruebas. Mantén los espacios de nombres internos para facilitar futuras fusiones.
- Filtra en presentación. Preserva los identificadores de origen, los catálogos AIOmetadata, el orden, los nombres, la paginación y los datos sincronizados. Comprueba películas, series, OVAs, ONAs y especiales. Mantén IPTV fuera de la interfaz.
- El descubrimiento, las temporadas históricas y futuras y las fichas deben funcionar sin cuenta ni AIOmetadata. Usa [la especificación de descubrimiento](docs/descubrimiento.md) y cita el identificador de tarea de [ROADMAP.md](ROADMAP.md) al coordinar cambios.
- Para Inicio y Explorar sigue la [guía de tarjetas](docs/tarjetas.md). Usa ilustraciones propias y títulos localizables en Compose. Conserva la personalización de Enhanced y las imágenes importadas.
- Prefiere AniList en perfiles nuevos. Respeta las preferencias existentes y el funcionamiento sin sesión. No inventes equivalencias entre temporadas o episodios.
- Mantén la lectura directa de `nuvio_settings_config` v1 de Enhanced 1.1.0, valores tipados, JSON anidado y campos desconocidos. Las colecciones tienen un formato independiente con portadas y carpetas.
- Nunca incluyas copias reales, tokens, claves, URLs privadas o propiedades locales en Git, mensajes de diagnóstico, capturas, pruebas ni APK. Usa datos inventados y dominios .invalid.

## Mapa técnico

Las rutas de funciones parten de `composeApp/src/commonMain/kotlin/com/nuvio/app/features/`.

| Área | Punto de entrada |
| --- | --- |
| Migración | `settings/SettingsConfigTransfer.kt`, `settings/SettingsBackupJson.kt`, `../core/sync/SyncPreferenceJson.kt` |
| Colecciones | `collection/CollectionRepository.kt`, `collection/CollectionJsonPreserver.kt` |
| Catálogos | `home/SakuraCatalog.kt` y pantallas de `home`, `catalog`, `search` y `library` |
| Seguimiento | `tracking/TrackingSources.kt` y `anilist/` |
| Reproducción | `player/` y las implementaciones específicas de Android |

## Antes de entregar

- Ejecuta las pruebas pertinentes y compila fullDebug tras cambios importantes. Distingue las verificaciones aisladas, la CI, la instalación y las pruebas en dispositivo. Indica los bloqueos concretos.
- Revisa `git diff --check` y el contenido preparado para commit. Actualiza la documentación si cambia el uso. Actualiza solo la tarea afectada del roadmap al integrar.
- Entrega el SHA, las rutas cambiadas, las pruebas con su resultado, las limitaciones y cualquier dependencia para la siguiente tarea. No publiques versiones ni fuerces ramas compartidas.
- Mantén historial, atribuciones y GPL-3.0. El origen de actualizaciones es `luqmanfadlli/NuvioMobile-Enhanced`, rama `enhanced`. No sustituyas la base sin consultar.
