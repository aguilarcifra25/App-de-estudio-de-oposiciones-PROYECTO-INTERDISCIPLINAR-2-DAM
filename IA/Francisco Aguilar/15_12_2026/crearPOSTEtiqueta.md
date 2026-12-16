Comportate como un desarrollador experto en Spring Boot y ayudame a crear la peticion POST de etiquetas, desde la creación de su controller, service y conexion con el repo. Asegurate de aplicar las validaciones ya existentes en su atributo, y de trabajar con DTOs para tratar solo con los datos mandatorios.

Doy por hecho que la entidad Etiqueta ya está fusionada desde la HU-00. Ajusta el paquete base (es.oposiciones) al de vuestro monorepo.

Estructura (carril A, carpeta etiquetas)
etiquetas/
├── EtiquetaController.java
├── EtiquetaService.java
├── EtiquetaRepository.java
├── EtiquetaMapper.java
└── dto/
    ├── EtiquetaCreateRequest.java
    └── EtiquetaResponse.java
Entidad (comprueba que coincide con la tuya)
java
@Entity
public class Etiqueta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(length = 7)
    private String color;

    // getters y setters
}
DTOs

Las validaciones del modelo (nombre obligatorio y máximo 40; color opcional con formato #RRGGBB) pasan al DTO de entrada. El id no se acepta del cliente.

java
public record EtiquetaCreateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "El nombre no puede superar 40 caracteres")
        String nombre,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                 message = "El color debe tener el formato #RRGGBB")
        String color   // opcional: @Pattern acepta null
) {}
java
public record EtiquetaResponse(Long id, String nombre, String color) {}
Repositorio
java
public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
Mapper

Es manual y sencillo, sin dependencias extra (si preferís MapStruct, es trivial cambiarlo).

java
@Component
public class EtiquetaMapper {

    public Etiqueta toEntity(EtiquetaCreateRequest request) {
        Etiqueta etiqueta = new Etiqueta();
        etiqueta.setNombre(request.nombre().trim());
        etiqueta.setColor(request.color());
        return etiqueta;
    }

    public EtiquetaResponse toResponse(Etiqueta etiqueta) {
        return new EtiquetaResponse(etiqueta.getId(), etiqueta.getNombre(), etiqueta.getColor());
    }
}
Servicio

La regla "nombre único sin distinguir mayúsculas" se comprueba aquí y devuelve 409. ResponseStatusException se renderiza como Problem Details si el carril B activa spring.mvc.problemdetails.enabled=true (o ya lo cubre su @RestControllerAdvice), así que no hace falta tocar su código.

java
@Service
@RequiredArgsConstructor   // Lombok; si no lo usáis, haced el constructor a mano
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final EtiquetaMapper mapper;

    @Transactional
    public EtiquetaResponse crear(EtiquetaCreateRequest request) {
        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una etiqueta con el nombre '" + nombre + "'");
        }

        Etiqueta guardada = etiquetaRepository.save(mapper.toEntity(request));
        return mapper.toResponse(guardada);
    }
}
Controller

Devuelve 201 Created con la cabecera Location, que es lo correcto para un POST.

java
@RestController
@RequestMapping("/etiquetas")
@RequiredArgsConstructor
public class EtiquetaController {

    private final EtiquetaService etiquetaService;

    @PostMapping
    // @PreAuthorize("hasRole('ADMIN')")  // activar con la HU-07 (+ @EnableMethodSecurity)
    public ResponseEntity<EtiquetaResponse> crear(@Valid @RequestBody EtiquetaCreateRequest request) {
        EtiquetaResponse creada = etiquetaService.crear(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }
}
Prueba del servicio (HU-08.4: nombre repetido)
java
@ExtendWith(MockitoExtension.class)
class EtiquetaServiceTest {

    @Mock EtiquetaRepository repository;
    @Spy  EtiquetaMapper mapper = new EtiquetaMapper();
    @InjectMocks EtiquetaService service;

