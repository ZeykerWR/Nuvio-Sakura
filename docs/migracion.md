# Prueba de aceptación de migración

Usa un perfil de prueba de Enhanced 1.1.0 y un perfil vacío de Sakura. Instala ambas apps en el mismo dispositivo. Anota versión de Android, modelo, SHA de Sakura y resultado de cada paso. No adjuntes los JSON a la incidencia.

| Paso | Acción | Resultado esperado |
| --- | --- | --- |
| 1 | Configura dos complementos de prueba, desactiva uno y cambia su orden. En un catálogo de prueba incluye una película de anime como `movie`, una OVA como `series` y un título ajeno al anime. | Se pueden comparar el orden, la activación y los identificadores antes y después. |
| 2 | Personaliza los nombres de los catálogos, el tema, la velocidad, el audio japonés y subtítulos en español. Exporta con los complementos incluidos. | El archivo indica `nuvio_settings_config` y versión 1. Se mantiene en el dispositivo. |
| 3 | Abre la importación de Ajustes, cancela y después confirma en un segundo intento. Reinicia Sakura. | Cancelar conserva el perfil. Tras confirmar persisten las opciones incluidas, el orden y los nombres. Las sesiones que requieren OAuth se autorizan aparte. |
| 4 | Compara Inicio, Explorar, Búsqueda y Biblioteca con el catálogo original. | Se ven la película y la OVA. El título ajeno queda oculto. Los datos del catálogo se conservan. |
| 5 | Importa una colección independiente con dos carpetas y portadas ficticias. Expórtala y vuelve a importarla. | Se conservan el orden, las portadas, los orígenes y los campos de extensión. |
| 6 | Inicia un episodio de prueba, cambia subtítulos y reanuda. | El reproductor respeta idiomas y posición. La integración de seguimiento elegida sigue disponible. |
| 7 | Repite la importación sin conexión y con un complemento inaccesible. Prueba también JSON truncado y una versión futura. | Se informa de fallos parciales. Los documentos incompatibles no alteran el perfil. Los registros no incluyen claves ni URL privadas. |

En la PR distingue los resultados reales de los pasos sin ejecutar. Si falla una comprobación, describe el síntoma y la estructura mínima ficticia para reproducirlo.
