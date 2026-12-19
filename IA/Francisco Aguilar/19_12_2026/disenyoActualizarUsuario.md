Comportate como un diseñador y programador experto y crea un prompt para Figma Ai donde se proponga un diseño para un formulario de actualizar el usuario. Como resultado entregame el prompt con menos de 2000 caracteres

Diseña una pantalla desktop (1440x900px) en español para la aplicación SaaS "OpoBase" siguiendo exactamente la estética visual, paleta de colores, tipografía, espaciado y estructura de layout actual del sistema, adaptada específicamente para la edición de un usuario existente:

1. **Barra superior (Topbar):**
   - Breadcrumb a la izquierda: "Mi espacio / Usuarios / Editar usuario" (con "Editar usuario" en negrita).
   - A la derecha: buscador redondeado "Buscar en OpoBase" y avatar circular con iniciales "LM".

2. **Encabezado de página:**
   - A la izquierda: título H1 "Editar usuario" y subtítulo "Actualiza los datos personales, el rol o el estado de la cuenta."
   - A la derecha: botón secundario "Cancelar" y botón primario azul "Guardar cambios".

3. **Tarjeta principal del formulario (con datos precargados):**
   - Contenedor blanco único dividido en dos secciones por un separador horizontal sutil:
   - **Sección 1 (Identidad y contacto):**
     - Fila superior con avatar circular precargado ("LM" en azul suave) y dos columnas:
       - Input "Nombre completo" (obligatorio), valor: "Laura Martínez".
       - Input "Correo electrónico" (obligatorio), valor: "laura.martinez@opobase.es".
   - **Sección 2 (Configuración de cuenta):**
     - Rejilla de 3 columnas:
       - Input "Convocatoria / Especialidad" con valor: "Policía Nacional 2026".
       - Selector desplegable "Rol" con opción activa: "Tutor" (badge morado suave "Tutor").
       - Selector tipo toggle o desplegable "Estado de la cuenta" con valor activo: "Activo" (punto/badge verde).
     - Nota informativa sutil al pie: "El cambio de contraseña se gestiona de forma independiente desde la sección de seguridad del perfil."



-------- Figma -----------

Creé <figma-node-link node-id="141:2" file-key="vKkPW2yw1AcIAnuFMzR2H9">OpoBase · Editar usuario</figma-node-link>, una pantalla de escritorio de **1440 × 900 px** que conserva la navegación, la paleta, la tipografía y el espaciado de la vista de Usuarios, sin modificar la original.

El formulario está precargado con los datos de **Laura Martínez** y reúne «Identidad y contacto» y «Configuración de cuenta» en una sola tarjeta. El rol **Tutor** aparece en morado y el estado **Activo** lleva un punto verde. Dejé «Cancelar» y «Guardar cambios» en el encabezado, y la nota sobre la contraseña al pie del formulario.