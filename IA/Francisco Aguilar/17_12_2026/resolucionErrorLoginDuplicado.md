Comportate como un desarrollador experto en Spring Boot y ayudame a solucionar este error que me aparece en el loginController de la app. Como resultado devuelve la explicacion paso a paso.

Duplicate class: 'LoginController'

El error Duplicate class: 'LoginController' en Java y Spring Boot es un error de compilación que indica que existen dos definiciones de la misma clase (LoginController) dentro del mismo paquete en tu proyecto (por ejemplo, com.salesianos.dam.oposiciones.controller).

Sigue estos pasos para localizar y solucionar el problema:

1. Busca archivos duplicados o mal nombrados
El motivo más habitual es haber creado o copiado un archivo por error (por ejemplo, al hacer copy-paste de otro controlador o de una clase de prueba).

Usa la búsqueda global de tu IDE (Ctrl + Shift + F en IntelliJ/VS Code o Ctrl + H en Eclipse) y busca exactamente: class LoginController.

Revisa si tienes:

Dos archivos LoginController.java en el mismo paquete.

Un archivo con otro nombre (ej. AuthController.java o LoginController2.java) que en su interior sigue diciendo public class LoginController.

Un archivo duplicado en la carpeta src/test/java con el mismo paquete y nombre de clase.

2. Revisa la declaración package
Si realmente necesitas tener dos clases llamadas LoginController (aunque no es recomendable en la misma app), no pueden compartir el mismo package. Asegúrate de que la primera línea (package ...;) de cada archivo coincide con su carpeta y que no hay dos clases iguales apuntando al mismo paquete.

3. Elimina o renombra la clase duplicada
Si es una copia accidental: Elimina el archivo sobrante y quédate solo con la versión correcta de LoginController.

Si es un controlador distinto: Cambia tanto el nombre de la clase (public class NuevoNombreController) como el nombre del archivo .java para que coincidan.

4. Limpia y recompila el proyecto (¡Clave si el error persiste!)
A veces, tras borrar o renombrar un archivo, el IDE o Maven mantienen archivos .class antiguos en caché en la carpeta target/.

En la terminal de tu proyecto, ejecuta:

Bash
mvn clean compile
Si usas IntelliJ IDEA y sigue marcándolo en rojo:

Ve a File → Invalidate Caches... → marca la casilla y pulsa Invalidate and Restart.

O haz clic en el botón Reload All Maven Projects en la pestaña lateral de Maven.

5. Verifica que no hay conflicto de beans en Spring Boot
Si en el futuro decides tener dos clases distintas para el login en paquetes diferentes, recuerda que Spring Boot igualmente lanzará un error al arrancar (ConflictingBeanDefinitionException) porque ambos tendrán el mismo nombre de bean por defecto (loginController). Si eso ocurre, o bien renombra una clase, o especifica un nombre único en la anotación: @RestController("miOtroLoginController").

Aparecen dos al buscar, pero tienen el mismo package y contenido

Si al buscar aparecen dos archivos con el mismo package y exactamente el mismo contenido, es casi seguro que uno es un archivo duplicado accidental (o una copia en otra carpeta raíz de fuentes).

Haz lo siguiente para identificar cuál es el que sobra y eliminarlo sin riesgo:

1. Comprueba la ruta exacta de cada archivo
En la ventana de resultados de búsqueda (Ctrl + Shift + F), mira la ruta completa que aparece al lado o encima de cada resultado:

Caso A (el más común): Uno está en src/main/java/.../LoginController.java y el otro en otra carpeta dentro de src/main/java/... (por ejemplo, una carpeta controller mal ubicada, o un nombre de archivo distinto como LoginController 2.java o AuthController.java).

Caso B: Uno está en src/main/java/... y el otro está en src/test/java/....

Caso C: Uno está dentro de una carpeta compilada (target/classes/... o target/generated-sources/...). En este caso, no es un archivo fuente duplicado, sino caché antigua.

2. Elimina el archivo incorrecto
Si ambos están en src/main/java (o uno en main y otro en test):

Quédate únicamente con el que está en la ruta estándar src/main/java/com/salesianos/dam/oposiciones/controller/LoginController.java (o la carpeta donde guardes el resto de tus controladores, como EtiquetaController).

Haz clic derecho en el otro archivo → Delete / Eliminar.

Verificación: Al volver a buscar class LoginController, solo debe aparecer 1 resultado en src/main/java.

3. Limpia la caché y recompila
Si uno de los dos estaba en target/ o si tras borrarlo el error sigue en rojo en el editor:

Abre la terminal del proyecto y ejecuta:

Bash
mvn clean compile
Si usas IntelliJ IDEA y sigue marcando el error, ve a File → Invalidate Caches... → Invalidate and Restart.

Verificación: La compilación terminará con BUILD SUCCESS y el subrayado rojo en LoginController desaparecerá.

Es exactamente la misma ruta

Si al buscar aparecen dos entradas con exactamente la misma ruta, en el sistema de archivos real no pueden existir dos archivos idénticos en la misma carpeta (el sistema operativo no lo permite). Lo que ocurre casi con total seguridad es un fallo de indexación o caché del IDE (muy común en IntelliJ IDEA) o una diferencia de mayúsculas/minúsculas en el nombre del archivo o de la carpeta en Windows.

Sigue estos pasos en orden para resolverlo:

1
Reconstruye los índices del IDE (Caché corrupta)
IntelliJ IDEA
Ve al menú superior File → Invalidate Caches..., marca la casilla Clear file system cache and Local History y pulsa Invalidate and Restart.
Verificación: Al reiniciarse el IDE y terminar de indexar la barra inferior, busca de nuevo class LoginController (Ctrl + Shift + F); debería aparecer un único resultado.

2
Comprueba el nombre real en el Explorador de Windows
Por si hay conflicto de mayúsculas
Haz clic derecho sobre tu archivo LoginController.java en el panel del proyecto → Open In → Explorer (o Mostrar en el explorador). Revisa si existe otro archivo llamado igual pero con distinta capitalización (por ejemplo, loginController.java y LoginController.java) o un archivo oculto/temporal.
Verificación: En la carpeta de Windows solo debe existir un único archivo LoginController.java.

3
Limpia y recompila con Maven Wrapper
Terminal del proyecto
Abre la terminal en la raíz del proyecto (donde está el pom.xml y mvnw.cmd) y ejecuta ./mvnw clean compile (en Windows PowerShell) o mvnw.cmd clean compile (en CMD). Esto borra por completo la carpeta target/ y recompila las clases desde cero.
Verificación: La terminal debe terminar con el mensaje BUILD SUCCESS y el error Duplicate class desaparecerá por completo.