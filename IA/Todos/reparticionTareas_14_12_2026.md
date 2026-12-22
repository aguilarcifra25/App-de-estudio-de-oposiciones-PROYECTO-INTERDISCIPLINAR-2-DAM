-------- Claude -------------------------------------------

Guion del proyecto v1.0
.md

Toma el rol de un jefe  de proyecto y desarrolla el plan de trabajo de esta aplicación. Divide el trabajo en historias de usuario hu-xx separadas en 4 carriles, de forma que no se pisen entre ellos y si lo hacen sea lo menos posible. Divide el trabajo por días de aquí al martes de la semana que viene (22  de diciembre).  Entrega la disposición de trabajo en formato markdown.

Reviewing the request to build a work plan.

Voy a leer el guion del proyecto para montar el plan por carriles e historias de usuario hasta el 22 de diciembre.

He preparado el plan en Plan_de_trabajo_v1.0.md y he guardado una copia en el proyecto. Tiene 4 carriles (usuarios, preguntas, tests y realización), historias HU-01 a HU-23 más una base común (HU-00), y el reparto por días del 14 al 22.

Cada carril tiene sus propias carpetas y tablas, y cada historia va de Figma a las pruebas, porque el guion exige trabajo vertical.

Antes de repartirlo, confirma estos supuestos, porque el guion no los fija:

Sois 4 personas y empezáis desde cero.
Solo el ADMIN gestiona preguntas y tests.
Una pregunta puntúa solo si se marcan exactamente las respuestas correctas.
El fin de semana queda como colchón.

El plazo es muy justo. Lo más delicado es tener la base fusionada hoy y el login mañana. El plan incluye qué recortar si el viernes 18 no está cerrado lo obligatorio.

Plan de trabajo v1.0
Documento
·MD

cual es el carril mas facil

El carril B (banco de preguntas), aunque es una estimación y depende de lo que ya domine cada uno.

Es el que menos historias tiene: 5, y una es un extra recortable (HU-10, importar).
Es casi todo CRUD, sin seguridad ni lógica de corrección.
Su parte de la base (errores con Problem Details) es pequeña y está bien acotada.

Lo que más cuesta en B es el formulario dinámico de respuestas con FormArray (HU-07). Además, C necesita pronto tu listado de preguntas, así que no puedes retrasarte.

Los más exigentes son A, porque el login con JWT bloquea a todos, y D, por la corrección en el servidor y las realizaciones.

sortea entre A P y R los otros carriles

He sorteado al azar los carriles A, C y D, dando por hecho que tú te quedas el B:

Carril	Dominio	Le toca a
A	Usuarios y acceso	P
C	Tests y catálogo	R
D	Realización y resultados	A

Ojo, en la última fila la persona A lleva el carril D. Si el B no era para ti, dímelo y repito el sorteo.

Estan todos los carriles tocando todos los apartados (front y back)

En las historias sí: los cuatro carriles tienen endpoints en Spring Boot y pantallas en Angular, además de Figma y pruebas.

En la base y el cierre no del todo:

Carril	HU-00 (hoy)	Qué le falta ahí
A	Repositorio y Spring Security	Front
B	Errores en API y Angular	Nada
C	Entidades y perfiles	Front
D	Esqueleto Angular	Back

Tampoco todos tocan cada técnica concreta: JWT, roles y AuthGuard están casi solo en A. El guion pide que todos trabajen con todas las tecnologías, así que yo lo ajustaría así:

HU-00: cada carril crea sus propias entidades (hoy las hace todas C) y su módulo Angular con sus rutas. El modelo se sigue acordando entre todos.
Seguridad: A monta el login, y cada carril protege sus endpoints y aplica el AuthGuard a sus rutas.
Gráficos: no recortar HU-06, HU-11 ni HU-17 sin dar antes a esas personas otra tarea con la librería.

Si te parece bien, actualizo el plan con estos cambios.

asegurate de que todos los carriles tocan front y back, por ejemplo si alguien introduce una entidad gestionar sus endpoints y su pantalla

He actualizado el plan, también en el proyecto: ahora los cuatro carriles tocan front y back, incluido el primer día.

Entidades: cada carril crea las suyas, con sus endpoints y sus pantallas.
HU-00: cada carril tiene además una pieza común con parte en Spring Boot y parte en Angular.
Historias: cada tabla tiene ahora una columna "API" y otra "Pantalla web", para comprobarlo de un vistazo.
Etiquetas: no tenían gestión propia, así que he añadido la HU-24 en el carril C.

El carril C queda ahora como el más cargado, con 7 historias, aunque una es un extra (HU-16). El B sigue siendo el más ligero.

Plan de trabajo v1.0
Documento
·MD

te has asegurado de que los carriles no se pisen entre ellos en la medida de lo posible, y en caso de hacerlo indicar que hu es necesaria antes de hacer otra

No del todo. Al revisarlo veo que la HU-13 (añadir preguntas a un test, día 16) necesita el listado de la HU-08, que estaba para el día 17. Lo corrijo y marco las dependencias de cada historia.

