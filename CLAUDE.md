# Nuvio Sakura para Claude Code

@AGENTS.md

Las reglas de producto, privacidad y verificación se mantienen en [AGENTS.md](AGENTS.md). Si tu cliente no expande la referencia anterior, abre ese archivo antes de editar.

Consulta [CONTRIBUTING.md](CONTRIBUTING.md) y [ROADMAP.md](ROADMAP.md). Trabaja en una rama `claude/<tarea>` con su propio directorio. Revisa el alcance activo de Codex antes de elegir archivos compartidos. Si ya estás en una rama de tarea asignada, consérvala.

## Coordinación con Codex

Consulta primero el reparto de [ROADMAP.md](ROADMAP.md) en la última revisión de main. Tu tarea asignada es [R1 · Anime4K](docs/anime4k.md). Conserva tu rama actual y revisa con Codex las preferencias del reproductor que afectan a las copias v1.

El arreglo de las pruebas heredadas está en [022c3f9](https://github.com/ZeykerWR/Nuvio-Sakura/commit/022c3f9f12f004b89f61a4039796395316131ccf). Actualiza tu rama con main antes de repetir la CI y ejecuta también las pruebas específicas de Anime4K.

Tras R1, la siguiente colaboración propuesta es [T1 · Temporadas](docs/descubrimiento.md#temporadas). Antes de empezar, comprueba que sigue libre y acuerda el [contrato de consulta](docs/descubrimiento.md#contrato-de-consulta) con Codex. Sigue la [guía de tarjetas](docs/tarjetas.md#temporadas) para el prototipo. Prepara las cuatro estaciones en 16:9, el selector de año en cabecera, «Todo el año» y el indicador «Actual». El [contrato de temporadas](docs/auditoria-anilist.md#contrato-de-temporadas-para-t1) ya define SeasonQuery y SeasonPage. Prueba el componente con datos ficticios en móvil y tableta mientras Codex integra AniList. No cambies en paralelo el cliente, la navegación ni el importador sin coordinarlo.

Al terminar, deja en la PR el commit listo para integrar, las pruebas ejecutadas y cualquier contrato que deba conocer Codex. Mantén aquí solo instrucciones propias de Claude.
