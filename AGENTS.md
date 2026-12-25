# Nuvio Sakura

- Android para anime. Conserva la licencia GPL-3.0, las atribuciones y el historial de luqmanfadlli/NuvioMobile-Enhanced, rama enhanced. Revisa cambios de upstream mediante Git. No sustituyas la base sin permiso.
- Mantén los espacios de nombres internos, el reproductor, los complementos y AIOmetadata. Usa com.zeykerwr.nuvio.sakura y el sufijo .debug para pruebas.
- Filtra en presentación. No borres catálogos ni reescribas identificadores, orden o preferencias. Conserva películas, series, OVAs, ONAs y especiales.
- Mantén la lectura directa de nuvio_settings_config v1 de Enhanced 1.1.0 y las colecciones independientes. Prueba con datos ficticios y dominios .invalid. Nunca guardes copias reales, tokens, claves, URLs privadas ni local.properties en Git, artefactos, diagnósticos o APK.
- Tras cambios importantes ejecuta ./gradlew :androidApp:assembleFullDebug -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore y las pruebas de migración de composeApp. Documenta qué verificaste realmente y actualiza ROADMAP.md.
