# Trabajar en Nuvio Sakura

Lee [AGENTS.md](AGENTS.md) y elige una tarea de [ROADMAP.md](ROADMAP.md). La rama de integración es `main`. Codex y Claude pueden trabajar en paralelo en directorios distintos, incluso si usan la misma máquina.

## 1. Delimitar la tarea

Consulta las [tareas abiertas](https://github.com/ZeykerWR/Nuvio-Sakura/issues) y [PR activas](https://github.com/ZeykerWR/Nuvio-Sakura/pulls). Usa una [ficha de trabajo](https://github.com/ZeykerWR/Nuvio-Sakura/issues/new?template=task.yml) o una PR en borrador para identificar responsable, rama, archivos, dependencias y criterio de aceptación. Si trabajas sin publicar en GitHub, comparte esos datos con quien coordina la integración.

Ejemplo de reparto que evita editar la misma pantalla a la vez.

| Tarea | Directorio de trabajo | Alcance | Cómo comprobarla |
| --- | --- | --- | --- |
| Codex · migración | `sakura-backup` | `features/settings/` y pruebas de copia | Importar una copia v1 ficticia, reiniciar y comparar el perfil |
| Claude · títulos | `sakura-titulos` | `features/anilist/` y pruebas de resolución | Elegir romaji y comprobar el resultado cuando falta la traducción |

Si el selector necesita un ajuste nuevo, acuerda primero la clave, los valores y el comportamiento al faltar la clave. Asigna el cambio en Ajustes a una sola tarea. Las demás pueden trabajar con pruebas del contrato acordado.

## 2. Aislar los cambios

En un clon compartido, ejecuta una vez desde la raíz las líneas de las tareas que vayas a iniciar. Reemplaza los nombres de ejemplo. En máquinas distintas basta con una rama por clon creada a partir de `origin/main`.

```bash
git fetch origin main
git worktree list
git worktree add -b codex/backup-v1 ../sakura-backup origin/main
git worktree add -b claude/titulos ../sakura-titulos origin/main
```

Abre cada asistente en su propio directorio. Verifica con `git status -sb` que el nombre de rama coincide con la tarea. Los worktrees comparten referencias Git, pero cada uno tiene sus archivos, índice y salidas de compilación. No copies credenciales entre ellos. Para publicar una rama autorizada, indica su nombre explícitamente con `git push -u origin HEAD:refs/heads/claude/titulos` o su equivalente para Codex.

## 3. Verificar Android

Usa JDK 17, Android SDK 37.1, NDK 28.2.13676358, Rust y cargo-ndk. Consulta el [flujo de CI](.github/workflows/sakura.yml) para los destinos Rust y opciones de distribución. Una compilación de prueba puede usar un `local.properties` vacío y `ANDROID_HOME` configurado.

```bash
./gradlew :androidApp:assembleFullDebug -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore
./gradlew :composeApp:testAndroidHostTest --tests '*Sakura*Test' --tests '*TrackingSourcesTest' -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore
git diff --check
git diff --cached --check
```

La APK se genera en `androidApp/build/outputs/apk/full/debug/`. Para cambios de migración sigue la [prueba de aceptación](docs/migracion.md). En cambios visuales indica el dispositivo, el tamaño de pantalla y el recorrido probado. Usa material ficticio en las capturas.

## 4. Integrar y entregar

- Abre una PR por tarea hacia `main`. La plantilla pide el efecto visible, los archivos compartidos, las pruebas y qué queda pendiente.
- Integra primero el cambio del que dependan otros. Después actualiza la segunda rama con `git fetch origin main` y `git merge origin/main`. Revisa los conflictos con el responsable del otro cambio y repite las pruebas.
- Deja constancia de la revisión probada y de los pasos pendientes. Al integrar, actualiza el estado de la tarea en la hoja de ruta. Evita usar el README como registro de actividad.
- Para incorporar Enhanced, revisa `git fetch upstream enhanced` y la diferencia con `FETCH_HEAD` en una rama dedicada. Comprueba que `upstream` apunta a [luqmanfadlli/NuvioMobile-Enhanced](https://github.com/luqmanfadlli/NuvioMobile-Enhanced). Revisa especialmente identidad Android, workflows, migración y filtros antes de fusionar.
