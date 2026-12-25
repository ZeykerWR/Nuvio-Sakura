# Anime4K en Android · Claude

**Responsable asignado por el usuario** — Claude. Rama sugerida `claude/anime4k` desde `origin/main`. Si ya existe una rama de trabajo, conserva esa rama. Codex mantiene la migración general y la CI. Antes de cambiar el formato de copia o los ajustes compartidos, coordina las claves con la otra tarea.

## Punto de partida

Enhanced ya incorpora reescalado 2× y nitidez para ExoPlayer y libmpv. El objetivo inicial es comprobar el comportamiento de ambos motores en Sakura y mejorar los problemas que se puedan reproducir. Revisa primero estos archivos.

- [AnimeShaders.kt](../composeApp/src/androidMain/kotlin/com/nuvio/app/features/player/anime/AnimeShaders.kt) construye las cadenas de efectos, prepara los archivos de mpv y calcula el tamaño objetivo. Examina los valores mínimos de 2560 y 1440 y la condición de reescalado antes de cambiar la carga de GPU.
- [AnimeEnhancementControls.kt](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/AnimeEnhancementControls.kt) contiene los controles compartidos. Acota los cambios a Android.
- [Shaders GLSL](../composeApp/src/androidMain/assets/anime4k/) y [licencia](../composeApp/src/androidMain/assets/licenses/anime4k.txt). Conserva la atribución.
- [Pruebas Android](../composeApp/src/androidHostTest/kotlin/com/nuvio/app/features/player/anime/) para el análisis GLSL y los controles.

## Qué comprobar

1. Reproduce el mismo clip de prueba autorizado en ExoPlayer y libmpv. Compara efecto desactivado, reescalado, nitidez y combinación a 720p y 1080p. Anota resolución física, GPU, versión de Android y motor.
2. Prueba pausa, búsqueda, subtítulos, rotación y cambio de episodio. Comprueba que se puede desactivar el efecto sin reiniciar la app. Si un dispositivo no admite el efecto, debe seguir reproduciendo el vídeo.
3. Compara fotogramas perdidos, temperatura y consumo en condiciones equivalentes. Documenta las medidas disponibles. Mantén separadas las pruebas de CPU de la validación real en GPU.
4. Verifica que una copia v1 restaura `android_anime_upscale_enabled` y `android_anime_line_sharpen_enabled`. Revisa la persistencia del modo de nitidez. Si requiere una nueva clave, acuerda su valor por defecto para copias antiguas.
5. Entrega la rama y el SHA con resultados por dispositivo, limitaciones y cualquier dependencia pendiente.

```bash
./gradlew :composeApp:testAndroidHostTest --tests '*MpvUserShaderTest' --tests '*AnimeEnhancementControlsTest' -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore
./gradlew :androidApp:assembleFullDebug -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore
```
