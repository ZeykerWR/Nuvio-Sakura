# Inicio y Explorar · Guía de tarjetas de Sakura

**Dirección de diseño acordada. Pendiente de implementación.** Aplica a T1, T2, T3, H1 y H2 de la [hoja de ruta](../ROADMAP.md). La [especificación de descubrimiento](descubrimiento.md) define los datos, los filtros y las fechas. Esta guía define su presentación.

Sakura debe abrirse con categorías ilustradas y listas para usar. Una persona recién llegada puede tocar una estación, un género o un estudio y descubrir obras sin instalar AIOmetadata, iniciar sesión ni importar colecciones. Las capturas aportadas inspiran la composición y el ritmo de las filas. Crear ilustraciones propias y conservar el lenguaje visual de Enhanced. Las capturas y sus imágenes personales quedan fuera del repositorio.

## Qué aparece en cada pantalla

Orden inicial para un perfil nuevo. Cada columna se recorre de arriba abajo. Respetar el orden de los perfiles importados.

| Posición | Inicio | Explorar |
| --- | --- | --- |
| 1 | Banner cinematográfico destacado | Buscador |
| 2 | Continuar viendo | Temporadas con selector de año |
| 3 | Emisiones de hoy | Descubrir |
| 4 | Temporadas con selector de año | Géneros |
| 5 | Tendencias | Temáticas y etiquetas |
| 6 | Próximos estrenos | Demografía |
| 7 | Recomendaciones personales | Estudios |
| 8 | Catálogos personalizados | Décadas |
| 9 | Colecciones | Exploración avanzada |

Omitir filas vacías, incluidas las de progreso y recomendaciones sin historial. Mantener disponibles las filas de temporada actual, películas, mejor valorados y clásicos para añadirlas a Inicio. El buscador, el banner y los controles de navegación son elementos de pantalla. Las filas de categorías de Explorar se pueden añadir, reordenar y ocultar en Inicio.

Una tarjeta de categoría abre resultados ya filtrados. Una portada abre la ficha de una obra. Una miniatura de «Continuar viendo» permite reanudarla. Distinguir esas acciones por forma y texto, también en el lector de pantalla.

## Formatos

Las proporciones indican ancho dividido por alto. Cada fila conserva su proporción incluso durante la carga.

| Uso | Formato | Composición |
| --- | --- | --- |
| Temporadas | 16:9 | Escena panorámica, nombre local y kanji secundario |
| Descubrir | 16:9 | Foco visual a la derecha y degradado oscuro lateral para el título |
| Géneros y etiquetas | 4:3 | Escena compacta, título sobre degradado inferior |
| Demografía | 2:3 | Retrato ilustrado con espacio para el título al pie |
| Estudios | 1:1 | Fondo de identidad visual y logotipo centrado o nombre legible |
| Décadas | 16:9 | Escena que evoque la época y rótulo de la década |
| Obras individuales | 2:3 | Portada de AniList, título según la preferencia del perfil |
| Continuar viendo | 16:9 | Miniatura sin spoilers, episodio y barra de progreso |

### Temporadas

El año se cambia en la cabecera de la propia fila, tanto en Inicio como en Explorar. Las flechas avanzan o retroceden un año. Al pulsar el año se abre el selector por décadas. Ofrecer «Todo el año» como acción de cabecera para conservar las cuatro estaciones como conjunto.

```text
Temporadas de anime           ‹  2024  ›     Todo el año
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Invierno  冬 │ │ Primavera 春 │ │ Verano    夏 │ │ Otoño     秋 │
└──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘
```

| Tarjeta | Dirección artística | Destino |
| --- | --- | --- |
| Invierno · 冬 | Nieve, luz azul nocturna y una linterna cálida | Enero–marzo del año elegido |
| Primavera · 春 | Cerezos en flor, pétalos a contraluz y tonos rosados | Abril–junio |
| Verano · 夏 | Cielo azul, costa, festival o fuegos artificiales | Julio–septiembre |
| Otoño · 秋 | Arces rojizos, templo y atardecer dorado | Octubre–diciembre |

El indicador «Actual» solo aparece cuando estación y año coinciden con la fecha local. Distinguirlo del foco o la selección. Los años históricos y futuros anunciados deben ser accesibles. Al volver de una ficha, recuperar el año, los filtros y el desplazamiento. Si no hay anuncios todavía, mostrar ese estado sin sustituir el año elegido por el actual.

### Descubrir

- **En emisión** lleva a series activas. **Esta temporada** abre la estación del día de hoy aunque la fila histórica esté mostrando otro año.
- **Próximos estrenos** ofrece 7 días, 30 días, lo que queda de año, próximo año y anuncios sin fecha. Mantener separado el calendario de episodios.
- **Más populares** ordena por popularidad y **Mejor valorados** por puntuación. **Películas** y **Anime finalizado** aplican filtros de formato y estado respectivamente.
- **Nuevas secuelas** usa relaciones confirmadas. **Anime aleatorio** abre una ficha elegible respetando los filtros del perfil y permite volver a elegir.

