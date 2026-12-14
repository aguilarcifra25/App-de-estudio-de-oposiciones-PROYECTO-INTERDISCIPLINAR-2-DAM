-------- 14 / 12 / 2026 - Gemini -------------------------------------------

Como puedo generar el instante para el mismo momoento en que se esta creando la entidad a la que pertenece. Devuelveme e resultado y el porque de la decisión 
@Column(nullable = false, updatable = false)
    private Instant fechaAlta;

Para generar automáticamente el `Instant` en el momento exacto en que se crea la entidad en JPA/Hibernate, la opción más limpia y recomendada es utilizar la anotación **`@CreationTimestamp`** de Hibernate (o bien **`@CreatedDate`** si ya usas Spring Data JPA Auditing).

### Opción 1: `@CreationTimestamp` (Recomendada por simplicidad)

```java
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.Column;
import java.time.Instant;

@CreationTimestamp
@Column(nullable = false, updatable = false)
private Instant fechaAlta;

```

**¿Por qué esta decisión?**

* **Cero configuración extra:** No requiere configurar clases de auditoría ni *listeners* en la entidad; funciona de forma nativa con Hibernate.
* **Precisión y consistencia:** Hibernate asigna automáticamente `Instant.now()` justo antes de ejecutar la sentencia SQL `INSERT`, asegurando que el valor refleje el instante real de persistencia en la base de datos.
* **Protección de datos:** Combinado con `updatable = false` y `nullable = false`, garantizas a nivel de esquema y de ORM que la fecha nunca sea nula y no pueda sobrescribirse en futuras actualizaciones (`UPDATE`).

---

### Opción 2: `@CreatedDate` (Si ya usas Spring Data JPA Auditing)

Si tu proyecto ya tiene configurada la auditoría de Spring (`@EnableJpaAuditing` y `@EntityListeners(AuditingEntityListener.class)`), es preferible usar el estándar de Spring para mantener consistencia con otros campos como `@LastModifiedDate` o `@CreatedBy`:

```java
import org.springframework.data.annotation.CreatedDate;
import jakarta.persistence.Column;
import java.time.Instant;

@CreatedDate
@Column(nullable = false, updatable = false)
private Instant fechaAlta;

```

**¿Por qué elegir una sobre otra?**

* Usa **`@CreationTimestamp`** si solo necesitas registrar la fecha de creación y quieres evitar código repetitivo (*boilerplate*) en tus entidades.
* Usa **`@CreatedDate`** si buscas desacoplarte de Hibernate (manteniendo código agnóstico al proveedor JPA) o si ya auditas quién crea y modifica los registros.


He utilizado @CreationTimestamp, pero no detecta la dependencia. Indique de forma clara las solución y los pasos a seguir para llegar a ella


El error ocurre porque **`@CreationTimestamp` es una anotación propia de Hibernate** (no del estándar JPA puro). Si tu proyecto solo tiene `jakarta.persistence-api` o un módulo de modelo separado sin acceso directo a `hibernate-core`, el compilador no encontrará la clase.

Las dos soluciones posibles para resolverlo son:

### Solución 1: Añadir la dependencia de Hibernate (Si quieres seguir usando `@CreationTimestamp`)

Si trabajas con **Spring Boot**, lo más habitual es que te falte el *starter* de JPA o que estés editando un submódulo que no lo hereda.

1. **Abre el archivo de configuración de dependencias** de tu proyecto (`pom.xml` si usas Maven o `build.gradle` si usas Gradle).
2. **Añade el starter de Spring Data JPA** (que incluye `hibernate-core` automáticamente):
* **En Maven (`pom.xml`):**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

```


* **En Gradle (`build.gradle`):**
```groovy
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'

```




*(Nota: Si no usas Spring Boot, añade directamente `org.hibernate.orm:hibernate-core`).*
3. **Recarga las dependencias del proyecto:**
* **IntelliJ IDEA:** Haz clic en el icono de recargar Maven/Gradle (las flechas circulares en la esquina superior derecha) o pulsa `Ctrl + Shift + O` (Windows/Linux) / `Cmd + Shift + I` (Mac).
* **Eclipse / STS:** Clic derecho sobre el proyecto → *Maven* → *Update Project...* (o `Alt + F5`).


4. **Importa la clase en tu entidad** escribiendo exactamente este `import` en la parte superior del archivo Java:
```java
import org.hibernate.annotations.CreationTimestamp;

