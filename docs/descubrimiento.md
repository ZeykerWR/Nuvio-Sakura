# Descubrimiento de anime en Sakura

Especificación de producto para [A1–H3](../ROADMAP.md). Describe el resultado previsto. Los nombres de campos internos y la distribución de pestañas se decidirán al revisar el código de Enhanced.

La [guía de tarjetas](tarjetas.md) especifica las filas de Inicio y Explorar, las ilustraciones y la interacción en móvil y tableta.

## Contrato de consulta

La [auditoría de AniList](auditoria-anilist.md) recoge los puntos de integración existentes y la primera implementación para T1.

Codex y Claude deben acordar este intercambio antes de modificar modelos compartidos. Reutilizar los modelos existentes donde sea posible. La interfaz debe poder trabajar con un proveedor ficticio que devuelva las mismas páginas y estados que el real.

| Elemento | Información mínima | Regla |
| --- | --- | --- |
| Consulta | Vista, año, estación opcional, intervalo de fechas, filtros, orden y página | «Todo el año» omite la estación. Cambiar filtros reinicia la página |
| Tarjeta | ID AniList, títulos disponibles, formato, estado, imagen opcional, fecha parcial, temporada, puntuación y episodios conocidos | Usar ID estable. Ausencia de dato y valor cero son distintos |
| Página | Resultados, indicación de más páginas y procedencia de caché | Deduplicar por obra sin perder entregas distintas ni alterar los offsets del proveedor |
| Emisión | ID de obra, número de episodio e instante UTC | Convertir a hora local al presentar. No inventar una hora para una fecha parcial |
| Estado | Carga inicial, datos, actualización, vacío, sin red, error o límite temporal | Conservar resultados previos al actualizar y ofrecer reintento. Ignorar respuestas de consultas descartadas |
| Fuente | Identificadores originales del complemento, referencia externa y correspondencia de episodio cuando esté verificada | Consultar las fuentes al reproducir. Una ficha pública es útil aunque no haya enlaces disponibles |

**Propuesta en código** — El contrato está en [DiscoveryModels.kt](../composeApp/src/commonMain/kotlin/com/nuvio/app/features/discovery/DiscoveryModels.kt). `AniListSeasonProvider` conecta la pantalla con `SeasonCatalog`. Falta un proveedor para las consultas de próximos estrenos. Un proveedor implementa `DiscoveryProvider.page(query, page)` y devuelve las páginas tal como llegan. `DiscoveryPager` elimina duplicados, aplica los filtros que falten, descarta respuestas antiguas y conserva resultados y desplazamiento por consulta. `SeasonBrowser` y `UpcomingBrowser` deben vivir más que la pantalla para recuperar la posición al volver de una ficha.

**Primera tarea de interfaz para Claude tras R1** — Preparar T1 con un proveedor ficticio y pruebas del selector. Limitar los cambios a los componentes de Temporadas y sus pruebas. Codex integra el acceso desde Explorar, la navegación y el proveedor real. Coordinar traducciones y firmas de componentes en la PR. No duplicar el cliente GraphQL ni acoplar la pantalla a una cuenta.

## Temporadas

Desde Explorar y un acceso directo en Inicio, abrir por defecto la temporada actual. Flechas para el año anterior y siguiente. Al tocar el año, ofrecer una cuadrícula agrupada por décadas con acceso a años históricos y futuros con anuncios. No limitar el histórico a una década inicial arbitraria.

| Estación | Meses de inicio | Valor de AniList |
| --- | --- | --- |
| Invierno | Enero a marzo | WINTER |
| Primavera | Abril a junio | SPRING |
| Verano | Julio a septiembre | SUMMER |
| Otoño | Octubre a diciembre | FALL |

