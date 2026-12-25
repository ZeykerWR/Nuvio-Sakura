# 🌸 Nuvio Sakura

**Anime en Android, desde el primer episodio hasta el último especial.**

Sakura es una edición independiente de [Nuvio Mobile Enhanced](https://github.com/luqmanfadlli/NuvioMobile-Enhanced) para quienes siguen anime. Conserva su reproductor, sus complementos y la posibilidad de organizar tus propias colecciones. El foco de Sakura está en tres preguntas que surgen al seguir una serie semana a semana.

- **¿Qué me toca ver?** Queremos reunir el siguiente episodio, la fecha de emisión en tu zona horaria y tu progreso de AniList, sin destripar lo que viene.
- **¿Dónde encaja esta película?** Una franquicia puede repartir su historia entre temporadas, películas, OVAs, ONAs y especiales. Queremos mostrar cómo se relacionan y cuándo ver cada entrega.
- **¿Cómo se llama en mi catálogo?** El objetivo es encontrar una obra por sus distintos nombres y leer el título en inglés, romaji o japonés según tu preferencia.

[Estado de la APK](https://github.com/ZeykerWR/Nuvio-Sakura/actions/workflows/sakura.yml) · [Hoja de ruta](ROADMAP.md) · [Guía de colaboración](CONTRIBUTING.md)

## Hacia dónde va Sakura

La primera experiencia que queremos ofrecer es abrir **Explorar → Temporadas**, elegir cualquier año y recorrer invierno, primavera, verano, otoño o el año completo sin instalar AIOmetadata ni iniciar sesión. **Próximos estrenos** reunirá las obras anunciadas para lo que queda de año, el siguiente y las que aún no tienen fecha. El calendario mostrará la emisión de episodios en hora local.

La [guía visual de tarjetas](docs/tarjetas.md) recoge el diseño previsto de Inicio y Explorar, desde las cuatro estaciones ilustradas hasta los accesos por estudios y décadas. Consulta la [especificación de descubrimiento](docs/descubrimiento.md) para ver cómo se podrán convertir los filtros en catálogos de Inicio.

## Qué cambia hoy

| Área | Implementado en el código de Sakura |
| --- | --- |
| Inicio y Explorar | Filtrado visual según el catálogo, los identificadores y los metadatos de anime. Se oculta el acceso a IPTV en navegación y ajustes. |
| Búsqueda y Biblioteca | Se admiten películas y series identificadas como anime, incluidas las procedentes de catálogos mixtos. |
| Seguimiento | AniList es la primera opción para perfiles nuevos. Se respeta el proveedor elegido anteriormente. Sin sesión de AniList, la biblioteca puede seguir funcionando en local. |
| Migración | Acceso al selector de archivos de Android desde Ajustes, lectura del formato v1 de Enhanced y gestión independiente de colecciones. |
| Instalación | Identificador propio para que puedas probar Sakura junto a Enhanced. |

**En desarrollo.** El filtro todavía puede ocultar un anime sin metadatos suficientes o dejar pasar algún título de un catálogo mal etiquetado. La verificación en dispositivo sigue pendiente. El calendario, el orden de franquicias y el selector global de títulos forman parte de la [hoja de ruta](ROADMAP.md).

### Por qué conservamos tus catálogos

Una película de anime puede llegar desde AIOmetadata como `movie` y una OVA como `series`. Eliminar esos tipos al importar dejaría huecos en tu biblioteca. Sakura conserva los datos y decide qué mostrar al dibujar cada pantalla. Así se mantienen el orden, los nombres personalizados y las referencias que necesitan los complementos.

## Probar Sakura

Abre [Sakura Android](https://github.com/ZeykerWR/Nuvio-Sakura/actions/workflows/sakura.yml), elige una ejecución de `main` y busca **androidApp-full-debug.apk** en *Artifacts* cuando termine la compilación. GitHub requiere iniciar sesión para descargar el archivo. Es una compilación de prueba con firma de depuración. Una nueva ejecución puede usar una firma distinta. Guarda una copia antes de reinstalar.

Sakura no distribuye anime ni incluye cuentas personales. Necesitas tus propias fuentes y acceso autorizado al contenido.

## Migrar desde Nuvio Enhanced 2.0

1. **Exporta desde Enhanced.** Para conservar complementos, activa la inclusión de datos sensibles. Mantén el archivo en privado. Puede contener claves y direcciones de acceso. Si ya tienes un JSON `nuvio_settings_config` de esquema 1, úsalo directamente.
2. **Elige el perfil de destino en Sakura.** Abre **Ajustes → Copia de seguridad → Importar copia de Nuvio Enhanced**. Selecciona el JSON original y confirma solo si confías en su origen. Los ajustes incluidos sustituyen los actuales.
3. **Comprueba la restauración.** Con conexión a internet, comprueba los complementos, el orden y los nombres de los catálogos, los idiomas, los subtítulos y la apariencia. Las claves y los complementos omitidos en origen no pueden recuperarse del archivo.
4. **Recupera las colecciones.** En gestión de colecciones, exporta el JSON independiente desde Enhanced y pégalo en la opción de importación de Sakura. Revisa las portadas y las carpetas.
5. **Autoriza AniList** y los demás servicios que requieran una sesión propia. Conserva Enhanced hasta comprobar que puedes reproducir y reanudar un episodio.

## Desarrollo y créditos

Para trabajar con Codex y Claude consulta [AGENTS.md](AGENTS.md), [CLAUDE.md](CLAUDE.md) y el [flujo de trabajo en paralelo](CONTRIBUTING.md). Los comandos de compilación y pruebas están en esa guía.

Sakura deriva de la rama [enhanced de luqmanfadlli](https://github.com/luqmanfadlli/NuvioMobile-Enhanced/tree/enhanced), basada en [Nuvio Mobile de NuvioMedia](https://github.com/NuvioMedia/NuvioMobile). Gracias a sus autores y colaboradores. Se conservan el historial y la [licencia GNU GPL v3](LICENSE).
