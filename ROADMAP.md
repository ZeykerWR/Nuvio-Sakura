# Nuvio Sakura

## Trabajo en paralelo

- **Claude** · [Anime4K en Android](docs/anime4k.md). Motor, shaders, controles y rendimiento.
- **Codex** · Migración, pruebas de compatibilidad, documentación y CI. Coordinar con Claude cualquier cambio de preferencias del reproductor.

## Primera APK

- [x] Importar el historial de enhanced desde 54630d1 y conservar la licencia.
- [x] Separar la identidad Android y configurar el flujo Sakura Android.
- [x] Exponer la copia en Ajustes y probar el lector v1 con datos ficticios.
- [x] Generar y subir la [primera APK fullDebug](https://github.com/ZeykerWR/Nuvio-Sakura/actions/runs/51845146762) desde el commit 8e0499dca.
- [ ] Verificar la instalación simultánea con Enhanced.
- [ ] Migrar en un dispositivo un perfil ficticio de Enhanced 1.1.0. Comprobar tras reiniciar los complementos y su orden, los nombres personalizados de catálogos AIOmetadata, el reproductor, idiomas, apariencia e integraciones. Probar sin red y con complementos inaccesibles.
- [ ] Comprobar colecciones independientes, portadas y reproducción real. Revisar registros de red, plugins, reproductor y actualizador antes de distribuir.

## Especialización

- [x] Ocultar la entrada de TV en directo y aplicar un primer filtro visual en Inicio, Explorar, Biblioteca, catálogos y Búsqueda.
- [ ] Resolver fichas ambiguas con AniList y referencias cruzadas. Evitar páginas vacías en catálogos mixtos, revisar filas de progreso, servidores y recomendaciones. Verificar que películas, OVAs, ONAs y especiales conservan sus fuentes.
- [x] Preferir AniList en perfiles nuevos sin modificar la selección guardada.
- [ ] Revisar OAuth al coexistir con Enhanced y ofrecer títulos en inglés, romaji o japonés con alternativa si faltan traducciones.
- [ ] Diseñar Inicio con «Continuar», «Se emite hoy» y «Esta temporada». Mostrar episodio siguiente, hora local y formato sin adelantar imágenes ni sinopsis. Agrupar Biblioteca por estado de AniList.

## Después

- [ ] Calendario, temporadas, géneros, etiquetas y estudios. Orden de franquicias y relleno opcional.
- [ ] Evaluar el salto de openings y endings disponible en la base.
- [ ] Recomendaciones de AniList y estadísticas personales.