- Consultar `Page.media` para anime con `seasonYear` y `season` juntos. Para el año natural usar `startDate_like` y verificar la cobertura en el servicio. Respetar la estación asignada por el proveedor. En «Todo el año» incluir obras con año conocido y estación pendiente, sin duplicarlas. Comprobar la cobertura real de fechas parciales antes de elegir la consulta.
- Separar «Comienzan esta temporada» y «Continúan en emisión». La segunda fila exige una emisión o intervalo confirmado. Evitar clasificar una obra antigua como estreno por seguir emitiéndose.
- Mantener la estética de tarjetas de Enhanced. Mostrar formato, puntuación y episodios conocidos. Usar alternativas accesibles al color para la estación seleccionada. Probar móvil, tableta y rotación.

## Próximos estrenos · T2

Esta vista agrupa el inicio de una obra o entrega. El calendario agrupa episodios. La misma obra puede aparecer en ambos por motivos distintos.

| Vista | Criterio |
| --- | --- |
| 7 días y 30 días | Desde hoy inclusive hasta el inicio del día local 7 o 30, exclusivo. Excluir obras ya estrenadas. Permitir cruzar diciembre |
| Lo que queda de año | Desde hoy hasta el 1 de enero siguiente, exclusivo. Incluir anuncios del año sin día confirmado en un bloque separado |
| Próximo año | Obras anunciadas para el siguiente año natural, agrupadas por temporada si se conoce |
| Secuelas y nuevas obras | Identificar secuelas por relaciones verificadas. Si falta información, indicar «Sin precuela conocida» |
| Películas y más esperados | Filtrar por formato o clasificar los anuncios por popularidad. Identificar qué medida se usa |
| Sin fecha confirmada | Separar año conocido, estación conocida y anuncios sin año. No asignar una fecha artificial |
| Tus próximos estrenos | Tras B1, cruzar anuncios con la biblioteca y relaciones de las obras seguidas. No exigir cuenta para ver los demás bloques |

Usar la fecha de estreno, el estado y la precisión disponible. No asumir que `NOT_YET_RELEASED` garantiza fecha. Si se aplaza una obra, retirar la cuenta atrás hasta disponer de una emisión válida. Una fecha japonesa de cine no implica disponibilidad local.

## Exploración y catálogos dinámicos · T3 y H2

- **Filtrar** por formato (TV, TV corta, película, OVA, ONA y especial), estado, año, estación, género, etiqueta, estudio, origen de la adaptación, país, puntuación y número de episodios. Añadir vistos, pendientes, siguiendo y favoritos según el perfil.
- **Ordenar** por popularidad, puntuación, fecha, tendencia, favoritos o título. Indicar si el orden aplica solo a datos cargados. Evitar presentar una página parcial como ranking global.
- **Explorar** tendencias, rankings, películas, géneros, etiquetas, estudios, franquicias y anime aleatorio. Mantener el alcance de anime y las preferencias de contenido adulto en todas las rutas.
- **Guardar** mediante «Añadir a Inicio». Persistir por perfil los criterios, proveedor, versión de consulta, nombre, posición, visibilidad y uso en banner. Recalcular intervalos relativos al abrir. Una consulta fija conserva su año. Eliminar una fila deja intactos catálogo, colección y biblioteca.
- **Paginar** aplicando filtros remotos cuando existan. Para filtros locales, continuar con páginas posteriores dentro de un límite de peticiones y ofrecer «Cargar más» si quedan resultados posibles. Distinguir ausencia de coincidencias de fallo de red.

Ejemplos de aceptación para H2. «Primavera de 2024 mejor valorada» conserva 2024 al cambiar de año. «Películas que se estrenan este año» se actualiza en enero. «Isekai pendientes» cambia al actualizar el progreso. Las tres filas pueden convivir con una colección importada y un catálogo AIOmetadata.

## Calendario · T4

Consultar `Page.airingSchedules` para el intervalo local convertido a UTC. Al recibir resultados, incluir el comienzo del día y excluir el de mañana. Considerar cambios de hora y zona, días de 23 o 25 horas, paginación y aplazamientos. Usar `nextAiringEpisode` en la ficha cuando exista. Calcular las cuentas atrás localmente.

