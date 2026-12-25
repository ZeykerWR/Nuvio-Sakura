# Nuvio Sakura · Hoja de ruta

**Objetivo** — Abrir Sakura en Android, descubrir anime y organizar una biblioteca sin configurar complementos, introducir claves ni crear una cuenta. Para reproducir se necesita una fuente compatible y autorizada. Quien venga de Enhanced debe poder conservar su configuración.

**Primera entrega visible** — Desde una instalación limpia, entrar en Explorar → Temporadas, elegir primavera de 2024, abrir una película y volver a la misma posición. Cambiar a «Lo que queda de año» y consultar estrenos futuros. Todo el recorrido debe funcionar sin AIOmetadata ni sesión de AniList.

[Auditoría de AniList](docs/auditoria-anilist.md) · [Guía visual de tarjetas](docs/tarjetas.md) · [Especificación de descubrimiento](docs/descubrimiento.md) · [Prueba de migración](docs/migracion.md) · [Anime4K](docs/anime4k.md) · [Trabajo en paralelo](CONTRIBUTING.md)

## Estado y reparto

| Línea | Responsable | Siguiente entrega |
| --- | --- | --- |
| M1–M3 · Migración y estabilidad | Codex | CI recuperada. Verificar la restauración real y la privacidad |
| A1–A3 · Datos de anime | Codex | Consultas públicas, identificadores y correspondencia con complementos |
| R1 · Anime4K | Claude | Revisar su rama, probar los motores y documentar compatibilidad |
| T1–T2 · Temporadas y estrenos | Propuesta para Claude después de R1 | Prototipo con datos ficticios sobre el contrato de A1. Codex integra la navegación y los datos reales |
| Otras tareas | Por asignar | Elegir un identificador y declarar alcance en una [ficha de trabajo](https://github.com/ZeykerWR/Nuvio-Sakura/issues/new?template=task.yml) o PR |

Las letras identifican tareas. Una casilla marcada indica que existe evidencia en la rama de integración. Una rama de trabajo o una propuesta de diseño no bastan para cerrarla.

### Punto de partida en main

- [x] Importar [Enhanced 54630d1](https://github.com/luqmanfadlli/NuvioMobile-Enhanced/commit/54630d1a7547a8654fa128508fbc53d74c1a5c6c) con historial y GPL-3.0. Separar nombre e identificador Android.
- [x] Generar y subir la [primera APK fullDebug de 8e0499dca](https://github.com/ZeykerWR/Nuvio-Sakura/actions/runs/51845146762). Firma e identificador comprobados. El fallo inicial al compilar pruebas heredadas se resolvió en M1.
- [x] Exponer la importación desde Ajustes, ampliar el lector v1 y añadir pruebas con datos ficticios. Nueve pruebas aisladas superadas. Falta validar el recorrido en dispositivo.
- [x] Aplicar un primer filtro visual de anime, ocultar los accesos principales a IPTV y preferir AniList en perfiles nuevos. Falta validar catálogos mixtos y autenticación.

## 0 · Conservar el perfil de Enhanced

Esta línea tiene prioridad de publicación. Puede avanzar a la vez que el descubrimiento y Anime4K.

- [x] **M1 · CI.** [Ejecución correcta en 022c3f9](https://github.com/ZeykerWR/Nuvio-Sakura/actions/runs/51849326561). APK fullDebug generada y pruebas seleccionadas de migración, colecciones, seguimiento y temporadas superadas. Se corrigieron las incompatibilidades heredadas sin desactivar pruebas. La limpieza posterior avisa de que falta la URL de libass-android en .gitmodules. Revisar la referencia de upstream antes de inicializar submódulos.
- [ ] **M2 · Restauración.** Ejecutar la [matriz de migración](docs/migracion.md) en Android con ambas apps instaladas. Usar una exportación ficticia de Enhanced 1.1.0, formato `nuvio_settings_config` v1. Comparar tras reiniciar complementos, activación, orden, nombres AIOmetadata, idiomas, apariencia, reproductor e integraciones. Probar datos tipados, anidados, desconocidos, red caída e importación repetida. Una copia incompatible debe dejar intacto el perfil.
- [ ] **M3 · Colecciones y privacidad.** Importar, exportar y volver a importar colecciones independientes con portadas, carpetas, orígenes y extensiones. Auditar logs, APK, artefactos, actualizador y propiedades de compilación. Verificar que se avisa de datos sensibles y fallos parciales. Mantener las cuentas OAuth separadas.

## 1 · Descubrimiento sin configuración

- [ ] **A1 · Cliente público AniList.** Consultas de estación y año, caché limitada y pruebas con datos ficticios implementadas. [Contrato para T1 y riesgos](docs/auditoria-anilist.md). Pendiente validar en vivo la consulta anual, fechas parciales, paginación y límites compartidos con seguimiento. Revisar condiciones de uso antes de distribuir.
- [ ] **A2 · Identidad y episodios.** Auditar AniListIdResolver y ARM. Evaluar MAL, Kitsu, IMDb, TMDB y fuentes de correspondencias adicionales según cobertura y licencia. Conservar IDs originales y distinguir obra, entrega y episodio. Probar una segunda temporada que empieza en el episodio 1, numeración continua, OVA, especial y película. Una coincidencia dudosa no debe iniciar otro episodio ni marcarlo como visto.
- [ ] **A3 · Solo anime.** Con A2, completar el filtro en Inicio, Explorar, Biblioteca, Búsqueda, progreso, servidores y recomendaciones. Revisar rutas residuales de IPTV. Admitir catálogos marcados manualmente como anime y paginar los mixtos sin perder títulos. Comprobar que los filtros no cambian los datos exportados.
- [ ] **F1 · Ficha básica y títulos.** Con A1, mostrar portada, banner, sinopsis, formatos, fechas, episodios conocidos, estudios, géneros, etiquetas, personajes, reparto, equipo, tráiler y puntuación cuando existan. Selector global inglés, romaji o japonés con alternativas. Buscar por alias y mantener el mismo título en todas las pantallas.
- [ ] **F2 · Enriquecimiento opcional.** Con A2 y F1, estudiar sinopsis localizadas, miniaturas, nombres de episodios y logos. Si faltan, conservar la ficha utilizable. Evaluar TMDB, traducción local y proveedores avanzados sin exigir claves al usuario para explorar.

## 2 · Temporadas y estrenos

El primer recorrido combina A1, F1, T1 y T2. Se puede prototipar la interfaz antes de disponer de red. Los detalles de filtros, fechas y casos de prueba están en [Descubrimiento](docs/descubrimiento.md).

- [ ] **T1 · Temporadas.** Prototipar la [fila ilustrada compartida](docs/tarjetas.md#temporadas) en móvil y tableta. Selector en cabecera por década y año, invierno, primavera, verano, otoño y todo el año. Incluir histórico y años futuros anunciados. Volver de una ficha debe conservar filtros, año y desplazamiento.
- [ ] **T2 · Próximos estrenos.** Próximos 7 y 30 días, resto de año, siguiente año, películas, secuelas, obras nuevas, más esperados y sin fecha. Separar fechas incompletas y evitar duplicados al cambiar de año.
- [ ] **T3 · Exploración avanzada.** Implementar las [filas de categorías](docs/tarjetas.md) con temáticas, demografía, décadas y fichas de estudios. Verificar la cobertura de cada filtro. Con T1 y T2, compartir filtros, orden, rankings, estudios, géneros, etiquetas y selección aleatoria. Añadir filtros personales cuando exista biblioteca. Comprobar varias páginas, resultados vacíos y limpieza de filtros.
- [ ] **T4 · Calendario.** Con A1, emisiones diarias y semanales de episodios, zona horaria del dispositivo, cuenta atrás y estados emitido o pendiente. Con B1, filtrar por seguimiento y progreso. No prometer disponibilidad en una fuente por la hora de emisión.

## 3 · Inicio, biblioteca y primera apertura

- [ ] **B1 · Biblioteca y seguimiento.** Con A2, probar OAuth de AniList junto a Enhanced, biblioteca local sin cuenta, estados, puntuaciones, progreso, reanudación, desconexión y reconciliación sin duplicados. Respetar proveedores elegidos. Activar «Tus próximos estrenos» y «Solo los que sigo».
- [ ] **H1 · Inicio nativo.** Seguir el [orden de filas y las proporciones](docs/tarjetas.md#formatos), con ilustraciones WebP originales y texto localizable. Con T1, T2 y F1, poblar Inicio sin complementos. Añadir filas de emisiones y progreso al integrar T4 y B1. Reutilizar el banner y la personalización de Enhanced. Ocultar filas vacías y evitar spoilers.
- [ ] **H2 · Añadir a Inicio.** Permitir añadir filas completas de Explorar, personalizar ilustraciones por perfil y restaurarlas. Con T3 y H1, guardar una consulta dinámica, renombrarla, moverla, ocultarla, usarla como banner y eliminarla. Con M2, probar persistencia por perfil y exportación sin romper v1 ni confundirla con colecciones.
- [ ] **H3 · Bienvenida.** Con M2 y H1, permitir empezar, importar Enhanced o restaurar Sakura. Preferencias y conexión a AniList omitibles. Explicar cómo añadir fuentes solo al intentar reproducir sin ninguna. Probar el recorrido básico sin cuenta y el avanzado con AIOmetadata.

## 4 · Experiencia de anime y reproducción

- [ ] **R1 · Anime4K en paralelo.** Claude tiene [cambios en su rama](https://github.com/ZeykerWR/Nuvio-Sakura/commit/faeeb17a8e22df5d9b26e9a54cac6e4618ccf756). Revisar preajustes, elección de motor, HDR, dispositivos compatibles y preferencias locales frente a copias v1. Aplicar la [guía de pruebas](docs/anime4k.md). Pendiente de integración y mediciones.
- [ ] **R2 · Franquicias.** Con A2 y F1, navegar precuelas, secuelas, películas y especiales. Distinguir orden de estreno y orden recomendado documentado. Señalar relaciones inciertas y evitar bucles.
- [ ] **R3 · Relleno y saltos.** Con A2 y tras coordinar con R1, auditar AnimeSkip y evaluar AniSkip y datos de relleno. Permitir ocultar relleno y saltar aperturas o finales por separado. Sin equivalencia o tiempos fiables, reproducir normalmente. Probar subtítulos, reanudación y desactivación.
- [ ] **R4 · Personalización.** Con B1, recomendaciones de AniList e historial, estadísticas de tiempo, episodios, géneros y estudios. Verificar separación por perfil y evitar sumar dos veces el mismo registro sincronizado.

## Criterio de entrega

Para cada tarea, registrar en la PR el identificador, la revisión probada, las pruebas ejecutadas y lo pendiente. Confirmar con datos ficticios el resultado visible, el caso sin datos y el comportamiento sin red cuando proceda. Una versión distribuible requiere M1–M3, instalación y reproducción comprobadas, revisión de privacidad y compatibilidad con los servicios utilizados. Mantener separadas las pruebas de escritorio y la validación en Android.