### Géneros, temáticas y demografía

Incluir accesos directos y «Ver todo» para ampliar el conjunto sin alargar indefinidamente una fila. Resolver los nombres traducidos a identificadores de origen. El texto visible puede cambiar de idioma sin romper una consulta guardada.

| Fila | Selección inicial |
| --- | --- |
| Géneros | Acción, aventura, comedia, romance, fantasía, drama, terror, ciencia ficción, misterio, deportes, psicológico, slice of life, sobrenatural, mecha y música |
| Temáticas y etiquetas | Isekai, reencarnación, protagonista poderoso, viajes en el tiempo, magia, vampiros, samuráis, superpoderes, artes marciales, vida escolar, supervivencia, mitología, mundos virtuales, apocalipsis y mazmorras |
| Demografía | Shōnen (少年), Seinen (青年), Shōjo (少女), Josei (女性) y Kodomo (子供) |

Validar los equivalentes disponibles en AniList. Algunos conceptos de la fila de géneros pueden corresponder a etiquetas. Documentar la equivalencia y su cobertura. Si falta una clasificación fiable, omitir el acceso afectado hasta resolverla. Evitar inferir la demografía por la apariencia de los personajes o usarla como clasificación de edad.

### Estudios y décadas

**Estudios.** Empezar con MAPPA, Ufotable, Madhouse, Kyoto Animation, Bones, WIT Studio, A-1 Pictures, CloverWorks, Studio Ghibli, Trigger, Production I.G, Toei Animation, Pierrot y Shaft. Resolver cada estudio por ID. Al pulsar, abrir una página con información disponible, producciones, próximos estrenos y obras mejor valoradas. Identificar cuándo figura como estudio principal. Usar logotipos autorizados y ofrecer el nombre sobre un fondo propio como alternativa.

**Décadas.** Años 80, 90, 2000, 2010 y 2020. Evocar cada época mediante paleta, textura y composición originales. «Años 90» abarca 1990–1999. El selector histórico de Temporadas permite acceder a años anteriores. Al abrir una década se pueden añadir filtros y guardar la consulta.

## Personalización y recursos

- Ofrecer dos acciones distintas. «Añadir fila a Inicio» replica una fila de accesos como Estudios. «Añadir a Inicio» desde los resultados guarda la consulta dinámica, por ejemplo «Películas de los años 90». Reutilizar la personalización de Enhanced para nombre, posición, visibilidad y banner cuando haya obras elegibles.
- Permitir cambiar la ilustración por perfil en ajustes avanzados y recuperar el diseño original. Si Android pierde el permiso de lectura, volver al recurso integrado. Conservar portadas, carpetas y preferencias importadas. Evitar exportar rutas privadas.
- Preparar ilustraciones originales en WebP, sin títulos incrustados. Registrar procedencia y licencia. Dibujar los rótulos traducibles en Compose. Los kanji decorativos no deben duplicar el anuncio del lector de pantalla.
- Reutilizar tipografía, fondo oscuro, márgenes y esquinas redondeadas de Enhanced. Reservar el rosa sakura para detalles como el foco o el indicador de temporada. Mantener animaciones breves de pulsación y respetar la reducción de movimiento.
- Diseñar primero para móvil. Dejar asomar parte de la siguiente tarjeta al deslizar. En tableta o apaisado mostrar más tarjetas y, si caben, las cuatro estaciones completas. Con fuentes grandes, permitir dos líneas o desplazar las acciones de cabecera a una segunda línea.
- Usar listas con carga diferida, claves estables y decodificación al tamaño visible. Evitar solicitudes por tarjeta de categoría. El arte integrado y los rótulos deben seguir visibles sin red. Sin resultados guardados, ofrecer reintento al abrir la categoría.

## Primer prototipo y aceptación

1. **T1** — Construir una fila reutilizable con cuatro escenas provisionales propias, selector y acción anual. Probar en móvil y tableta con datos ficticios. Validar encuadre, texto, contraste, foco, TalkBack y rotación antes de encargar el resto de ilustraciones.
2. **A1, F1 y T1** — Recorrer Explorar → Primavera de 2024 → Películas → Ficha → Atrás. Verificar que se conserva la posición y que funciona sin cuenta ni AIOmetadata. Cambiar a un año futuro y probar anuncios sin día confirmado.
3. **T2 y T3** — Probar una tarjeta de cada formato. Verificar su destino y que una traducción larga, una imagen ausente o una clasificación incompleta no dejan accesos rotos.
4. **H1 y H2** — Reutilizar Temporadas en Inicio. Añadir la fila Estudios y una consulta dinámica, reordenarlas y reiniciar. Comprobar perfiles separados, restauración de imágenes, ausencia de duplicados y conservación de las colecciones originales.
5. Comparar fluidez de desplazamiento, memoria y tiempo de apertura con Enhanced en el mismo dispositivo. Documentar en la PR medidas, capturas ficticias y pruebas pendientes.
