----------- Gemini --------------

Comportate como un diseñador y programador experto y crea un prompt para Figma Ai donde se proponga un diseño para un formulario de creación de una etiqueta que contenga los atributos de nombre y color, siguiendo el formato de la imagen que te comparto. Como resultado entregame el prompt

```text
Diseña una interfaz web desktop limpia y minimalista (1440x900px) en español para una plataforma SaaS de oposiciones llamada "OpoBase", replicando exactamente la arquitectura visual, paleta de colores, tipografía y espaciado de una pantalla de creación estándar de la aplicación:

1. **Estética y Paleta de Colores:**
   - Fondo general gris muy claro (#F8FAFC / #F9FAFB).
   - Superficies de tarjetas y barra superior en blanco puro (#FFFFFF) con bordes finos de 1px en gris claro (#E2E8F0) y esquinas redondeadas (12px en tarjetas principales, 8px en inputs y botones).
   - Color primario: azul vibrante (#2563EB) con texto blanco para acciones principales.
   - Tipografía sans-serif moderna (Inter o sistema), jerarquía clara con títulos en gris oscuro casi negro (#0F172A) y textos secundarios en gris medio (#64748B).

2. **Barra de Navegación Superior (Topbar):**
   - Altura de 64px, fondo blanco con borde inferior sutil.
   - A la izquierda: Breadcrumb con enlaces en gris claro ("Mi espacio / Etiquetas /") y página activa en negrita oscuro ("Nueva etiqueta").
   - A la derecha: Barra de búsqueda redondeada con icono de lupa y placeholder "Buscar en OpoBase", seguida de un avatar circular azul claro con iniciales "LM" en azul oscuro.

3. **Encabezado de Página (Page Header):**
   - Alineado al ancho del contenedor principal.
   - A la izquierda: Título H1 grande en negrita "Nueva etiqueta" y subtítulo descriptivo debajo: "Crea una etiqueta con un color identificador para clasificar las preguntas del temario."
   - A la derecha: Dos botones alineados horizontalmente: botón secundario blanco con borde gris "Cancelar" y botón primario azul sólido "Guardar etiqueta".

4. **Tarjeta Principal del Formulario:**
   - Contenedor blanco único con borde sutil y padding amplio (24px–32px) dividido en dos secciones separadas por una línea divisoria horizontal fina (#E2E8F0):
   - **Sección 1 (Datos básicos):**
     - Label en negrita pequeña: "Nombre de la etiqueta" acompañado de un badge gris suave redondeado: "Obligatorio · Máx. 40 caracteres".
     - Campo de texto (input) de ancho completo con borde gris claro, esquinas redondeadas y placeholder: "Ej. Derecho Constitucional, Psicotécnicos, Informática...".
     - Texto de ayuda sutil debajo a la derecha: "0 / 40 caracteres".
   - **Sección 2 (Identificador visual y vista previa):**
     - Cabecera de sección con el título en negrita "Color identificador" a la izquierda y una insignia gris suave "Formato RGB".
     - Fila horizontal organizada con:
       - Un selector de color interactivo (muestra cuadrada redondeada de color azul #2563EB con borde y selector nativo).
       - Un campo de texto en fuente monoespaciada de solo lectura o editable mostrando el valor convertido: "rgb(37, 99, 235)".
       - Una paleta rápida de 6 círculos de colores predefinidos seleccionables (Rojo, Azul, Verde, Amarillo, Morado, Naranja) con anillo de selección en el color activo.
     - Debajo, un recuadro sutil de vista previa en vivo ("Vista previa en el banco de preguntas") mostrando cómo se verá la etiqueta renderizada como una píldora (badge redondeado) con fondo azul #2563EB, texto blanco "Nueva etiqueta" y un punto indicador.

```

---

### Por qué funciona este prompt en Figma AI:

* **Fidelidad estructural:** Reconstruye exactamente el *layout* de la captura (`Topbar` con *breadcrumb* y buscador global $\rightarrow$ `Header` con título, subtítulo y botones de acción a la derecha $\rightarrow$ `Card` única dividida por un separador horizontal).


* **Alineación con tu modelo de datos:** Respeta las restricciones de tu entidad `Etiqueta` (nombre obligatorio de máximo 40 caracteres y color en formato `rgb(R, G, B)`), facilitando que el paso de Figma a tu componente Angular con Bootstrap 5 sea directo.