Mostrar día o semana, episodio y hora. Ofrecer «Todos», «Solo los que sigo», «Pendientes de ver» y «Ya emitidos». Diferenciar **programado**, **emitido** y **disponible en una fuente**. La última etiqueta requiere evidencia del complemento. No consultar todos los complementos por cada tarjeta.

## Ficha, idiomas y fuentes · A2, A3, F1 y F2

| Dato | Prioridad prevista | Si falta |
| --- | --- | --- |
| Identidad y relaciones | AniList, conservando MAL, Kitsu, IMDb, TMDB y referencias de complementos | Mostrar la ficha disponible. No deducir una equivalencia de episodio por título |
| Nombre | Preferencia global inglés, romaji o japonés | Primer título no vacío entre romaji, inglés, japonés y nombre de origen. Indexar alias sin duplicar la obra |
| Sinopsis | Texto localizado disponible y autorizado, después AniList | Ofrecer traducción local opcional y etiquetada. Mantener acceso al original |
| Portada, banner, personajes, equipo, estudios y tráiler | AniList | Aprovechar datos compatibles de una fuente configurada u omitir el bloque vacío |
| Episodios, imágenes, logos y nombres traducidos | Datos confirmados del proveedor o enriquecimiento opcional | Numeración conocida y título en texto. Evitar inventar episodios o mostrar spoilers |

Reutilizar AIOmetadata si el usuario ya lo configuró. El inicio limpio debe funcionar sin instalarlo ni compartir una instancia con credenciales personales. Evaluar condiciones, atribución, costes y privacidad antes de incorporar TMDB, un intermediario o modelos descargables de traducción. No se presupone que haga falta un servidor propio.

En catálogos mixtos, priorizar correspondencias de obra verificadas y etiquetas explícitas. El género «Animación» por sí solo resulta insuficiente. Conservar `series` y `movie` como tipos de transporte. Un marcado manual de catálogo debe poder revertirse. Mantener accesible la configuración original aunque las filas se oculten.

## Inicio y primera apertura · H1 y H3

Ofrecer empezar, importar Enhanced o recuperar una copia de Sakura. El usuario puede omitir preferencias y conexión con AniList. Valores iniciales propuestos para perfiles nuevos, sujetos a validación de usabilidad, son interfaz y sinopsis en idioma del sistema, títulos en romaji, audio japonés, subtítulos del sistema, protección de spoilers y contenido adulto oculto. Una importación válida tiene prioridad sobre esos valores.

Aplicar el [orden inicial editable de Inicio y Explorar](tarjetas.md). La fila de Temporadas permite cambiar el año desde Inicio. Mantener disponibles las filas adicionales de películas, mejor valorados y clásicos. Omitir filas que requieren historial cuando falte. Priorizar el próximo episodio y ocultar miniaturas o sinopsis reveladoras.

En Ajustes, separar preferencias cotidianas de opciones avanzadas de fuentes, proveedores, integraciones, red y reproducción. Mantener importar y exportar al alcance del perfil básico. El acceso a Calendario desde Explorar puede probarse antes de decidir una pestaña independiente.

## Rendimiento y pruebas

- Medir apertura en frío, vuelta desde ficha, desplazamiento y peticiones por pantalla frente a Enhanced en el mismo dispositivo. Cargar por páginas, agrupar peticiones y evitar una consulta por tarjeta.
- Si las condiciones de cada proveedor lo permiten, ensayar caché de emisiones de 30 minutos, tendencias de 3 horas, temporadas de 15 minutos en memoria y fichas de 7 días. Validar estos valores con mediciones. Separar datos privados por perfil e invalidarlos al cerrar sesión. Respetar límites, tiempos de reintento y cambios de programación.
- Probar con reloj y respuestas ficticias. Incluir cambio de año, medianoche local, horario de verano, estación desconocida, aplazamiento, duplicados, página inicial vacía tras filtrar, HTTP 429, falta de conexión y cambio rápido de pestaña.
- Verificar instalación limpia sin cuenta, perfil importado con AIOmetadata y perfil conectado a AniList. Los tres pueden navegar por temporadas. Solo el perfil con una fuente compatible puede comprobar la reproducción.