    @Test
    void crear_nombreRepetido_lanza409() {
        when(repository.existsByNombreIgnoreCase("Derecho")).thenReturn(true);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(new EtiquetaCreateRequest("Derecho", "#FF0000")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void crear_datosValidos_devuelveDto() {
        when(repository.existsByNombreIgnoreCase("Derecho")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> {
            Etiqueta e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });

        var resp = service.crear(new EtiquetaCreateRequest(" Derecho ", "#FF0000"));

        assertEquals(1L, resp.id());
        assertEquals("Derecho", resp.nombre());
    }
}
Notas
Errores 400: si el nombre está vacío o el color es inválido, @Valid lanza MethodArgumentNotValidException. El manejador de errores del carril B (HU-00B) debería convertirlo en Problem Details. Si todavía no lo hace, el 400 saldrá con el formato por defecto de Spring.
Concurrencia: dos peticiones simultáneas con el mismo nombre podrían colarse entre el exists y el save. Para esta entrega es aceptable. Si queréis blindarlo, capturad DataIntegrityViolationException y devolved 409.
Unicidad en BD: @Column(unique = true) distingue mayúsculas, así que no cubre la regla "sin distinguir mayúsculas". Por eso la comprobación va en el servicio.
Seguridad: hasta que se fusione la HU-01, el endpoint queda abierto, como indica el plan.

Si me pasas tu entidad Etiqueta o el @RestControllerAdvice de B, lo ajusto a lo que ya tenéis.

donde deberia añadir el EtiquetaServiceTest

En el mismo paquete que EtiquetaService, pero dentro de src/test/java. Maven y Gradle usan esa carpeta por convención, y al reflejar el paquete la clase de test puede acceder a lo que sea package-private.

api/
└── src/
    ├── main/java/es/oposiciones/etiquetas/
    │   ├── EtiquetaController.java
    │   ├── EtiquetaService.java
    │   ├── EtiquetaRepository.java
    │   ├── EtiquetaMapper.java
    │   └── dto/
    └── test/java/es/oposiciones/etiquetas/
        └── EtiquetaServiceTest.java      <-- aquí

Si el paquete base de vuestro monorepo no es es.oposiciones, cambia esa parte y mantén la misma ruta que en main. La primera línea del fichero debe ser el mismo package que el del servicio (package es.oposiciones.etiquetas;).

Dependencias: no necesitas añadir nada si el pom.xml tiene spring-boot-starter-test, que ya trae JUnit 5, Mockito y AssertJ. Ejecuta los tests con ./mvnw test (o ./gradlew test).

Los imports que te harán falta en el test:

java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

Cuando hagáis la prueba del controlador (por ejemplo, para comprobar que un nombre vacío devuelve 400), iría en la misma carpeta como EtiquetaControllerTest.java.

No parece encpntrar etiqueta mapper ni etiquetacreaterequest

Lo más probable es que esas clases aún no existan en tu proyecto. Las propuse yo en la respuesta anterior y hay que crear cada una como fichero nuevo. Hay dos causas posibles.

1. No has creado los ficheros

Créalos en src/main/java/es/oposiciones/etiquetas/:

EtiquetaMapper.java (en la raíz del paquete etiquetas)
dto/EtiquetaCreateRequest.java (en el subpaquete dto)
dto/EtiquetaResponse.java

Cada fichero debe empezar con su package correspondiente:

java
// EtiquetaMapper.java
package es.oposiciones.etiquetas;
java
// EtiquetaCreateRequest.java y EtiquetaResponse.java
package es.oposiciones.etiquetas.dto;

Recuerda que un record va en un fichero .java con su mismo nombre. En IntelliJ: clic derecho en el paquete → New → Java Class → elige Record.

2. Faltan los imports (lo más común si ya existen)

EtiquetaMapper está en el mismo paquete que el servicio y el test, así que no necesita import. EtiquetaCreateRequest y EtiquetaResponse están en dto, y hay que importarlas explícitamente en el servicio, el controller, el mapper y el test:

java
import es.oposiciones.etiquetas.dto.EtiquetaCreateRequest;
import es.oposiciones.etiquetas.dto.EtiquetaResponse;

En IntelliJ puedes pulsar Alt+Enter sobre el nombre en rojo y elegir "Import class".

Si usas otro paquete base

Cambia es.oposiciones por el vuestro en todos los package e import. Si no coinciden con la ruta de carpetas, el compilador no encuentra las clases.

Si después de esto sigue fallando, pásame el árbol de carpetas de etiquetas/ y el mensaje de error exacto, y te digo dónde está el desajuste.

Existen, pero no dentro de Test

Entonces el problema es de imports: el test está en el mismo paquete que EtiquetaMapper, pero EtiquetaCreateRequest está en dto, y ahí hay que importarla.

Añade estos imports a EtiquetaServiceTest.java:

java
import es.oposiciones.etiquetas.dto.EtiquetaCreateRequest;
import es.oposiciones.etiquetas.dto.EtiquetaResponse;

Con eso debería resolver EtiquetaCreateRequest. Para EtiquetaMapper, comprueba lo siguiente:

El package de la primera línea del test debe ser exactamente el mismo que el del mapper (package es.oposiciones.etiquetas;). Si el test está en otro paquete, hay que importar el mapper con import es.oposiciones.etiquetas.EtiquetaMapper;.
Que el mapper esté en src/main/java, no en src/test/java. Si por error lo creaste en la carpeta de test, muévelo a main.
Que el módulo del test vea el código de main. Si IntelliJ sigue marcando rojo aunque todo esté bien, prueba File → Invalidate Caches / Restart, o recarga el proyecto Maven/Gradle (botón de recargar en la pestaña de Maven/Gradle).

Si el paquete base de vuestro proyecto no es es.oposiciones, sustitúyelo en los imports por el real. Puedes ver el correcto abriendo EtiquetaCreateRequest.java y mirando su primera línea.

Si persiste, pásame las primeras 15 líneas del test (con package e imports) y el package de EtiquetaMapper y EtiquetaCreateRequest, y lo localizo.

En estos imports solo el del dto esta fallando import com.salesianos.dam.oposiciones.controller.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;

Eso me da la pista: vuestro proyecto usa paquetes por capas (controller, dto...) y no la estructura por carpetas de dominio que yo supuse. Si el import del mapper compila y el del DTO no, la clase EtiquetaCreateRequest no está en com.salesianos.dam.oposiciones.dto, aunque la hayas creado.

Cómo encontrar su paquete real

Abre EtiquetaCreateRequest.java y mira la primera línea. Ese package ...; es el que debes usar en el import. Por ejemplo, si pone package com.salesianos.dam.oposiciones.dto.etiqueta;, el import será:
java
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaCreateRequest;
Otra forma rápida: en el test, escribe EtiquetaCreateRequest sin import y pulsa Alt+Enter → "Import class". IntelliJ te ofrecerá el paquete correcto.

Causas habituales de que no coincida

La carpeta y el package no coinciden. Si el fichero está en .../dto/etiqueta/ pero la primera línea dice package ...dto;, IntelliJ lo marca como error.
El fichero está en src/test/java y no en src/main/java.
El nombre del fichero no coincide con el del record (EtiquetaCreateRequest.java debe contener public record EtiquetaCreateRequest).
El record está declarado dentro de otra clase, así que habría que importarlo como Clase.EtiquetaCreateRequest.

Consistencia entre ficheros

Haz que el EtiquetaService, el EtiquetaController, el EtiquetaMapper y el test importen el DTO con el mismo paquete que acabes de confirmar. Si uno compila y otro no, alguno está importando una ruta distinta.

Una observación menor: el mapper está en controller, pero lo habitual sería un paquete mapper o service. No afecta al funcionamiento, así que puedes dejarlo o moverlo luego con F6 (Move) en IntelliJ, que actualiza los imports solo.

Si sigue fallando, pásame la primera línea de EtiquetaCreateRequest.java y su ruta de carpetas.

'crear(EtiquetaCreateRequest)' in 'com.salesianos.dam.oposiciones.service.EtiquetaService' cannot be applied to '(com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest)'
Unknown class: 'EtiquetaResponse'
'crear(EtiquetaCreateRequest)' in 'com.salesianos.dam.oposiciones.service.EtiquetaService' cannot be applied to '(com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest)'
Cannot resolve method 'id()'
Cannot resolve method 'nombre()'

El primer error indica que hay dos clases EtiquetaCreateRequest en paquetes distintos. El test pasa la de com.salesianos.dam.oposiciones.dto, pero EtiquetaService.crear(...) espera otra con el mismo nombre. El resto de errores vienen de que EtiquetaResponse no se resuelve.

1. Localiza los duplicados

Pulsa Ctrl+Shift+N (en Mac, Cmd+Shift+O), escribe EtiquetaCreateRequest y mira cuántos resultados salen y en qué paquetes. Lo mismo con EtiquetaResponse.

2. Deja una sola versión

Conserva la de com.salesianos.dam.oposiciones.dto y borra la otra. Si prefieres mover una en vez de borrarla, usa F6 (Move), que actualiza los imports solos.

3. Revisa los imports de EtiquetaService

Abre el servicio y comprueba que importa el DTO del mismo paquete que el test:

java
import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;

Haz lo mismo en el controller y en el mapper. Los cuatro ficheros y el test deben apuntar a las mismas clases.

4. Importa EtiquetaResponse en el test

Solo importaste el mapper y el request, y esta línea también hace falta:

java
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;

Si aun así sigue en rojo, la clase no existe en ese paquete. Búscala con Ctrl+Shift+N, y si no está, créala:

java
package com.salesianos.dam.oposiciones.dto;

public record EtiquetaResponse(Long id, String nombre, String color) {}

5. Los errores de id() y nombre()

Se resuelven solos al arreglar el import, pero hay una condición: id() y nombre() solo existen si EtiquetaResponse es un record. Si la creaste como clase normal, los métodos serán getId() y getNombre(). Lo más simple es convertirla en record como arriba.

Tras los cambios, recarga Maven/Gradle y ejecuta ./mvnw test. Si sigue fallando, pásame los imports de EtiquetaService y la lista de resultados de Ctrl+Shift+N.

los dos dto de etiqueta tienen package com.salesianos.dam.oposiciones.dto;

Si ambos DTO están en el mismo paquete, el error ya no es de paquetes. El mensaje dice que crear(...) espera un EtiquetaCreateRequest y recibe otro con el mismo nombre. Hay que averiguar de dónde sale el que usa el servicio.

1. Mira a qué clase apunta el servicio

Abre EtiquetaService, haz Ctrl+clic (Cmd+clic en Mac) sobre EtiquetaCreateRequest en la firma de crear(...) y mira a qué fichero te lleva.

Si te lleva a .../dto/EtiquetaCreateRequest.java, es la misma clase y el fallo es de caché del IDE (paso 4).
Si te lleva a otro sitio, ahí está el duplicado. Ese caso es el más probable.

2. Revisa los imports del servicio

Debe tener estas dos líneas:

java
import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;

Si el servicio no importa el DTO, Java busca primero en su propio paquete (...service). Si existe una clase con ese nombre allí, o un import de otro paquete, usará esa y no la de dto.

3. Busca duplicados fuera de dto

Pulsa Ctrl+Shift+N, activa "Include non-project items" y busca EtiquetaCreateRequest. Debe salir un solo resultado. Si aparece otro, por ejemplo en service o controller, o en src/test, bórralo.

4. Limpia la caché

Recarga Maven/Gradle, haz Build → Rebuild Project y, si sigue igual, File → Invalidate Caches / Restart.

5. El error de EtiquetaResponse en el test es aparte

Hasta ahora solo importaste el mapper y el request. Añade esto al test:

java
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;

Los errores de id() y nombre() desaparecen con ese import, siempre que EtiquetaResponse sea un record (como en mi propuesta). Si es una clase normal, los métodos serán getId() y getNombre().

Si después de esto sigue fallando, pégame los imports de EtiquetaService y el resultado de Ctrl+Shift+N para EtiquetaCreateRequest.