Ahora sí: cada historia tiene una columna "Antes necesita", con las de otros carriles en negrita, y el lunes las entidades se fusionan en orden (usuarios y preguntas, después tests y al final realizaciones).

No se pueden eliminar todos los cruces. Estos son los que hay que vigilar:

Primero	Después	Cuándo
HU-01 (A, login)	Todo lo que requiere usuario	Desde el martes 15
HU-08 (B, listado de preguntas)	HU-13 (C)	Jueves 17, B antes de las 14:00
HU-13 (C)	HU-09 (B)	Jueves 17 y viernes 18
HU-19 (D, corrección)	HU-06, HU-11 y HU-17 (gráficos)	Jueves 17 y lunes 21

Para corregir el orden, en el carril C he intercambiado dos historias: la HU-14 pasa al miércoles 16 y la HU-13 al jueves 17.

Plan de trabajo v1.0
Documento
·MD

Ahora que las hu están resueltas, añadele a cada una tareas para gestionar un kanban

He añadido las tareas en la sección 9 del plan, actualizado también en el proyecto.

Tareas: cada historia tiene Figma, API, web, pruebas y PR, con un identificador propio (por ejemplo, HU-07.2) y una casilla para marcar.
HU-00: está dividida por carril (HU-00A a HU-00D), y la de A incluye montar el tablero.
Tablero: las columnas son Pendiente, Listo, En curso, En revisión y Hecho, con sus límites de WIP. Una historia pasa a "Listo" cuando lo que necesita está fusionado o hay datos de prueba.

Para montarlo en GitHub Projects, crea una issue por historia y pega sus casillas en la descripción.

Plan de trabajo v1.0
Documento
·MD

Toma el rol de experto en modelo de datos y especifica las entidades, sus atributos y relaciones con otras tablas. Ten en cuenta que cada letra del crud de una entidad debe ser una historia de usuario.

Voy a definir el modelo de datos. Como cada operación CRUD pasa a ser una historia, también tengo que rehacer las historias, el calendario y las tareas del plan para que coincidan.

He definido el modelo en Modelo_de_datos_v1.0.md, con diagrama, atributos, relaciones y reglas de negocio. Son 8 entidades: Usuario, Etiqueta, Pregunta, Respuesta, Test, PreguntaTest, Realizacion y RespuestaUsuario.

He rehecho también el plan para que cada operación CRUD sea una historia:

Historias: ahora son 42 (32 de CRUD y 10 de acceso, gráficos y extras), con sus tareas y dependencias.
Numeración: ha cambiado, así que usa la nueva si ya habías creado alguna issue.
Carriles: Etiqueta pasa de C a A. Quedan 12 historias en A y 10 en B, C y D.
Tablas intermedias: test_etiqueta y respuesta_usuario_opcion no tienen atributos propios, así que no las trato como entidades ni tienen historias CRUD.

El plazo queda aún más ajustado, sobre todo el martes 15 para A, con el login y otras tres historias. Si no llega, las dos de etiquetas (HU-08 y HU-09) deben ir antes que el registro, porque C las necesita ese mismo día.

Modelo de datos v1.0
Documento
·MD
Plan de trabajo v1.0
Documento
·MD

indica en cada hu si es de spring o de angular

He marcado el plan y lo he actualizado en el proyecto. Ninguna historia es solo de Spring o solo de Angular: todas llevan las dos partes, porque el guion pide que cada persona trabaje la funcionalidad completa.

Tablas de historias: las columnas se llaman ahora "Spring (API)" y "Angular (pantalla)".
Tareas: las de código van marcadas como [Spring] y [Angular]. Figma, pruebas y PR son comunes.
Títulos: cada historia indica "Spring + Angular".

Si queréis ver el reparto en el tablero, poned las etiquetas spring y angular a las tareas. No las pongáis a las historias, porque todas llevarían ambas.

Plan de trabajo v1.0
Documento
·MD
Plan de trabajo v1.0
Documento
·MD

ordena los carriles por dificultad. dales una puntuacion de 0 a 10

De más difícil a más fácil, según el plan actual. Es una estimación mía y cambia según lo que domine cada uno.

Puesto	Carril	Dificultad	Por qué	Le tocó a
1	A (usuarios, acceso y etiquetas)	9/10	JWT, roles y seguridad. Tiene más historias (12) y el login bloquea a los demás	P
2	D (realización y resultados)	8/10	Corrección en el servidor, estados del examen y control de que cada uno vea solo lo suyo	A (persona)
3	C (tests y catálogo)	7/10	Relaciones entre tablas, filtros, puntuaciones y reglas de borrado. Depende de A y B	R
4	B (banco de preguntas)	5/10	Casi todo CRUD. Lo más delicado es el FormArray y mantener siempre una respuesta correcta	Tú

Las etiquetas de A son muy sencillas, pero no compensan el peso de la seguridad. Si P no domina Spring Security, conviene que alguien le ayude entre hoy y mañana con la HU-01.