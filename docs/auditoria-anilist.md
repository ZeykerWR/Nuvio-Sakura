# AniList en Sakura · Auditoría técnica y primera integración

Revisión de la base de Sakura [8ab31fa](https://github.com/ZeykerWR/Nuvio-Sakura/commit/8ab31faa50274d14aa9194fa791eabbb93436a54) y primer cambio [4d4e7df](https://github.com/ZeykerWR/Nuvio-Sakura/commit/4d4e7df74f05ec238f8dcb1ceafed5b6426359f0). Alcance de [A1, A2, A3, F1 y F2](../ROADMAP.md).

**Decisión** — Usar la API pública de AniList para presentar los catálogos y las fichas. Dejar el acceso a la cuenta para seguimiento, sincronización y personalización. Mantener AIOmetadata como complemento opcional. El primer cambio implementa la consulta de temporadas y año. Sigue pendiente conectar la pantalla y comprobar el servicio en un dispositivo.

## Qué puede obtener un perfil nuevo

| Necesidad | Origen | Qué falta |
| --- | --- | --- |
| Temporadas, películas, OVAs, ONAs y especiales | AniList, consultas públicas por páginas | Conectar el selector, gestionar estados de carga y comprobar el resultado real |
| Fecha, formato, portadas, banner, títulos, géneros, puntuación, próximo episodio | Campos de AniListMedia ya usados por Enhanced | Proyectar como tarjeta y aplicar preferencia de título |
| Sinopsis, personajes, equipo, estudios, relaciones y tráiler | Consulta pública de detalle solo al abrir la ficha | Crear modelo de detalle y adaptar la pantalla. Tratar textos como contenido externo |
| Calendario | AiringSchedule y nextAiringEpisode | Consultar un intervalo convertido a UTC y presentar en hora local. Una emisión no confirma la disponibilidad del vídeo |
| Descripción en español, logo e imágenes de episodios | Proveedores configurados, con correspondencia verificada | No se garantiza traducción. Ofrecer el original y estudiar traducción local opcional |
| Progreso y biblioteca | Datos locales y sincronización opcional de AniList | Probar perfiles sin sesión y OAuth junto a Enhanced. Conservar el proveedor elegido al importar |
| Reproducción | Fuentes autorizadas del usuario | Resolver los IDs y episodios que entiende cada complemento. Una ficha sin fuentes debe poder abrirse |

## Código reutilizable y límites

Las rutas siguientes parten de [features](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/).

- **AniList.** [AniListApiClient](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/anilist/AniListApiClient.kt) ya consulta obras por ID, MAL, texto y lotes. La búsqueda por texto devuelve hasta diez candidatos y está orientada a resolución. El cliente comparte conexión, control de tamaño de respuesta y reintentos. Un ámbito de autenticación nulo podía usar el token activo. La ruta nueva pide anonimato explícito incluso al tener una sesión. Las consultas de seguimiento conservan su comportamiento.
- **Seguimiento.** AniListTracker reúne cliente, autenticación, proyecciones y sincronización por perfil. AniListProjection transforma entradas en biblioteca y progreso. No usar la colección personal como fuente de descubrimiento. Revisar el retorno OAuth de esquema compartido con Enhanced antes de publicar y verificar que el registro de aplicación corresponda a Sakura.
- **Inicio y Explorar.** HomeRepository y SearchRepository parten de complementos y servidores. Incorporar las filas nativas antes de las comprobaciones de ausencia de complementos, con estado de carga independiente. Evitar simular un complemento instalado o modificar los catálogos restaurados.
- **Ficha.** [MetaDetailsRepository](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/details/MetaDetailsRepository.kt) puede terminar en un error de metadatos cuando no encuentra complemento, TMDB ni ficha local. F1 debe abrir una obra identificada por AniList aunque falle cualquier enriquecimiento. Pedir el reparto y las relaciones al entrar, no para cada tarjeta.
- **AIOmetadata y TMDB.** El sistema de complementos consulta manifiestos y recursos. No existe una dependencia obligatoria de AIOmetadata para el nuevo cliente. TmdbSettingsRepository resuelve una clave efectiva y TmdbMetadataService requiere una clave para sus peticiones. El idioma es configurable. Sin credenciales disponibles debe mantenerse el flujo de AniList. No distribuir propiedades personales ni configurar un servidor compartido por defecto.
- **Clasificación.** SakuraCatalog ya proyecta filas de presentación. Un título de fila que contenga «anime» puede incluir falsos positivos. Una ficha con ID de IMDb, tipo movie y géneros incompletos puede quedar fuera. A3 debe combinar equivalencias verificadas y reglas reversibles por catálogo. Si el primer lote no aporta resultados visibles, se debe conservar la paginación del origen.

## Contrato de temporadas para T1

[Implementación](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/anilist/AniListSeasons.kt) · [Pruebas](../composeApp/src/commonTest/kotlin/com/nuvio/app/features/anilist/SakuraSeasonsTest.kt) · [Guía visual](tarjetas.md#temporadas)

Ejemplo de uso desde una corrutina del repositorio de pantalla. El componente visual debe recibir datos y eventos para poder probarse sin red.

```kotlin
val catalog = AniListTracker.api.seasons
val spring = catalog.load(SeasonQuery(2024, AnimeSeason.SPRING))
val year = catalog.load(SeasonQuery(2024))
```

- El primer mes del año pertenece a WINTER. Abril, julio y octubre inician los otros trimestres. Usar la fecha del dispositivo solo para la selección inicial y la marca «Actual».
- Para una estación usar `seasonYear` y `season`. La referencia de AniList indica que el primero requiere el segundo. La estación editorial puede incluir estrenos de diciembre del año anterior.
- Para «Todo el año» usar `startDate_like` con un prefijo como `2024%`. Es un año natural, por lo que puede diferir de unir las cuatro estaciones. Comprobar la semántica del comodín y de fechas parciales en vivo. Un anuncio sin fecha de inicio puede faltar y debe contemplarse en T2.
- Cada página pide 24 obras de tipo ANIME, excluye contenido adulto y ordena por popularidad e ID. El número de página empieza en 1. Conservar `hasNextPage` aunque el filtrado local deje la página vacía. La deduplicación dentro de una página ya está hecha. Al combinar páginas aplicar también el ID estable.
- La caché guarda hasta doce páginas públicas en memoria durante quince minutos. Sirve para volver a la lista y compartir consultas simultáneas. `refresh = true` solicita datos nuevos. No hay descarga de temporadas completas, persistencia en disco ni sincronización de esta caché con la cuenta.
- Cancelar la carga anterior al cambiar de año o estación. Aplicar solo el resultado de la selección activa. Conservar los datos ya visibles al refrescar. Una respuesta mal formada debe ofrecer reintento. Los plazos de caché de otras vistas siguen siendo hipótesis.

## Correspondencia con complementos

[AniListIdResolver](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/anilist/AniListIdResolver.kt) conoce AniList, MAL, Kitsu, AniDB e IMDb. Usa ARM y puede consultar Simkl si está configurado. También contiene aproximaciones por título, año, posición de temporada y desplazamiento de episodio. La selección del primer candidato no demuestra que la equivalencia sea correcta.

| Caso de A2 | Decisión antes de reproducir o sincronizar |
| --- | --- |
| El complemento declara un ID compatible con la obra | Conservar el prefijo y consultar el recurso compatible. Verificar también el número de episodio |
| Una secuela empieza en episodio 1 y el proveedor agrupa temporadas | Exigir la correspondencia explícita de entrega y episodio. Probar también numeración continua |
| Varias obras comparten IMDb o el título coincide parcialmente | Mostrar alternativas o dejar la relación pendiente. Evitar escribir progreso o iniciar reproducción por aproximación |
| Una película aparece como movie o una OVA como series | Mantener el tipo y el ID del proveedor junto al formato de AniList. No asumir que todas las OVAs son S00 |
| Solo hay un ID de TMDB | Verificar el enlace al proveedor por separado. El resolutor examinado no establece una ruta universal directa TMDB → AniList |

Revisar el alcance de cada correspondencia antes de pasar a StreamSourceLoader.resolveTargets. Separar el dato de procedencia, la coincidencia verificada y una sugerencia. F1 puede avanzar de forma independiente de A2 mientras la ficha no convierta sugerencias en acciones de reproducción.

## Referencia funcional de CodeineXO

Revisión del [árbol 1b52fe7](https://github.com/codeineXO/NuvioCodeineXO/tree/1b52fe77c22e8df41f0de7f8ebad2748f4671ef1). Se mantiene Enhanced como base.

- [MetadataProvenance](https://github.com/codeineXO/NuvioCodeineXO/blob/1b52fe77c22e8df41f0de7f8ebad2748f4671ef1/composeApp/src/commonMain/kotlin/com/nuvio/app/features/details/MetadataProvenance.kt) distingue el identificador solicitado del consultado y registra las fuentes de enriquecimiento. Conviene conservar esa distinción en A2 sin exponer direcciones de manifiestos.
- [AnimeFillerRepository](https://github.com/codeineXO/NuvioCodeineXO/blob/1b52fe77c22e8df41f0de7f8ebad2748f4671ef1/composeApp/src/commonMain/kotlin/com/nuvio/app/features/anime/AnimeFillerRepository.kt) distingue entre episodio mixto y relleno, y depende de la numeración. Evaluar ese patrón en R3 tras resolver A2. No se ha incorporado código de este fork.

## Condiciones y verificación

- [Condiciones de AniList](https://anilist.gitbook.io/anilist-apiv2-docs/docs/guide/terms-of-use). Evitar recopilación masiva y uso como almacén de copias. Antes de distribuir, revisar el alcance de seguimiento, los servicios competidores no complementarios y las condiciones comerciales. Si el uso requiere autorización, obtenerla antes de publicarlo.
- [Límites](https://anilist.gitbook.io/anilist-apiv2-docs/docs/guide/rate-limiting). La guía advierte de un límite temporal de 30 solicitudes por minuto frente a 90 nominales. Las consultas públicas de temporadas esperan al menos 2,1 segundos entre inicios. El cliente comparte reintentos y espera ante 429. Esta separación no garantiza el presupuesto total si se intercala sincronización autenticada. Medir las cabeceras reales y ajustar la cuota compartida.
- [Referencia de Page](https://github.com/AniList/ApiV2-GraphQL-Docs/blob/9054fce63f901c0aa2747454a51497ab74244e6e/docs/reference/object/page.md). Se contrastaron argumentos, campos y enumeraciones con la documentación. El entorno de trabajo recibió HTTP 403 de Cloudflare en una consulta pública mínima. No se ha confirmado una respuesta real.
- Seis pruebas JVM aisladas con Ktor MockEngine y datos inventados cubren trimestres, año, formatos, fechas parciales, campos desconocidos, exclusión de adultos, paginación, caché, fallo y reintento, HTTP 429 y ausencia de autorización con sesión activa. En el ensayo aislado se sustituyó la creación del cliente de plataforma y se omitieron las dependencias de persistencia y progreso ajenas al caso. La [CI de Android](https://github.com/ZeykerWR/Nuvio-Sakura/actions/runs/51849326561) compiló la aplicación y ejecutó las pruebas de host seleccionadas con el código del proyecto. No se ejecutó toda la batería de pruebas ni se instaló en un dispositivo.

**Siguiente comprobación en dispositivo** — En una instalación limpia, solicitar primavera de 2024 y el año 2024. Inspeccionar solo estado HTTP, cantidad de resultados y paginación. Confirmar que no se envía autorización, verificar la fecha de estreno de una muestra y repetir con la sesión iniciada. No registrar cuerpos, claves ni cabeceras sensibles.