```


*Verificación:* La anotación `@CreationTimestamp` dejará de estar subrayada en rojo y el proyecto compilará sin errores.

---

### Solución 2: Usar el estándar JPA puro `@PrePersist` (Sin añadir dependencias)

Si tu módulo de entidades está diseñado para depender únicamente de `jakarta.persistence` (sin acoplarse a Hibernate) o no puedes modificar el `pom.xml`, utiliza el ciclo de vida nativo de JPA:

1. **Borra** `@CreationTimestamp` y su `import` de tu entidad.
2. **Añade un método con `@PrePersist**` dentro de la misma clase de la entidad:
```java
import jakarta.persistence.Column;
import jakarta.persistence.PrePersist;
import java.time.Instant;

// ... dentro de tu clase @Entity ...

@Column(nullable = false, updatable = false)
private Instant fechaAlta;

@PrePersist
protected void onCreate() {
    if (this.fechaAlta == null) {
        this.fechaAlta = Instant.now();
    }
}

```


*Verificación:* Al ejecutar `repository.save(entidad)` por primera vez, JPA invocará `onCreate()` antes del `INSERT` y guardará el instante actual sin necesitar librerías externas.



--------------------------------

User prompt: Comportate como un programador experto de SpringBoot. Sabiendo que tenemos dos entidades Usuario y Etiqueta con repositorios que extienden a JpaRepository, genera una clase dataseed con algunos datos de ejemplo. Estas son las clases:

Response: Parece que olvidaste pegar el código de las clases Usuario y Etiqueta al final de tu mensaje ("Estas son las clases:").
Para generar la clase DataSeed exacta (respetando sus atributos, constructores o @Builder, relaciones entre ambas y el uso de PasswordEncoder si tienes Spring Security configurado), pégamelas en tu siguiente respuesta y la creo al momento.

User prompt: package com.salesianos.dam.oposiciones.model; import jakarta.persistence.*; import jakarta.validation.constraints.Email; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size; import lombok.*; import org.hibernate.annotations.CreationTimestamp; import java.time.Instant; @Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor @Builder @Entity public class Usuario { @Id @GeneratedValue private Long id; @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede superar los 100 caracteres") @Column(nullable = false, length = 100) private String nombre; @NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") @Size(max = 150, message = "El email no puede superar los 150 caracteres") @Column(nullable = false, unique = true, length = 150) private String email; @ToString.Exclude @NotBlank(message = "La contraseña es obligatoria") @Column(nullable = false, length = 100) private String password; @Builder.Default @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private Rol rol = Rol.USER; @Builder.Default @Column(nullable = false) private boolean activo = true; @CreationTimestamp @Column(nullable = false, updatable = false) private Instant fechaAlta; @Override public final boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Usuario other)) return false; return id != null && id.equals(other.getId()); } @Override public final int hashCode() { return Usuario.class.hashCode(); } }

Response: Ya tenemos la clase Usuario, pero falta pegar el código de la clase Etiqueta para conocer sus atributos exactos (por ejemplo, si el campo del color que comentabas antes se llama colorRgb, si tiene nombre, descripción o relación @ManyToOne / @ManyToMany con Usuario).
Pégamela aquí y te devuelvo directamente la clase DataSeed completa con @Component y CommandLineRunner (o @PostConstruct), inyectando PasswordEncoder para cifrar las contraseñas de Usuario.

User prompt: package com.salesianos.dam.oposiciones.model; import jakarta.persistence.Column; import jakarta.persistence.Entity; import jakarta.persistence.GeneratedValue; import jakarta.persistence.Id; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Pattern; import jakarta.validation.constraints.Size; import lombok.*; @Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor @Builder @Entity public class Etiqueta { @Id @GeneratedValue private Long id; @NotBlank(message = "El nombre es obligatorio") @Size(max = 40, message = "El nombre no puede superar los 40 caracteres") @Column(nullable = false, length = 40, unique = true) private String nombre; @Column(length = 7) @Pattern( regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" + "\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$", message = "El formato debe ser rgb(R, G, B) con valores entre 0 y 255" ) private String color; }

Response: Aquí tienes la clase DataSeed lista para tu proyecto en com.salesianos.dam.oposiciones, utilizando CommandLineRunner e inyectando tus repositorios y PasswordEncoder (ya que tienes spring-boot-starter-security en el proyecto):
package com.salesianos.dam.oposiciones.config;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repository.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeed implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        cargarUsuarios();
        cargarEtiquetas();
    }

    private void cargarUsuarios() {
        if (usuarioRepository.count() == 0) {
            List<Usuario> usuarios = List.of(
                    Usuario.builder()
                            .nombre("Administrador")
                            .email("admin@salesianos.edu")
                            .password(passwordEncoder.encode("Admin1234!"))
                            .rol(Rol.ADMIN)
                            .activo(true)
                            .build(),
                    Usuario.builder()
                            .nombre("Carlos Pérez")
                            .email("carlos.perez@email.com")
                            .password(passwordEncoder.encode("User1234!"))
                            .rol(Rol.USER)
                            .activo(true)
                            .build(),
                    Usuario.builder()
                            .nombre("Laura Gómez")
                            .email("laura.gomez@email.com")
                            .password(passwordEncoder.encode("User1234!"))
                            .rol(Rol.USER)
                            .activo(false)
                            .build()
            );

            usuarioRepository.saveAll(usuarios);
        }
    }

    private void cargarEtiquetas() {
        if (etiquetaRepository.count() == 0) {
            List<Etiqueta> etiquetas = List.of(
                    Etiqueta.builder()
                            .nombre("Constitución")
                            .color("rgb(220, 53, 69)")
                            .build(),
                    Etiqueta.builder()
                            .nombre("Derecho Administrativo")
                            .color("rgb(13, 110, 253)")
                            .build(),
                    Etiqueta.builder()
                            .nombre("Informática Básica")
                            .color("rgb(25, 135, 84)")
                            .build(),
                    Etiqueta.builder()
                            .nombre("Psicotécnicos")
                            .color("rgb(255, 193, 7)")
                            .build()
            );

            etiquetaRepository.saveAll(etiquetas);
        }
    }
}


⚠️ Detalle importante detectado en tu entidad Etiqueta
Fíjate en la definición de color en Etiqueta:
@Column(length = 7)
@Pattern(regexp = "^rgb\\(...")
private String color;


Un valor válido como "rgb(220, 53, 69)" o "rgb(255, 255, 255)" ocupa entre 12 y 18 caracteres, por lo que length = 7 lanzará un error de truncado (Data truncation: Data too long for column 'color') en H2/PostgreSQL al guardar el DataSeed.
Cámbialo a @Column(length = 18) (o length = 20 para mayor margen) antes de arrancar la aplicación para que las inserciones funcionen sin problemas.
(Nota: Si aún no has configurado un @Bean de PasswordEncoder en tu clase de seguridad, avísame o elimina temporalmente passwordEncoder.encode(...) dejando el texto plano hasta que configures Spring Security).



------------ Figma AI -------------

Comportate como un diseñador experto y crea las vistas para una app web de ordenador para el estudio de oposiciones. Crea el estilo base, Layout, menú y módulos usuarios y etiquetas. Usa un estilo legible y que sea agradable a la vista

He creado las vistas de escritorio de OpoBase: <figma-node-link node-id="3:2" file-key="vKkPW2yw1AcIAnuFMzR2H9">OpoBase · Usuarios</figma-node-link> y <figma-node-link node-id="3:10" file-key="vKkPW2yw1AcIAnuFMzR2H9">OpoBase · Etiquetas</figma-node-link>.

Comparten una base visual clara, navegación lateral y barra superior. Incluyen tablas con búsqueda y filtros, indicadores y acciones para gestionar usuarios y etiquetas.

Toma el rol de un desarrollador experto en angular y genera la interfaz y servicio para la entidad usuario. Al hacerlo ten en cuenta la mejor decisión de diseño posible. Devuelve los archivos .ts y el porque de tu decision