* **Escrito en español:** Garantiza que todos los textos, *placeholders* y etiquetas generados por Figma AI salgan directamente en español listo para presentar.


Debido al limite de texto de Figma, asegurate de que el prompt sea de menos de 2000 caracteres. En relacion a la estetica, con pedir que siga la estetica actual deberia ser suficiente.


```text
Diseña una pantalla desktop (1440x900px) en español para la aplicación SaaS "OpoBase" siguiendo exactamente la estética visual, paleta de colores, tipografía, espaciado y estructura de layout actual del sistema:

1. **Barra superior:**
   - Breadcrumb a la izquierda: "Mi espacio / Etiquetas / Nueva etiqueta" (con "Nueva etiqueta" en negrita).
   - A la derecha: buscador redondeado "Buscar en OpoBase" y avatar circular con iniciales "LM".

2. **Encabezado de página:**
   - A la izquierda: título H1 "Nueva etiqueta" y subtítulo "Crea una etiqueta con un color identificador para clasificar las preguntas."
   - A la derecha: botón secundario "Cancelar" y botón primario azul "Guardar etiqueta".

3. **Tarjeta principal del formulario:**
   - Contenedor blanco único dividido por un separador horizontal sutil:
   - **Sección 1 (Nombre):** Label "Nombre de la etiqueta" con badge gris "Obligatorio · Máx. 40 caracteres", input de texto ancho completo con placeholder "Ej. Derecho Constitucional, Psicotécnicos..." y contador "0 / 40 caracteres" abajo a la derecha.
   - **Sección 2 (Color):** Label "Color identificador" con badge gris "Formato RGB". Fila horizontal con: selector de color cuadrado redondeado en azul (#2563EB), campo monoespaciado mostrando "rgb(37, 99, 235)" y paleta rápida de 6 círculos de colores predefinidos. Debajo, un recuadro de vista previa en vivo mostrando la etiqueta renderizada como píldora redondeada azul con texto blanco "Nueva etiqueta".

```

*(Longitud total: **1.448 caracteres**, listo para pegar directamente en Figma AI).*


----------- Figma AI --------------

Diseña una pantalla desktop (1440x900px) en español para la aplicación SaaS "OpoBase" siguiendo exactamente la estética visual, paleta de colores, tipografía, espaciado y estructura de layout actual del sistema:

1. \*\*Barra superior:\*\*
- Breadcrumb a la izquierda: "Mi espacio / Etiquetas / Nueva etiqueta" (con "Nueva etiqueta" en negrita).
- A la derecha: buscador redondeado "Buscar en OpoBase" y avatar circular con iniciales "LM".

2. \*\*Encabezado de página:\*\*
- A la izquierda: título H1 "Nueva etiqueta" y subtítulo "Crea una etiqueta con un color identificador para clasificar las preguntas."
- A la derecha: botón secundario "Cancelar" y botón primario azul "Guardar etiqueta".

3. \*\*Tarjeta principal del formulario:\*\*
- Contenedor blanco único dividido por un separador horizontal sutil:
- \*\*Sección 1 (Nombre):\*\* Label "Nombre de la etiqueta" con badge gris "Obligatorio · Máx. 40 caracteres", input de texto ancho completo con placeholder "Ej. Derecho Constitucional, Psicotécnicos..." y contador "0 / 40 caracteres" abajo a la derecha.
- \*\*Sección 2 (Color):\*\* Label "Color identificador" con badge gris "Formato RGB". Fila horizontal con: selector de color cuadrado redondeado en azul (#2563EB), campo monoespaciado mostrando "rgb(37, 99, 235)" y paleta rápida de 6 círculos de colores predefinidos. Debajo, un recuadro de vista previa en vivo mostrando la etiqueta renderizada como píldora redondeada azul con texto blanco "Nueva etiqueta".


Creé <figma-node-link node-id="46:2" file-key="vKkPW2yw1AcIAnuFMzR2H9">OpoBase · Nueva etiqueta</figma-node-link>, una pantalla desktop editable de **1440 × 900 px** en español. Conservé la navegación, la tipografía y el espaciado del formulario existente de OpoBase.

La tarjeta reúne el campo de nombre con su contador de 40 caracteres, el selector RGB con seis colores predefinidos y la vista previa de la etiqueta en azul `#2563EB`. La vista previa muestra el estado inicial del diseño; no es interactiva.