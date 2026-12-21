21/12/26, 13:50   
Prompts para Figma 

**Prompts para Figma** 

https\://gemini.google.com/app/954de1286214b5bb 

*User prompt: Necesito que actues como un diseñador profesional de figma*. *Estamos haciendo un proyecto de oposiciones y tengo que hacer la vista de la realizacion del examen y las respuestas del usuario. Quiero que sigas el estilo de la vista que ha hecho mi compañero. Aqui tienes mis modelos del proyecto por si te ayuden a darme un buen prompt para pasarle a la ia de figma. No te compliques la vida, sigue el estilo de la vista que te he pasado*. 

Response: El estilo de tu compañero (OpoBase) es un diseño SaaS moderno, limpio y minimalista: fondo gris muy claro (\#F8FAFC), tarjetas blancas con bordes sutiles y esquinas redondeadas, tipografía sans-serif limpia (tipo Inter), un azul primario (\#2B6CB0 / \#3182CE) para acciones principales y estados activos, e indicadores de estado en formato píldora *(badges*) con fondos pastel suaves. 

Como tu modelo Realizacion tiene dos estados claros (EN\_CURSO y finalizado/enviado con puntuacionObtenida y acertada por pregunta), te he preparado **dos prompts directos** listos para copiar y pegar en la IA de Figma (Figma AI / Make Designs). 

**1\. Prompt para la vista de "Realización del Examen" (Estado**: **EN\_CURSO)** 

Usa este prompt para diseñar la pantalla donde el opositor está respondiendo el test en tiempo real: 

**Prompt para Figma Al:** Diseña una vista web de aplicación SaaS educativa llamada "OpoBase \- Realización de Test", siguiendo exactamente un estilo minimalista, limpio y corporativo con fondo gris muy claro (\#F8FAFC), tarjetas blancas con bordes sutiles (\#E2E8F0) y color de acento azul primario (\#2B6CB0). 

**Estructura de la interfaz**: 

1\. **Barra lateral izquierda fija (Sidebar)**: Logo azul cuadrado con una "O" blanca 

y texto "OpoBase \- Estudio y preparación". Menú bajo "TU ESPACIO" con: Resumen, Temario, Tests (marcado como activo con fondo azul muy suave \#EBF4FF y texto azul), Etiquetas. Abajo, perfil del usuario con avatar circular de iniciales y nombre. 

2\. **Barra superior (Header):** Breadcrumb "Mi espacio / Tests / Realizar examen", temporizador en curso con icono de reloj, y botón primario azul redondeado "Finalizar y enviar examen". 

3\. **Cabecera del examen**: Título grande del test (ej. "Simulacro Administrativo AGE \- Tema 4"), subtítulo con el estado en un badge amarillo pastel ("En curso") *y* fecha/hora de inicio. 

4\. **Layout principal dividido en 2 columnas**: 

• **Columna izquierda (70% de ancho \- Tarjeta blanca principal)**: Muestra la pregunta actual (ej. "Pregunta 4 de 20") y su puntuación asignada (ej. "1,00 punto"). Enunciado claro de la pregunta. Debajo, 4 opciones de respuesta (A, B, C, D) en contenedores individuales con bordes redondeados; una de ellas seleccionada con borde azul, fondo azul muy claro y radio button activo (permitiendo también visualización de selección múltiple). Al pie de la tarjeta, botones "Anterior" (secundario con borde) y "Siguiente pregunta" (azul primario). 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
1/13   
21/12/26, 13:50   
Prompts para Figma 

• **Columna derecha (30% de ancho \- Tarjeta lateral de navegación)**: Título "Mapa de preguntas". Una cuadrícula con botones numerados del 1 al 20: los ya respondidos en azul suave, el actual con borde azul grueso y los pendientes en gris claro. Debajo, un resumen rápido con preguntas respondidas vs pendientes y un enlace discreto para limpiar selección. 

**2\. Prompt para la vista de "Revisión y Respuestas del Usuario" (Examen finalizado)** 

Usa este prompt para diseñar la pantalla de resultados una vez que el usuario envía el test (fechaEnvio rellena *y* puntuacionObtenida calculada): 

**Prompt para Figma Al:** Diseña una vista web de resultados de examen para la plataforma "OpoBase", con estilo SaaS minimalista: fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía limpia y acentos en azul (\#2B6CB0), verde éxito (\#16A34A) y rojo error (\#DC2626). 

**Estructura de la interfaz**: 

1\. **Sidebar izquierda y Header superior**: Idénticos a una dashboard SaaS moderna con logo "OpoBase", menú con "Tests" activo y breadcrumb "Mi espacio / Tests / Resultados del intento". Botón superior derecho "Volver a Tests". 

2\. **Título y estado**: Título del examen realizado con badge verde pastel 

"Completado" y metadatos de fecha de inicio y fecha de envío. 

3\. **Fila de 3 tarjetas KPI superiores (estilo dashboard)**: 

• Tarjeta 1: Punto indicador azul, cifra grande "7,50 / 10,00", etiqueta "Puntuación obtenida", subtexto "Aprobado (Mínimo 5,00)". 

• Tarjeta 2: Punto indicador verde, cifra grande "15 / 20", etiqueta "Preguntas acertadas", subtexto "3 falladas 2 sin responder".   
· 

• Tarjeta 3: Punto indicador naranja, cifra grande "24m 15s", etiqueta "Tiempo empleado", subtexto "Enviado el 15 dic, 09:42". 

4\. **Sección inferior de desglose de respuestas (Tarjeta blanca ancha)**: 

• Cabecera con barra de búsqueda y filtro desplegable ("Todas las respuestas", "Solo falladas", "Acertadas"). 

• Lista vertical de tarjetas de revisión por cada pregunta. Cada bloque muestra: número de pregunta, badge de estado en la esquina derecha ("Acertada \+0,50 pts" en verde pastel, o "Fallada \-0,15 pts" en rojo pastel), enunciado de la pregunta y las opciones marcadas por el usuario señalando claramente cuál fue su elección y cuál era la respuesta correcta con iconos de check verde y cruz roja. 

**Consejos rápidos para ajustarlo en Figma**: 

• **Componentes reutilizables:** Si la IA te genera las tarjetas de KPI superiores con un estilo distinto al de tu compañero, simplemente copia el componente de las tarjetas de *"Usuarios activos*/*Invitaciones pendientes"* de su archivo y reemplaza los textos. 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
2/13   
21/12/26, 13:50   
Prompts para Figma 

• **Estados de RespuestaUsuario:** En la vista de revisión, asegúrate de diferenciar visualmente las preguntas de respuesta única (radio buttons) frente a las de respuesta múltiple (checkboxes), ya que tu entidad RespuestaUsuario guarda un Set\<Respuesta\> opciones. 

¿Quieres que adaptemos el prompt para incluir algún detalle extra de tus otros modelos (Test, Pregunta o Usuario)? 

*User prompt: ahora necesito el prompt para generar la pantalla del examen* 

Response: Para la pantalla de **Realización del Examen** en sí (enfocada al 100 % en la experiencia del opositor respondiendo preguntas, sin distracciones pero manteniendo exactamente la estética visual de **OpoBase**), aquí tienes el prompt optimizado para Figma Al. 

En esta vista suele funcionar mejor ocultar el menú lateral completo o reducirlo al mínimo para dar protagonismo a la pregunta y al navegador lateral, conservando los colores, tipografía, tarjetas *y* botones de tu compañero: 

**Prompt para Figma Al:** Diseña la pantalla web de realización de un examen online para la plataforma SaaS educativa "OpoBase", manteniendo exactamente el estilo minimalista y limpio de su dashboard: fondo gris claro (\#F8FAFC), tarjetas blancas con bordes sutiles (\#E2E8F0), esquinas redondeadas (8px-12px), tipografía sans- serif limpia (Inter) y color primario azul (\#2B6CB0). 

**Distribución y elementos de la pantalla**: 

1\. **Barra superior (Header de examen limpio)**: 

• Izquierda: Logo cuadrado azul con una "O" blanca \+ texto "OpoBase" *y* el título del test actual ("Simulacro Oficial \- Administrativo AGE · Bloque I"). 

• Centro: Indicador de tiempo restante o transcurrido con icono de reloj en una píldora gris suave (ej. "00:42:18"). 

• Derecha: Botón secundario con borde "Guardar y salir" y botón primario azul redondeado "Entregar examen". 

2\. **Contenido principal (Layout de 2 columnas centrado, máximo 1200px de** 

**ancho)**: 

• **Columna izquierda (70% \- Tarjeta blanca principal de la pregunta)**: 

■ Cabecera de la tarjeta: Etiqueta "Pregunta 7 de 50", badge gris suave con la categoría ("Constitución Española") y texto a la derecha con el valor ("+1,00 pt / \-0,25 fallo"). 

■ Cuerpo: Enunciado claro y legible en texto oscuro (\#1E293B) con buen interlineado. 

■ Opciones de respuesta: 4 bloques verticales tipo tarjeta clicable con borde gris claro y letra identificativa (A, B, C, D) dentro de un círculo. La opción B aparece seleccionada con borde azul (\#2B6CB0), fondo azul muy suave (\#EBF4FF) y radio button azul activo. 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
3/13   
21/12/26, 13:50   
Prompts para Figma 

■ Pie de la tarjeta (separado por una línea sutil): Botón de texto discreto a la izquierda "Borrar respuesta" \+ icono de bandera para "Marcar para revisar". A la derecha, botones "← Anterior" (blanco con borde) y "Siguiente →" (azul primario). 

。 **Columna derecha (30% \- Panel lateral de navegación)**: 

·   
Tarjeta blanca superior: Título "Navegación del test" *y* barra de progreso horizontal azul ("18 de 50 respondidas"). 

■ Cuadrícula de botones cuadrados pequeños (del 1 al 50\) con estados visuales claros: respondidas en azul suave (\#EBF4FF) con texto azul, pregunta actual (7) con borde azul oscuro grueso, marcadas para revisar con un pequeño punto naranja, *y* sin 

responder en gris muy claro. 

Leyenda compacta al pie de la tarjeta explicando los 4 estados (Respondida, Actual, Revisar, Pendiente). 

**Tip rápido para Figma Al**: 

Si ves que Figma Al intenta meter el menú lateral izquierdo de tu compañero y te deja poco espacio para leer las preguntas cómodamente, déjalo así si quieres coherencia total con el resto de pantallas, o bien usa esta versión sin sidebar para simular el "modo concentración" al iniciar un test. 

¿Necesitas algún ajuste para preguntas de tipo multirrespuesta (checkboxes) o lo dejamos así con selección única? 

*User prompt: maximo puedo poner 2000 caracteres* 

Response: Aquí tienes el prompt optimizado para la pantalla de realización del examen, condensado en unos **1.450 caracteres** para que te entre de sobra en el límite de Figma Al sin perder ningún detalle visual ni funcional: 

**Copia y pega este prompt**: 

Diseña la interfaz web de realización de un examen para la plataforma SaaS educativa "OpoBase", con estilo minimalista y corporativo: fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía sans-serif limpia (Inter) y azul primario (\#2B6CB0). 

**Estructura de la pantalla:** 

1\. **Header superior**: A la izquierda, logo cuadrado azul con "O" blanca \+ texto 

"OpoBase" y título "Simulacro Administrativo AGE". En el centro, temporizador "00:42:18" en píldora gris suave. A la derecha, botón secundario con borde "Guardar y salir" y botón primario azul "Entregar examen". 

2\. **Layout principal (2 columnas centradas)**: 

• **Columna izquierda (70% \- Tarjeta blanca de pregunta)**: Cabecera con "Pregunta 7 de 50", badge de tema y puntuación ("+1,00 pt / \-0,25"). Enunciado claro de la pregunta. Debajo, 4 tarjetas clicables con opciones 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
4/13   
21/12/26, 13:50   
Prompts para Figma 

(A, B, C, D); la opción B seleccionada con borde azul (\#2B6CB0), fondo azul suave (\#EBF4FF) *y* radio button activo. En el pie, enlaces "Borrar respuesta" y "Marcar para revisar" a la izquierda, *y* botones "Anterior" y "Siguiente" (azul) a la derecha. 

• **Columna derecha (30% \- Tarjeta de navegación):** Título "Mapa de preguntas", barra de progreso azul ("18/50 respondidas") y cuadrícula de botones numerados del 1 al 50 mostrando estados: respondidas en azul suave, actual con borde azul grueso, marcadas con punto naranja y pendientes en gris claro, más su leyenda inferior. 

¿Te sirve así o quieres que hagamos la versión corta también para la vista de resultados/respuestas? 

*User prompt: y ese me va a hacer lo mismo que con el otro promtp?* 

Response: No exactamente, tienen una diferencia importante en la **estructura** y el **objetivo:** 

• **El primer prompt (el largo del primer mensaje)** mantiene **la barra lateral izquierda completa** de tu compañero (donde pone *Resumen, Temario, Tests, Etiquetas*). Está pensado como una pantalla integrada dentro del panel principal con un mapa de 20 preguntas. 

• **Este último prompt corto** elimina el menú lateral para darle todo el ancho a un **"modo examen sin distracciones"** (solo deja la barra superior con el temporizador y el botón de entregar) y amplía la cuadrícula a 50 preguntas con barra de progreso y opción de "marcar para revisar". 

Si quieres que sea **100**% **idéntico en estructura al archivo de tu compañero** (conservando la barra lateral izquierda fija con su menú y avatar abajo, tal cual aparece en su captura), usa este otro prompt corto (unos 1.400 caracteres) que mantiene su mismo *layout*: 

**Prompt corto manteniendo la barra lateral de tu compañero**: 

Diseña una vista web de realización de examen para la plataforma SaaS "OpoBase", replicando exactamente la estructura y estilo minimalista de su dashboard: fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía Inter y azul primario (\#2B6CB0). 

**Estructura:** 

1\. **Sidebar izquierda fija (240px):** Logo cuadrado azul con "O" blanca \+ 

"OpoBase \- Estudio y preparación". Menú "TU ESPACIO" con Resumen, Temario, Tests (activo con fondo azul suave \#EBF4FF y texto azul) y Etiquetas. Abajo, enlace "Centro de ayuda" y tarjeta con perfil de usuario. 

2\. **Header superior**: Breadcrumb "Mi espacio / Tests / Realizar examen", 

temporizador "00:42:18" en píldora gris suave y botón primario azul "Entregar examen". 

3\. **Contenido principal (2 columnas)**: 

**O**   
**Izquierda (70% \- Tarjeta blanca de pregunta)**: Título del test arriba. Dentro de la tarjeta: "Pregunta 7 de 30" y badge de puntuación. Enunciado claro y 4 opciones clicables (A, B, C, D); la opción B 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
5/13   
21/12/26, 13:50   
Prompts para Figma 

seleccionada con borde azul (\#2B6CB0), fondo azul suave (\#EBF4FF) y radio button activo. Al pie, botones "Anterior" y "Siguiente" (azul). 

• **Derecha (30% \- Tarjeta lateral):** Título "Mapa de preguntas", cuadrícula numerada del 1 al 30 (respondidas en azul suave, actual con borde azul, pendientes en gris claro) y resumen de respondidas vs pendientes. 

**En resumen:** si vas a presentar el proyecto y quieres que parezca hecho por la misma persona sin tocar nada, **usa este último** porque mantiene la barra lateral exacta de la captura de tu compañero. 

\-   
*User prompt: Necesito que redactes un prompt listo para pegar en Figma Al*. *El prompt final debe tener menos de 2.000 caracteres, contando espacios*. *Contexto: estoy diseñando una pantalla web para una aplicación de estudio de oposiciones*. *Es la HU\-37: el usuario marca una o varias opciones de respuesta para una pregunta de un test y guarda su selección*. *El diseño debe ser sencillo, claro y realista para un proyecto de 2o de DAM*. *Pide a Figma que diseñe una pantalla de examen de escritorio con: \- Nombre del test y progreso, por ejemplo, "Pregunta 1 de 10". \- Enunciado de una pregunta. \- Cuatro opciones con casillas cuadradas, ya que puede haber varias respuestas correctas. \- Un ejemplo visual con dos opciones marcadas*. *\- Botón "Guardar respuesta". \- Mensaje de validación breve si no se ha marcado ninguna opción.* \- *Estilo limpio, legible y coherente con una aplicación educativa; sin animaciones ni elementos decorativos innecesarios*. *El resultado debe mostrar claramente los estados de las casillas marcadas y sin marcar. No añadas pantallas*, *funciones ni elementos que no estén relacionados con marcar y guardar respuestas*. *Devuelve únicamente el prompt final para Figma y al final indica su número de caracteres. Sigue el estilo de todas las demas que hemos hecho si hay algo en este prompt diferente a ese estilo ignoralo* 

Response: Diseña una pantalla web de escritorio para una aplicación SaaS educativa llamada "OpoBase", replicando exactamente su estilo minimalista y corporativo: fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía sans-serif limpia (Inter) y color primario azul (\#2B6CB0), sin elementos decorativos innecesarios. 

Estructura de la interfaz: 

1\. Sidebar izquierda fija (240px): Logo cuadrado azul con una "O" blanca \+ "OpoBase \- 

Estudio y preparación". Menú bajo "TU ESPACIO" con Resumen, Temario, Tests (activo con fondo azul suave \#EBF4FF y texto azul) y Etiquetas. Abajo, enlace "Centro de ayuda" y tarjeta de perfil de usuario. 

2\. Header superior: Breadcrumb "Mi espacio / Tests / Realizar test". 

3\. Contenido principal: 

• Título del test arriba (ej. "Simulacro Administrativo AGE \- Tema 4"). 

•   
Tarjeta blanca principal centrada con cabecera que muestra el progreso "Pregunta 1 de 10" y una indicación discreta de selección múltiple. 

• Enunciado claro y legible de la pregunta en texto oscuro (\#1E293B). 

• Cuatro opciones de respuesta en bloques clicables con bordes redondeados *y* casillas cuadradas (checkboxes). Mostrar un ejemplo visual claro con dos opciones marcadas (borde azul \#2B6CB0, fondo azul suave \#EBF4FF y checkbox azul con check blanco) y dos opciones sin marcar (borde gris claro y checkbox vacío). 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
6/13   
21/12/26, 13:50   
Prompts para Figma 

Debajo de las opciones, un mensaje de validación breve y discreto en tono naranja o rojo suave indicando "Debes marcar al menos una opción antes de guardar". 

• Al pie de la tarjeta, botón primario azul redondeado "Guardar respuesta". 

Número de caracteres (con espacios): 1.662 

*User prompt: HU\-35- Enviar examen y mostrar nota Diseña la pantalla de examen de OpoBase*, *una aplicación web para estudiar oposiciones*. *Mantén el estilo de las pantallas existentes, con fondo claro, tarjetas blancas con bordes redondeados, botones azules y la misma tipografía y tamaños de letra*. *Representa dos estados de la misma pantalla. Estado 1. Examen en curso*: *\- Nombre del test. \- Número de preguntas* y *puntuación máxima. \- Tarjetas con preguntas y opciones de respuesta mediante casillas*. *\- Botones para guardar o actualizar las respuestas. \- Botón azul "Enviar examen" al final. Estado 2\. Examen enviado: \- Mensaje "Examen enviado correctamente"*. *\- Nota obtenida y puntuación máxima.* \- *Ejemplo "Nota: 7 de 10". \- Opciones desactivadas para impedir cambios. Utiliza un diseño sencillo*, *ordenado y adecuado para un proyecto de 2o de DAM. Mantén la navegación lateral existente*. *No añadas gráficos ni funcionalidades adicionales. HU\-40— Dejar una pregunta en blanco Diseña una tarjeta de pregunta de la pantalla de examen de OpoBase, aplicación web de estudio de oposiciones. Conserva el estilo visual de la aplicación existente*, *con tarjetas blancas, bordes redondeados, texto oscuro y botones azules*. *Representa dos estados de* la *misma pregunta*. *Estado 1\. Respuesta guardada: \- Enunciado de una pregunta. \- Cuatro opciones con casillas cuadradas*. *\- Una o varias opciones marcadas. \- Botón "Actualizar respuesta". \- Botón secundario "Dejar en blanco". Estado 2\. Después de pulsar "Dejar en blanco"*: *\- La misma pregunta con todas las casillas desmarcadas. \- Botón "Guardar respuesta". \- Mensaje "Respuesta eliminada. La pregunta queda en blanco". Mantén la misma estructura, tipografía y espaciado que la pantalla de examen. Diseña únicamente estos estados con un estilo sencillo*. *Podrias hacer un prompt solo para añadir todo esto*, *la pantalla de examen ya la tengo diseñada asi que seria actualizarla mas que diseñar una nueva recuerda que son max 2000 caracteres* 

Response: Actualiza la pantalla de examen existente de OpoBase (manteniendo su sidebar izquierda, header, fondo \#F8FAFC, tarjetas blancas con bordes \#E2E8F0, tipografía Inter y botones azules \#2B6CB0) para representar de forma clara y sencilla dos estados de la misma vista y los estados de una tarjeta de pregunta. Sin gráficos ni funciones adicionales. 

Estado 1- Examen en curso: 

• Cabecera con nombre del test, número de preguntas y puntuación máxima. 

• Lista de tarjetas de preguntas con cuatro opciones en casillas cuadradas (checkboxes). 

• En una pregunta con respuesta ya guardada (una o varias casillas marcadas con fondo \#EBF4FF y borde \#2B6CB0), muestra el botón azul "Actualizar respuesta" y el botón secundario con borde "Dejar en blanco". 

• En una pregunta recién dejada en blanco, muestra todas las casillas desmarcadas, el botón azul "Guardar respuesta" y el mensaje breve "Respuesta eliminada. La pregunta queda en blanco". 

• Al final de la página, un botón azul principal "Enviar examen". 

Estado 2 \- Examen enviado (mostrar al lado o debajo como variante de la misma pantalla): 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
7/13   
21/12/26, 13:50   
Prompts para Figma 

• En la parte superior, banner o tarjeta en verde pastel con el mensaje "Examen enviado correctamente" junto a la nota obtenida y puntuación máxima (ejemplo: "Nota: 7 de 10"). 

• Las mismas tarjetas de preguntas pero con todas las casillas *y* opciones deshabilitadas visualmente (estado disabled, tonos grisáceos suaves) para impedir cambios, y sin los botones de guardar, actualizar, dejar en blanco ni enviar. 

Número de caracteres (con espacios): 1.540 

*User prompt: HU\-34- Historial de realizaciones Diseña la pantalla "Mi historial" de OpoBase*, *una aplicación web para estudiar oposiciones. Mantén el estilo de la aplicación existente, con menú lateral, fondo claro, tarjetas blancas con bordes redondeados y botones azules. Incluye:* \- *Título "Mi historial"*. *\- Descripción "Consulta tus realizaciones y resultados*". *\- Lista de realizaciones en tarjetas*. \- *Nombre del test. \- Fecha de inicio. \- Estado "En curso"* o *"Enviada".* \- *Nota obtenida y puntuación máxima cuando esté enviada. \- Botón "Ver detalle" en cada tarjeta*. *\- Paginación inferior con botones "Anterior" y "Siguiente"*. *Diseña también el detalle de una realización con su nombre*, *estado*, *fechas y nota. Utiliza ejemplos como "Test de Derecho Administrativo" y "Test de Constitución". Mantén tamaños de letra, espaciado y estructura coherentes con el resto de la aplicación. HU\-36*\-*Borrar una realización Diseña la acción de borrar una realización desde la pantalla "Mi historial" de OpoBase*. *Mantén la misma apariencia que el historial existente, con tarjetas blancas, bordes redondeados, menú lateral y tipografía sencilla*. *Representa dos estados*. *Estado 1\. Historial: \- Tarjeta con nombre del test*, *fecha*, *estado y nota*. *\- Botón* "*Ver detalle". \- Botón secundario "Borrar" con borde rojo. Estado 2. Confirmación: \- Ventana de confirmación sencilla*. *\- Título "Borrar realización". \- Texto* "¿*Quieres borrar esta realización del historial?"*. *\- Botón "Cancelar". \- Botón rojo "Borrar". Tras confirmar*, *la tarjeta desaparece del historial. Evita cambios innecesarios en el diseño*. *Mantén una apariencia sencilla y coherente con la aplicación. HU\-38- Revisar respuestas y resultados Diseña la pantalla de revisión de una realización enviada en OpoBase, una aplicación web para estudiar oposiciones*. *Mantén el estilo visual del historial, con menú lateral*, *fondo claro*, *tarjetas blancas y bordes redondeados. Incluye: \- Botón "Volver al historial". \- Nombre del test. \- Estado "Enviada". \- Nota obtenida y puntuación máxima*. *\- Una tarjeta por pregunta. \- Enunciado y opciones de respuesta. \- Identificación de las opciones que marcó el usuario. \- Resultado "Correcta" en verde o "Incorrecta" en rojo. \- Puntos obtenidos en cada pregunta. \- Texto "Sin responder. O puntos" para preguntas en blanco. Muestra ejemplos de una pregunta correcta*, *una incorrecta y una sin responder. Las opciones deben mostrarse en modo lectura*. *Mantén la tipografía y el espaciado de las demás pantallas*. *Usa un diseño sencillo para un proyecto de 2o de DAM. Puedes meter todo esto en un solo prompt?* 

Response: Diseña tres vistas conectadas para "Mi historial" en OpoBase, manteniendo su estilo SaaS minimalista: sidebar izquierda fija (240px), header superior, fondo \#F8FAFC, tarjetas blancas redondeadas con bordes \#E2E8F0, tipografía Inter y azul primario \#2B6CB0. Sin gráficos ni adornos innecesarios. 

1\. Vista "Mi historial" (HU-34 y HU-36): 

• Título "Mi historial" y subtítulo "Consulta tus realizaciones y resultados". 

• Lista de tarjetas con nombre del test (ej. "Test de Derecho Administrativo", "Test de Constitución"), fecha de inicio, badge de estado ("En curso" en amarillo pastel o "Enviada" en verde pastel), *y* nota obtenida/máxima si está enviada (ej. "7 / 10"). 

• Cada tarjeta incluye botón azul "Ver detalle" *y* botón secundario con borde rojo "Borrar". 

•   
Paginación inferior con "Anterior" y "Siguiente". 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
8/13   
21/12/26, 13:50 

2\. Modal de confirmación (HU-36):   
Prompts para Figma 

• Ventana modal sencilla superpuesta sobre el historial con título "Borrar realización", texto "¿Quieres borrar esta realización del historial?", botón secundario "Cancelar" y botón rojo "Borrar". 

3\. Vista "Detalle y revisión de respuestas" (HU-34 y HU-38): 

• Botón superior "Volver al historial". 

• Cabecera con nombre del test, badge "Enviada", fechas de inicio/envío y nota final (ej. "7/ 10"). 

• Lista de tarjetas por pregunta en modo solo lectura (sin interacción), con enunciado, 

opciones mostrando las marcadas por el usuario y puntos obtenidos: 

• Pregunta 1: badge verde "Correcta" y puntos sumados.   
O 

• Pregunta 2: badge rojo "Incorrecta" y puntos. 

• Pregunta 3: texto gris "Sin responder · 0 puntos". 

Número de caracteres (con espacios): 1.611 

*User prompt: HU\-41* \- *Repasar preguntas falladas Diseña una pantalla de repaso de preguntas falladas para OpoBase*. *Mantén el menú lateral*, *fondo claro, tarjetas blancas*, *bordes redondeados y la tipografía de la aplicación existente. Incluye \- Título "Repasar preguntas falladas"*. *\- Descripción breve*. *\- Una tarjeta por pregunta. \- Enunciado y opciones de respuesta*. *\- Botón "Mostrar solución". \- Estado después de pulsar el botón, con las opciones correctas en verde*. *\- Explicación de la pregunta cuando exista*. *\- Mensaje "Todavía no tienes preguntas falladas" si no hay datos*. *\- Botón para volver al panel de estadísticas. Usa un diseño sencillo y coherente con las demás pantallas*. *Ahora necestio esta* 

Response: Diseña la pantalla web "Repasar preguntas falladas" (HU-41) para la plataforma SaaS educativa "OpoBase", replicando exactamente su estilo minimalista *y* corporativo: sidebar izquierda fija (240px) con el logo azul y menú "TU ESPACIO", header superior con breadcrumb, fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía sans-serif limpia (Inter) y azul primario (\#2B6CB0). 

Estructura de la interfaz: 

1\. Cabecera: 

• Botón secundario discreto "Volver a estadísticas" arriba a la izquierda. 

• Título principal "Repasar preguntas falladas" y subtítulo breve "Revisa tus errores anteriores y consulta la solución correcta". 

2\. Lista de tarjetas de preguntas (mostrando dos estados): 

•   
Tarjeta 1 (Estado inicial): Enunciado claro de la pregunta y cuatro opciones de respuesta en bloques con borde gris suave y checkboxes/radio buttons sin marcar. Al pie, botón primario azul redondeado "Mostrar solución". 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=b...   
9/13   
21/12/26, 13:50   
Prompts para Figma 

•   
Tarjeta 2 (Estado tras pulsar "Mostrar solución"): La misma estructura de pregunta, pero con las opciones correctas resaltadas en verde éxito (borde \#16A34A, fondo verde pastel muy suave y check verde). Debajo de las opciones, un bloque de texto informativo con fondo gris muy claro o azul suave que contiene la "Explicación:" de la respuesta correcta. 

3\. Estado vacío (Empty state \- mostrar como variante o bloque inferior): 

• Una tarjeta blanca centrada con un icono minimalista y el mensaje "Todavía no tienes preguntas falladas" en texto oscuro y legible. 

Diseño sencillo, ordenado y coherente con el resto de pantallas, sin gráficos ni adornos innecesarios. 

Número de caracteres (con espacios): 1.622 

*User prompt: HU\-42- Evolución de mis notas Diseña el gráfico* "*Evolución de tus notas" del panel de estadísticas de OpoBase. Mantén la estructura visual existente, con fondo claro*, *tarjetas blancas, bordes redondeados y tipografía sencilla. Dentro de una tarjeta incluye \- Título "Evolución de tus notas*". *\- Gráfico de líneas*. \- *Fechas de los exámenes en el eje horizontal*. *Notas de 0 a 10 en el eje vertical. \- Línea azul con puntos para cada examen*. *\- Ejemplo de notas 5,* 7, *6, 8 y 9\. \- Mensaje "Todavía no tienes notas disponibles" cuando no haya datos*. *El gráfico debe encajar en el panel existente junto a las otras estadísticas. Diseño sencillo para un proyecto de 2o de DAM. Y este ultimo* 

Response: Diseña un componente de gráfico de estadísticas "Evolución de tus notas" (HU-42) para el panel de estadísticas de la plataforma SaaS educativa "OpoBase", replicando exactamente su estilo minimalista y corporativo: fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía sans-serif limpia (Inter) y azul primario (\#2B6CB0). 

Estructura de la tarjeta (mostrar dos estados lado a lado o uno debajo del otro para encajar junto a las demás estadísticas del panel): 

1\. Estado con datos: 

•   
Tarjeta blanca con borde sutil (\#E2E8F0) y esquinas redondeadas. 

• Título superior en texto oscuro y negrita: "Evolución de tus notas". 

• Gráfico de líneas limpio y sencillo: 

。 Eje vertical (Y) con escala del 0 al 10 y líneas guía horizontales muy suaves en gris 

claro (\#F1F5F9). 

• Eje horizontal (X) con fechas de los exámenes (ej. "02 dic", "05 dic", "09 dic", "12 dic", "15 dic"). 

• Una sola línea continua de color azul primario (\#2B6CB0) con puntos circulares marcados en cada examen representando exactamente la secuencia de notas: 5, 7, 6, 8 y 9\. 

2\. Estado vacío (Empty state): 

• La misma estructura de tarjeta blanca con el título "Evolución de tus notas", pero en lugar del gráfico muestra un espacio limpio y centrado con un mensaje sencillo en gris oscuro: 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=...   
10/13   
21/12/26, 13:50 

"Todavía no tienes notas disponibles".   
Prompts para Figma 

Diseño ordenado, sobrio y sin elementos decorativos innecesarios, adecuado para un proyecto de 2o de DAM. 

Número de caracteres (con espacios): 1.448 

*User prompt: Diseña la pantalla web "Repasar preguntas falladas" (HU\-41\) para la plataforma SaaS educativa "OpoBase", replicando exactamente su estilo minimalista y corporativo: sidebar izquierda fija (240px) con el logo azul y menú "TU ESPACIO", header superior con breadcrumb*, *fondo gris claro (\#F8FAFC)*, *tarjetas blancas redondeadas con bordes finos (\#E2E8F0)*, *tipografía sans\-serif limpia (Inter) y azul primario (\#2B6CB0). Estructura de la interfaz: 1\. Cabecera: \- Botón secundario discreto "Volver* a *estadísticas" arriba a la izquierda. \- Título principal "Repasar preguntas falladas" y subtítulo breve "Revisa tus errores anteriores y consulta la solución correcta*". *1\. Lista de tarjetas de preguntas (mostrando dos estados):* \- *Tarjeta 1 (Estado inicial): Enunciado claro de la pregunta y cuatro opciones de respuesta en bloques con borde gris suave y checkboxes/radio buttons sin marcar. Al pie, botón primario azul redondeado "Mostrar solución". \- Tarjeta 2 (Estado tras pulsar "Mostrar solución*"*)*: *La misma estructura de pregunta*, *pero con las opciones correctas resaltadas en verde éxito (borde* \#*16A34A, fondo verde pastel muy suave y check verde). Debajo de las opciones*, *un bloque de texto informativo con fondo gris muy claro o azul suave que contiene la* "*Explicación:" de la respuesta correcta. 1\. Estado vacío (Empty state \- mostrar como variante o bloque inferior):* \- *Una tarjeta blanca centrada con un icono minimalista y el mensaje "Todavía no tienes preguntas falladas" en texto oscuro y legible. Diseño sencillo, ordenado y coherente con el resto de pantallas, sin gráficos ni adornos innecesarios*. *Diseña un componente de gráfico de estadísticas "Evolución de tus notas" (HU\-42\) para el panel de estadísticas de la plataforma SaaS educativa "OpoBase", replicando exactamente su estilo minimalista y corporativo: fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0)*, *tipografía sans\-serif limpia (Inter) y azul primario (\#2B6CB0)*. *Estructura de la tarjeta (mostrar dos estados lado a lado o uno debajo del otro para encajar junto a las demás estadísticas del panel): 1*. *Estado con datos*: *\- Tarjeta blanca con borde sutil (\#E2E8F0) y esquinas redondeadas. \- Título superior en texto oscuro y negrita:* "*Evolución de tus notas"*. *\- Gráfico de líneas limpio y sencillo: \- Eje vertical (Y) con escala del 0 al 10 y líneas guía horizontales muy suaves en gris claro (\#F1F5F9). \- Eje horizontal (X) con fechas de los exámenes (ej. "02 dic", "05 dic", "09 dic", "12 dic",* "*15* dic"). *\- Una sola línea continua de color azul primario (\#2B6CB0) con puntos circulares marcados en cada examen representando exactamente la secuencia de notas: 5, 7, 6,* 8 y *9\. 1. Estado vacío (Empty state):* \- *La misma estructura de tarjeta blanca con el título* "*Evolución de tus notas", pero en lugar del gráfico muestra un espacio limpio y centrado con* un *mensaje sencillo en gris oscuro: "Todavía no tienes notas disponibles". Diseño ordenado*, *sobrio y sin elementos decorativos innecesarios, adecuado para un proyecto de 2o de DAM*. *Me puedes unificar estos 2 en un solo prompt* 

Response: Aquí tienes ambos prompts unificados en uno solo, manteniendo el límite de menos de 2.000 caracteres para que puedas pegarlo directamente en Figma Al: 

Diseña una pantalla web de escritorio de estadísticas y repaso para la plataforma SaaS educativa "OpoBase", replicando su estilo minimalista y corporativo: sidebar izquierda fija (240px) con logo azul y menú "TU ESPACIO", header con breadcrumb, fondo gris claro (\#F8FAFC), tarjetas blancas redondeadas con bordes finos (\#E2E8F0), tipografía Inter y azul primario (\#2B6CB0). 

Estructura de la interfaz: 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=...   
11/13   
21/12/26, 13:50   
Prompts para Figma 

1\. Cabecera: Botón secundario "Volver a estadísticas", título "Repasar preguntas falladas" y 

subtítulo "Revisa tus errores y consulta tu progreso". 

2\. Sección "Evolución de tus notas" (HU-42): 

•   
Tarjeta blanca con título "Evolución de tus notas" y gráfico de líneas sencillo: eje Y del 0 al 10 con líneas guía (\#F1F5F9), eje X con fechas ("02 dic", "05 dic", "09 dic", "12 dic", "15 dic"), y una línea azul (\#2B6CB0) con puntos representando las notas: 5, 7, 6, 8 y 9. 

• Mostrar al lado una variante de estado vacío con el mismo título y el texto centrado "Todavía no tienes notas disponibles". 

3\. Sección "Repasar preguntas falladas" (HU-41): 

**•** 

•   
Tarjeta 1 (Estado inicial): Enunciado, cuatro opciones con borde gris suave y checkboxes/radios sin marcar. Al pie, botón azul "Mostrar solución". 

Tarjeta 2 (Solución visible): Misma estructura con las opciones correctas resaltadas en 

verde (borde \#16A34A, fondo verde pastel y check verde) y un bloque inferior con fondo suave con la "Explicación:" de la respuesta correcta. 

• Estado vacío inferior: Tarjeta blanca centrada con icono minimalista y el texto "Todavía no tienes preguntas falladas". 

Diseño sencillo, limpio y sobrio, adecuado para un proyecto de 2o de DAM. 

Número de caracteres (con espacios): 1.662 

*User prompt: me he quedado sin tokens en la ia de figma, que puedo hacer*? 

Response: ¡Un clásico cuando estás en la recta final de un proyecto de DAM\! No te preocupes, tienes varias alternativas rápidas para sacar adelante esas dos últimas pantallas (HU-41 y HU- 42\) sin perder el ritmo: 

**1\. Montarlo tú mismo reutilizando componentes (la opción más rápida y limpia)** 

Como ya tienes la pantalla de examen y la de historial hechas en Figma, en realidad **no necesitas la IA** para terminar esto: 

**• Para HU-41 (Repasar preguntas falladas):** Duplica el frame de tu pantalla de examen. Cambia el título, quita los botones de "Enviar/Guardar" y pon "Mostrar solución". Duplica la tarjeta de la pregunta y simplemente cámbiale el borde a \#16A34A y el fondo a verde pastel (\#FOFDF4) a las respuestas correctas. Te llevará literalmente 5 minutos. 

**• Para HU-42 (Gráfico de líneas):** En Figma, en la barra de herramientas, usa el **Lápiz (Pen Tool / tecla P)** para trazar una línea en zigzag con 5 puntos (altura 5, 7, 6, 8, 9), ponle grosor 2px color \#2B6CB0 y coloca 5 circulitos azules en los vértices. Si no quieres dibujarlo, puedes usar un plugin gratuito de la comunidad de Figma como **Chart** o **Charts**, que te generan gráficos de líneas vectoriales editables en un clic. 

**2\. Usar otras IAs de diseño gratuitas (con opción de exportar a Figma)** 

Si prefieres que te lo genere una IA igualmente: 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=...   
12/13   
21/12/26, 13:50   
Prompts para Figma 

• **v0 (de Vercel) o Claude**: Pégales el último prompt unificado y pídeles que te generen el diseño en HTML/Tailwind (en un solo componente visual). Aunque no sea Figma nativo, puedes hacerle una captura o usar la extensión **html.to.design** en Figma para importar la web generada directamente como capas editables en tu archivo. 

**• Relume / Uizard / Galileo Al**: Ofrecen planes gratuitos con créditos iniciales suficientes para generar 1 o 2 pantallas. 

**3\. Plan de estudiante de Figma (por si no lo tienes)** 

Como estás estudiando 2o de DAM, tienes derecho a **Figma Education** gratis con tu correo del instituto. Aunque las cuotas de IA también tienen límites, si aún no lo has activado o puedes pedirle a un compañero del grupo que genere esa pantalla con su cuenta (y luego copiáis y pegáis el frame a tu archivo), lo tenéis resuelto en segundos. 

Si quieres, te paso el código HTML/Tailwind listo para abrir en el navegador o importar con *html.to.design* y así te lo quitas de encima en dos minutos. 

*User prompt: pasamelo para importarlo* 

Response: Tu archivo HTML está listo para importar en Figma 

\[file-tag: code-generated-file-2fe3a216-9a72-4371-8783-794f4f12cfdc\] 

Incluye la pantalla completa de **Estadísticas *y* Repaso (HU-41 y HU-42)** respetando el estilo exacto de **OpoBase** (sidebar fija, header, paleta \#F8FAFC / \#E2E8F0 / \#2B6CB0, tipografía Inter y gráfico de líneas en **SVG vectorial** para que se importe limpio en Figma). 

**Cómo importarlo a Figma en 30 segundos** 

1\. Descarga el archivo opobase\_hu41\_hu42.html. 

→   
2\. Abre tu archivo en Figma *y* ejecuta el plugin gratuito **html.to.design** (menú *Plugins* – 

busca html.to.design). 

3\. En el plugin, ve a la pestaña **File**, arrastra el archivo .html que has descargado y pulsa 

**Import** (selecciona el ancho de escritorio 1440px si te lo pide). 

4\. En unos segundos tendrás toda la vista convertida en frames y capas editables listas para 

unir al proyecto de tu compañero. 

https://gemini.google.com/app/954de1286214b5bb?is\_sa=1\&is\_sa=1\&android-min-version=301356232\&ios-min-version=322.0\&campaign\_id=... 13/13 