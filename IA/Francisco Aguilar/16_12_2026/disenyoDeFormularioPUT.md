  ------------ Gemini ----------

Comportate como un diseñador y programador experto y crea un prompt para Figma Ai donde se proponga un diseño para un formulario de edicion de una etiqueta que contenga los atributos de nombre y color, siguiendo el formato de la imagen que te comparto. Como resultado entregame el prompt

Plaintext
Diseña una interfaz web desktop limpia y minimalista (1440x900px) en español para una plataforma SaaS de oposiciones llamada "OpoBase", replicando exactamente la arquitectura visual, paleta de colores, tipografía y espaciado de la pantalla de formulario de la aplicación, adaptada específicamente para la **edición de una etiqueta existente**:

1. **Estética y Paleta de Colores:**
   - Fondo general gris muy claro (#F8FAFC).
   - Superficies de tarjetas y barra superior en blanco puro (#FFFFFF) con bordes finos de 1px en gris claro (#E2E8F0) y esquinas redondeadas (12px en tarjetas principales, 8px en inputs y botones).
   - Color primario: azul vibrante (#2563EB) con texto blanco para la acción principal.
   - Tipografía sans-serif moderna (Inter o sistema), jerarquía clara con títulos en gris oscuro casi negro (#0F172A) y textos secundarios en gris medio (#64748B).

2. **Barra de Navegación Superior (Topbar):**
   - Altura de 64px, fondo blanco con borde inferior sutil (#E2E8F0).
   - A la izquierda: Breadcrumb con enlaces en gris claro ("Mi espacio / Etiquetas /") y página activa en negrita oscuro ("Editar etiqueta").
   - A la derecha: Barra de búsqueda redondeada con icono de lupa y placeholder "Buscar en OpoBase", seguida de un avatar circular azul claro (#DBEAFE) con iniciales "LM" en azul oscuro (#1E40AF).

3. **Encabezado de Página (Page Header):**
   - Alineado al ancho del contenedor principal.
   - A la izquierda: Título H1 grande en negrita "Editar etiqueta" y subtítulo descriptivo debajo: "Modifica el nombre o el color identificador de esta etiqueta en el temario."
   - A la derecha: Dos botones alineados horizontalmente: botón secundario blanco con borde gris "Cancelar" y botón primario azul sólido "Guardar cambios".

4. **Tarjeta Principal del Formulario (con datos precargados):**
   - Contenedor blanco único con borde sutil (#E2E8F0) y padding amplio (24px–32px) dividido en dos secciones separadas por una línea divisoria horizontal fina (#E2E8F0):
   - **Sección 1 (Nombre de la etiqueta):**
     - Label en negrita pequeña: "Nombre de la etiqueta" acompañado de un badge gris suave redondeado: "Obligatorio · Máx. 40 caracteres".
     - Campo de texto (input) de ancho completo con borde gris claro, esquinas redondeadas y valor precargado: "Derecho Constitucional".
     - Texto de ayuda sutil debajo a la derecha indicando el conteo actual: "22 / 40 caracteres".
   - **Sección 2 (Color identificador y vista previa):**
     - Cabecera de sección con el título en negrita "Color identificador" a la izquierda y una insignia gris suave "Formato RGB".
     - Fila horizontal organizada con:
       - Un selector de color interactivo (muestra cuadrada redondeada de color azul #2563EB con borde).
       - Un campo de texto en fuente monoespaciada mostrando el valor actual: "rgb(37, 99, 235)".
       - Una paleta rápida de 6 círculos de colores predefinidos seleccionables (Azul #2563EB con anillo de selección activo, Verde, Morado, Marrón/Naranja, Turquesa y Rojo).
     - Debajo, un recuadro sutil gris claro (#F8FAFC) con borde fino de vista previa en vivo: título pequeño "Vista previa en vivo" y debajo la etiqueta renderizada en tiempo real como una píldora (badge redondeado) con fondo azul #2563EB y texto blanco "Derecho Constitucional"[cite: 1, 2].

     Asegurate de que tenga menos de 2000 caracteres

Plaintext
Diseña una interfaz web desktop limpia y minimalista (1440x900px) en español para el SaaS "OpoBase", replicando la estética de su formulario estándar para **editar una etiqueta**:

1. **Estilo y Colores:**
   - Fondo gris claro (#F8FAFC); tarjetas y topbar en blanco (#FFFFFF) con borde de 1px (#E2E8F0) y esquinas redondeadas (12px tarjetas, 8px inputs/botones).
   - Acento primario azul (#2563EB). Tipografía Inter con títulos en #0F172A y textos secundarios en #64748B.

2. **Topbar (64px alto):**
   - Izquierda: Breadcrumb "Mi espacio / Etiquetas /" en gris y "Editar etiqueta" en negrita oscuro.
   - Derecha: Buscador redondeado "Buscar en OpoBase" con lupa y avatar circular azul claro (#DBEAFE) con iniciales "LM" (#1E40AF).

3. **Encabezado de Página:**
   - Izquierda: Título H1 "Editar etiqueta" y subtítulo "Modifica el nombre o el color identificador de esta etiqueta en el temario."
   - Derecha: Botón secundario blanco "Cancelar" y botón primario azul "Guardar cambios".

4. **Tarjeta Principal del Formulario (con datos precargados):**
   - Contenedor blanco (padding 28px) dividido por un separador horizontal (#E2E8F0):
   - **Sección 1 (Nombre):** Label "Nombre de la etiqueta" con badge gris "Obligatorio · Máx. 40 caracteres". Input de ancho completo con valor "Derecho Constitucional" y contador inferior derecho "22 / 40 caracteres".
   - **Sección 2 (Color y Vista Previa):** Header "Color identificador" con badge "Formato RGB". Fila con muestra cuadrada de color azul (#2563EB), input monoespaciado "rgb(37, 99, 235)" y 6 círculos de color seleccionables (Azul activo con anillo, Verde, Morado, Marrón, Turquesa, Rojo).
   - Debajo, caja gris claro (#F8FAFC) con título "Vista previa en vivo" y la etiqueta renderizada como píldora azul (#2563EB) con texto blanco "Derecho Constitucional".


   ------------ Figma ----------

   \`\`\`text
Diseña una interfaz web desktop limpia y minimalista (1440x900px) en español para el SaaS "OpoBase", replicando la estética de su formulario estándar para \*\*editar una etiqueta\*\*:

1. \*\*Estilo y Colores:\*\*
- Fondo gris claro (#F8FAFC); tarjetas y topbar en blanco (#FFFFFF) con borde de 1px (#E2E8F0) y esquinas redondeadas (12px tarjetas, 8px inputs/botones).
- Acento primario azul (#2563EB). Tipografía Inter con títulos en #0F172A y textos secundarios en #64748B.

2. \*\*Topbar (64px alto):\*\*
- Izquierda: Breadcrumb "Mi espacio / Etiquetas /" en gris y "Editar etiqueta" en negrita oscuro.
- Derecha: Buscador redondeado "Buscar en OpoBase" con lupa y avatar circular azul claro (#DBEAFE) con iniciales "LM" (#1E40AF).

3. \*\*Encabezado de Página:\*\*
- Izquierda: Título H1 "Editar etiqueta" y subtítulo "Modifica el nombre o el color identificador de esta etiqueta en el temario."
- Derecha: Botón secundario blanco "Cancelar" y botón primario azul "Guardar cambios".

4. \*\*Tarjeta Principal del Formulario (con datos precargados):\*\*
- Contenedor blanco (padding 28px) dividido por un separador horizontal (#E2E8F0):
- \*\*Sección 1 (Nombre):\*\* Label "Nombre de la etiqueta" con badge gris "Obligatorio · Máx. 40 caracteres". Input de ancho completo con valor "Derecho Constitucional" y contador inferior derecho "22 / 40 caracteres".
- \*\*Sección 2 (Color y Vista Previa):\*\* Header "Color identificador" con badge "Formato RGB". Fila con muestra cuadrada de color azul (#2563EB), input monoespaciado "rgb(37, 99, 235)" y 6 círculos de color seleccionables (Azul activo con anillo, Verde, Morado, Marrón, Turquesa, Rojo).
- Debajo, caja gris claro (#F8FAFC) con título "Vista previa en vivo" y la etiqueta renderizada como píldora azul (#2563EB) con texto blanco "Derecho Constitucional".

\`\`\`


Creé <figma-node-link node-id="62:2" file-key="vKkPW2yw1AcIAnuFMzR2H9">OpoBase · Editar etiqueta</figma-node-link>, una pantalla desktop editable de **1440 × 900 px** que conserva el estilo del formulario de OpoBase.

El formulario muestra **«Derecho Constitucional»** precargado, el contador **22 / 40 caracteres** y una paleta de seis colores con el azul `#2563EB` seleccionado. La vista previa muestra ese estado inicial; no es interactiva.