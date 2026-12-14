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

----------- Gemini --------------

Conversación con Gemini

Comportate como un programador experto en spring boot y crea las siguientes entidades:


Pregunta (carril B)

Atributo

Tipo

Restricciones

id

Long

PK

enunciado

String(1000)

Obligatorio

explicacion

String(2000)

Opcional, se muestra al revisar

activa

boolean

true por defecto

fechaCreacion

Instant

Automática

creador_id

Usuario

FK, obligatorio


Respuesta (carril B)

Atributo

Tipo

Restricciones

id

Long

PK

texto

String(500)

Obligatorio

correcta

boolean

Obligatorio

activa

boolean

true por defecto

pregunta_id

Pregunta

FK, obligatorio

Aquí tienes la implementación de las entidades Pregunta y Respuesta siguiendo exactamente el estilo, convenciones, paquete (com.salesianos.dam.oposiciones.model), validaciones de Jakarta y anotaciones de Lombok/Hibernate de tu proyecto
:
1. Entidad Pregunta
Java

package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Pregunta {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El enunciado es obligatorio")
    @Size(max = 1000, message = "El enunciado no puede superar los 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String enunciado;

    @Size(max = 2000, message = "La explicación no puede superar los 2000 caracteres")
    @Column(length = 2000)
    private String explicacion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activa = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaCreacion;

    @NotNull(message = "El creador de la pregunta es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creador_id", nullable = false)
    @ToString.Exclude
    private Usuario creador;

    @Builder.Default
    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Respuesta> respuestas = new ArrayList<>();

    // Helpers bidireccionales para mantener sincronizada la relación en memoria
    public void addRespuesta(Respuesta respuesta) {
        respuestas.add(respuesta);
        respuesta.setPregunta(this);
    }

    public void removeRespuesta(Respuesta respuesta) {
        respuestas.remove(respuesta);
        respuesta.setPregunta(null);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pregunta other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Pregunta.class.hashCode();
    }
}

2. Entidad Respuesta
Java

package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Respuesta {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El texto de la respuesta es obligatorio")
    @Size(max = 500, message = "El texto de la respuesta no puede superar los 500 caracteres")
    @Column(nullable = false, length = 500)
    private String texto;

    @Column(nullable = false)
    private boolean correcta;

    @Builder.Default
    @Column(nullable = false)
    private boolean activa = true;

    @NotNull(message = "La pregunta asociada es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id", nullable = false)
    @ToString.Exclude
    private Pregunta pregunta;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Respuesta other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Respuesta.class.hashCode();
    }
}

Decisiones técnicas clave aplicadas

    Consistencia con Usuario: Se mantiene el patrón de equals y hashCode seguro para proxies de Hibernate, @Builder.Default para los booleanos inicializados a true, y @CreationTimestamp con updatable = false para fechaCreacion
    .

    Rendimiento y seguridad con Lombok: Todas las relaciones (creador, pregunta y respuestas) llevan FetchType.LAZY para evitar consultas innecesarias (problema N+1) y @ToString.Exclude para prevenir bucles infinitos (StackOverflowError) o excepciones LazyInitializationException al imprimir objetos.

    Relación bidireccional con helpers: Aunque la clave foránea pregunta_id reside en Respuesta, incluir la lista respuestas en Pregunta con CascadeType.ALL, orphanRemoval = true y los métodos addRespuesta / removeRespuesta te permitirá guardar una pregunta junto con todas sus opciones en una sola llamada a preguntaRepository.save(pregunta).

Toma el rol de un desarrollador experto en angular y genera la interfaz y servicio para la entidad usuario. Al hacerlo ten en cuenta la mejor decisión de diseño posible. Devuelve los archivos .ts y el porque de tu decision

Para modelar la entidad Usuario de tu backend en Angular (asumiendo Angular moderno 17/18/19+ con inyección mediante inject() y programación reactiva con RxJS), la mejor arquitectura consiste en separar los contratos de lectura, creación y actualización mediante interfaces de TypeScript y encapsular el acceso HTTP en un servicio singleton fuertemente tipado.
1. Modelo e Interfaces (usuario.model.ts)
TypeScript

export type RolUsuario = 'USER' | 'ADMIN';

/**
 * Representa la entidad Usuario recibida desde la API (DTO de respuesta).
 * Nota: Nunca se expone el campo password desde el backend por seguridad.
 */
export interface Usuario {
  id: number;
  nombre: string;
  email: string;
  rol: RolUsuario;
  activo: boolean;
  fechaAlta: string; // Serialización ISO-8601 de java.time.Instant
}

/**
 * Payload para el registro o creación de un nuevo Usuario.
 */
export interface UsuarioCreateRequest {
  nombre: string;
  email: string;
  password: string;
  rol?: RolUsuario;
  activo?: boolean;
}

/**
 * Payload para la actualización parcial o total de un Usuario existente.
 * La contraseña suele gestionarse en un endpoint dedicado o ser opcional.
 */
export interface UsuarioUpdateRequest {
  nombre?: string;
  email?: string;
  rol?: RolUsuario;
  activo?: boolean;
}

2. Servicio HTTP (usuario.service.ts)
TypeScript

import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Usuario,
  UsuarioCreateRequest,
  UsuarioUpdateRequest,
} from '../models/usuario.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/usuarios`;

  /**
   * Obtiene el listado completo de usuarios (con soporte opcional para filtros).
   */
  getAll(soloActivos?: boolean): Observable<Usuario[]> {
    let params = new HttpParams();
    if (soloActivos !== undefined) {
      params = params.set('activo', soloActivos);
    }
    return this.http.get<Usuario[]>(this.apiUrl, { params });
  }

  /**
   * Obtiene un usuario por su identificador único.
   */
  getById(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.apiUrl}/${id}`);
  }

  /**
   * Crea un nuevo usuario en el sistema.
   */
  create(payload: UsuarioCreateRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.apiUrl, payload);
  }

  /**
   * Actualiza los datos de un usuario existente.
   */
  update(id: number, payload: UsuarioUpdateRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.apiUrl}/${id}`, payload);
  }

  /**
   * Realiza un borrado lógico (desactivación) o físico según la política de la API.
   */
  toggleActivo(id: number, activo: boolean): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.apiUrl}/${id}/estado`, { activo });
  }

  /**
   * Elimina un usuario por su ID.
   */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

¿Por qué estas decisiones de diseño?

    interface en lugar de class: En Angular, los datos que viajan por JSON desde Spring Boot son objetos planos de JavaScript. Usar interface evita el overhead de instanciación en tiempo de ejecución (no añade código al bundle compilado) y garantiza comprobación estática de tipos en tiempo de compilación.

    Segregación de contratos (DTOs en Frontend): Aunque tu entidad Java Usuario tiene los campos id, password y fechaAlta
    , el frontend nunca recibe password en un GET, ni envía id o fechaAlta en un POST. Separar Usuario, UsuarioCreateRequest y UsuarioUpdateRequest impide errores de tipo al construir formularios reactivos.

    Tipado estricto con Union Types (RolUsuario): En lugar de dejar rol: string, definir 'USER' | 'ADMIN' (reflejando EnumType.STRING de tu entidad) proporciona autocompletado en el IDE y evita errores tipográficos al comprobar permisos en plantillas o guards
    .

    Instant mapeado a string: Jackson serializa java.time.Instant como una cadena ISO-8601 (ej. "2026-12-14T18:09:00Z"). Mantenerlo como string en la interfaz permite pasarlo directamente al DatePipe de Angular ({{ usuario.fechaAlta | date:'short' }}) sin necesidad de transformaciones intermedias en cada petición.

    Inyección moderna con inject() y providedIn: 'root': Utilizar la función inject() con propiedades readonly mejora la inferencia de tipos y facilita las pruebas unitarias. providedIn: 'root' asegura que el servicio sea tree-shakeable (si no se usa, no entra en el bundle final) y mantiene una única instancia en toda la aplicación.

A la hora de trabajar con una interfaz se usarán archivos .ts, no archivos model.ts. Sabiendolo corrige los archivos generados

Para adaptarlo a esa convención (que sigue la guía de estilo oficial de Angular moderna, evitando sufijos como .model.ts y utilizando directamente el nombre del recurso en usuario.ts), solo hay que renombrar el archivo de las interfaces y actualizar la ruta de importación en el servicio.
1. Interfaz (usuario.ts)
TypeScript

export type RolUsuario = 'USER' | 'ADMIN';

/**
 * Representa la entidad Usuario recibida desde la API (DTO de respuesta).
 */
export interface Usuario {
  id: number;
  nombre: string;
  email: string;
  rol: RolUsuario;
  activo: boolean;
  fechaAlta: string; // Serialización ISO-8601 de java.time.Instant
}

/**
 * Payload para el registro o creación de un nuevo Usuario.
 */
export interface UsuarioCreateRequest {
  nombre: string;
  email: string;
  password: string;
  rol?: RolUsuario;
  activo?: boolean;
}

/**
 * Payload para la actualización parcial o total de un Usuario existente.
 */
export interface UsuarioUpdateRequest {
  nombre?: string;
  email?: string;
  rol?: RolUsuario;
  activo?: boolean;
}

2. Servicio HTTP (usuario.service.ts)
TypeScript

import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Usuario,
  UsuarioCreateRequest,
  UsuarioUpdateRequest,
} from '../interfaces/usuario';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/usuarios`;

  getAll(soloActivos?: boolean): Observable<Usuario[]> {
    let params = new HttpParams();
    if (soloActivos !== undefined) {
      params = params.set('activo', soloActivos);
    }
    return this.http.get<Usuario[]>(this.apiUrl, { params });
  }

  getById(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.apiUrl}/${id}`);
  }

  create(payload: UsuarioCreateRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.apiUrl, payload);
  }

  update(id: number, payload: UsuarioUpdateRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.apiUrl}/${id}`, payload);
  }

  toggleActivo(id: number, activo: boolean): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.apiUrl}/${id}/estado`, { activo });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

Cambios realizados

    Renombrado del archivo: usuario.model.ts pasa a llamarse usuario.ts (ubicado habitualmente en una carpeta interfaces/ o dentro de la carpeta feature usuarios/).

    Actualización del import en el servicio: La importación en usuario.service.ts ahora apunta directamente a '../interfaces/usuario' sin el sufijo .model.

Toma como base este environment de un proyecto anterior y adaptalo para un proyecto que utiliza spring boot

export const environment = {

tmdbBaseUrl: 'https://api.themoviedb.org/3',

tmdbImageBaseUrl: 'https://image.tmdb.org/t/p/w500',

tmdbApiKey: 'TU_API_KEY_DE_TMDB',

openWeatherApiKey: 'TU_API_KEY_DE_TMDB',

apiLaravel: 'http://localhost:8000'

};

Aquí tienes los archivos de entorno adaptados para tu proyecto de Spring Boot (oposiciones), reemplazando las variables de APIs externas (TMDB, OpenWeather y Laravel) por la configuración limpia de tu backend local y de producción.
1. Desarrollo (src/environments/environment.development.ts)

(En Angular 17+ este es el archivo que se usa por defecto al ejecutar ng serve):
TypeScript

export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080',
};

2. Producción (src/environments/environment.ts)

(Este es el archivo que reemplaza al anterior al compilar con ng build):
TypeScript

export const environment = {
  production: true,
  apiUrl: 'https://api.tudominio.com', // Cambiar por la URL donde despliegues tu Spring Boot
};

Detalles clave de la adaptación

    Puerto por defecto (8080): Se sustituye apiLaravel: 'http://localhost:8000' por apiUrl: 'http://localhost:8080', que es el puerto estándar donde arranca Tomcat en Spring Boot (a menos que hayas cambiado server.port en tu application.properties).

    Sin barra final (/): La URL base termina sin / para concatenar rutas limpiamente en tus servicios (por ejemplo: `${environment.apiUrl}/usuarios`). Si en tu backend usas un prefijo global como /api/v1, basta con cambiarlo a 'http://localhost:8080/api/v1'.

    Seguridad con JWT: Al igual que en el proyecto anterior no debes guardar secretos reales en el código del frontend, aquí tampoco se almacena la clave secreta de firma de jjwt (que vive exclusivamente en el backend de Spring Boot); el token JWT del usuario se gestionará dinámicamente en memoria o localStorage mediante un HttpInterceptor.

Sigue comportandote como un experto en angular y genera ahora la interfaz y servicio necesarios para la entidad etiqueta

Aquí tienes la implementación de la interfaz y el servicio para la entidad Etiqueta, siguiendo exactamente tus convenciones de archivos (etiqueta.ts sin el sufijo .model.ts) y la estructura de tu backend en Spring Boot (id, nombre y color en formato rgb(R, G, B)).
1. Interfaz (etiqueta.ts)
TypeScript

/**
 * Tipo plantilla literal de TypeScript para documentar y guiar
 * el formato esperado por el backend: rgb(R, G, B)
 */
export type ColorRgb = `rgb(${number}, ${number}, ${number})` | string;

/**
 * Representa la entidad Etiqueta recibida desde la API (DTO de respuesta).
 */
export interface Etiqueta {
  id: number;
  nombre: string;
  color?: ColorRgb | null; // Opcional según la definición de la columna en la entidad
}

/**
 * Payload para la creación de una nueva Etiqueta.
 */
export interface EtiquetaCreateRequest {
  nombre: string;
  color?: ColorRgb | null;
}

/**
 * Payload para la actualización de una Etiqueta existente.
 */
export interface EtiquetaUpdateRequest {
  nombre?: string;
  color?: ColorRgb | null;
}

2. Servicio HTTP (etiqueta.service.ts)
TypeScript

import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Etiqueta,
  EtiquetaCreateRequest,
  EtiquetaUpdateRequest,
} from '../interfaces/etiqueta';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class EtiquetaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/etiquetas`;

  /**
   * Obtiene todas las etiquetas o filtra por nombre si se proporciona.
   */
  getAll(nombre?: string): Observable<Etiqueta[]> {
    let params = new HttpParams();
    if (nombre && nombre.trim().length > 0) {
      params = params.set('nombre', nombre.trim());
    }
    return this.http.get<Etiqueta[]>(this.apiUrl, { params });
  }

  /**
   * Obtiene una etiqueta por su identificador único.
   */
  getById(id: number): Observable<Etiqueta> {
    return this.http.get<Etiqueta>(`${this.apiUrl}/${id}`);
  }

  /**
   * Crea una nueva etiqueta en el sistema.
   */
  create(payload: EtiquetaCreateRequest): Observable<Etiqueta> {
    return this.http.post<Etiqueta>(this.apiUrl, payload);
  }

  /**
   * Actualiza una etiqueta existente.
   */
  update(id: number, payload: EtiquetaUpdateRequest): Observable<Etiqueta> {
    return this.http.put<Etiqueta>(`${this.apiUrl}/${id}`, payload);
  }

  /**
   * Elimina una etiqueta por su ID.
   */
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

Decisiones de diseño aplicadas

    Alineación con la entidad Java: En tu entidad Etiqueta, nombre es obligatorio (@NotBlank) mientras que color no tiene restricción de nulidad (@Column sin nullable = false), por lo que se modela como propiedad opcional (color?: ColorRgb | null) tanto en la lectura como en la creación.

    Template Literal Type (ColorRgb): Aprovecha los tipos literales de plantilla de TypeScript (`rgb(${number}, ${number}, ${number})`) unidos a string para ofrecer pistas en el IDE sobre el formato rgb(R, G, B) que valida tu expresión regular @Pattern en Spring Boot sin bloquear cadenas dinámicas procedentes de un selector de color (<input type="color">)
    .

    Consistencia arquitectónica: Se mantiene la separación entre DTO de lectura (Etiqueta) y DTOs de escritura (EtiquetaCreateRequest, EtiquetaUpdateRequest), así como la inyección moderna con inject() y environment.apiUrl.

Genera el usuario-page.ts, .html y .css para que se vea de esta forma. Ten en cuenta que se utiliza bootstrap, por lo que prioriza su uso sobre css siempre que sea posible. Al no existir controladores en spring bastara con generar una página dinámica

Aquí tienes los tres archivos (usuario-page.ts, usuario-page.html y usuario-page.css) diseñados para replicar fielmente la interfaz de la captura, priorizando las clases de utilidad y componentes de Bootstrap 5 y dotándola de interactividad completa (búsqueda, filtrado por rol y estado, paginación y alta de usuarios mediante modal) sobre datos en memoria.
1. Lógica y estado dinámico (usuario-page.ts)
TypeScript

import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Usuario, RolUsuario } from '../../interfaces/usuario';

export interface UsuarioVista extends Usuario {
  iniciales: string;
  ultimoAcceso: string;
  convocatoria: string;
  rolEtiqueta: 'Opositor' | 'Opositora' | 'Tutor';
  estadoEtiqueta: 'Activa' | 'Activo' | 'Pendiente';
  avatarBgClass: string;
  avatarTextClass: string;
  rolBadgeClass: string;
  estadoBadgeClass: string;
}

@Component({
  selector: 'app-usuario-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-page.html',
  styleUrl: './usuario-page.css',
})
export class UsuarioPage {
  // Filtros reactivos con Signals
  readonly busqueda = signal<string>('');
  readonly rolSeleccionado = signal<string>('TODOS');
  readonly estadoSeleccionado = signal<string>('ACTIVO');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Estado del modal de invitación
  readonly mostrarModalInvitar = signal<boolean>(false);
  nuevoNombre = '';
  nuevoEmail = '';
  nuevaConvocatoria = 'Auxiliar Administrativo';
  nuevoRol: RolUsuario = 'USER';

  // Listado base mockeado (dinámico en memoria)
  readonly usuarios = signal<UsuarioVista[]>([
    {
      id: 1,
      nombre: 'Ana Beltrán',
      email: 'ana.beltran@email.es',
      rol: 'USER',
      activo: true,
      fechaAlta: '2026-12-14T09:42:00Z',
      iniciales: 'AB',
      ultimoAcceso: 'Hoy, 09:42',
      convocatoria: 'Auxiliar Administrativo',
      rolEtiqueta: 'Opositora',
      estadoEtiqueta: 'Activa',
      avatarBgClass: 'bg-primary-subtle',
      avatarTextClass: 'text-primary',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 2,
      nombre: 'Marcos Ruiz',
      email: 'marcos.ruiz@email.es',
      rol: 'ADMIN',
      activo: true,
      fechaAlta: '2026-12-13T18:15:00Z',
      iniciales: 'MR',
      ultimoAcceso: 'Ayer',
      convocatoria: 'Gestión del Estado',
      rolEtiqueta: 'Tutor',
      estadoEtiqueta: 'Activo',
      avatarBgClass: 'bg-success-subtle',
      avatarTextClass: 'text-success',
      rolBadgeClass: 'badge-tutor',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 3,
      nombre: 'Carmen Vela',
      email: 'carmen.vela@email.es',
      rol: 'USER',
      activo: true,
      fechaAlta: '2026-12-11T17:20:00Z',
      iniciales: 'CV',
      ultimoAcceso: 'Lun, 17:20',
      convocatoria: 'Administrativo AGE',
      rolEtiqueta: 'Opositora',
      estadoEtiqueta: 'Activa',
      avatarBgClass: 'bg-warning-subtle',
      avatarTextClass: 'text-warning-emphasis',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 4,
      nombre: 'Javier Torres',
      email: 'javier.torres@email.es',
      rol: 'USER',
      activo: false,
      fechaAlta: '2026-12-12T11:00:00Z',
      iniciales: 'JT',
      ultimoAcceso: 'Hace 2 días',
      convocatoria: 'Auxiliar Administrativo',
      rolEtiqueta: 'Opositor',
      estadoEtiqueta: 'Pendiente',
      avatarBgClass: 'badge-tutor',
      avatarTextClass: 'text-purple',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-warning-subtle text-warning-emphasis',
    },
    {
      id: 5,
      nombre: 'Laura Morales',
      email: 'laura.morales@email.es',
      rol: 'ADMIN',
      activo: true,
      fechaAlta: '2026-12-01T10:00:00Z',
      iniciales: 'LM',
      ultimoAcceso: 'Hoy, 08:15',
      convocatoria: 'Gestión del Estado',
      rolEtiqueta: 'Tutor',
      estadoEtiqueta: 'Activo',
      avatarBgClass: 'bg-info-subtle',
      avatarTextClass: 'text-info-emphasis',
      rolBadgeClass: 'badge-tutor',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
    {
      id: 6,
      nombre: 'David Navarro',
      email: 'david.navarro@email.es',
      rol: 'USER',
      activo: true,
      fechaAlta: '2026-11-28T16:40:00Z',
      iniciales: 'DN',
      ultimoAcceso: 'Hace 3 días',
      convocatoria: 'Administrativo AGE',
      rolEtiqueta: 'Opositor',
      estadoEtiqueta: 'Activo',
      avatarBgClass: 'bg-primary-subtle',
      avatarTextClass: 'text-primary',
      rolBadgeClass: 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-success-subtle text-success',
    },
  ]);

  // Filtrado dinámico combinado
  readonly usuariosFiltrados = computed(() => {
    const termino = this.busqueda().toLowerCase().trim();
    const rol = this.rolSeleccionado();
    const estado = this.estadoSeleccionado();

    return this.usuarios().filter((u) => {
      const coincideTexto =
        !termino ||
        u.nombre.toLowerCase().includes(termino) ||
        u.email.toLowerCase().includes(termino);

      const coincideRol =
        rol === 'TODOS' ||
        (rol === 'TUTOR' && u.rol === 'ADMIN') ||
        (rol === 'OPOSITOR' && u.rol === 'USER');

      const coincideEstado =
        estado === 'TODOS' ||
        (estado === 'ACTIVO' && u.estadoEtiqueta !== 'Pendiente') ||
        (estado === 'PENDIENTE' && u.estadoEtiqueta === 'Pendiente');

      return coincideTexto && coincideRol && coincideEstado;
    });
  });

  // Usuarios visibles en la página actual
  readonly usuariosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;
    return this.usuariosFiltrados().slice(inicio, inicio + this.itemsPorPagina);
  });

  // Total de páginas para la barra inferior
  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.usuariosFiltrados().length / this.itemsPorPagina))
  );

  readonly paginasArray = computed(() =>
    Array.from({ length: this.totalPaginas() }, (_, i) => i + 1)
  );

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  cambiarFiltroRol(rol: string): void {
    this.rolSeleccionado.set(rol);
    this.paginaActual.set(1);
  }

  cambiarFiltroEstado(estado: string): void {
    this.estadoSeleccionado.set(estado);
    this.paginaActual.set(1);
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  abrirModal(): void {
    this.mostrarModalInvitar.set(true);
  }

  cerrarModal(): void {
    this.mostrarModalInvitar.set(false);
    this.nuevoNombre = '';
    this.nuevoEmail = '';
  }

  invitarUsuario(): void {
    if (!this.nuevoNombre.trim() || !this.nuevoEmail.trim()) return;

    const partes = this.nuevoNombre.trim().split(' ');
    const iniciales = (
      (partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? partes[0]?.[1] ?? '')
    ).toUpperCase();

    const nuevo: UsuarioVista = {
      id: Date.now(),
      nombre: this.nuevoNombre.trim(),
      email: this.nuevoEmail.trim(),
      rol: this.nuevoRol,
      activo: false,
      fechaAlta: new Date().toISOString(),
      iniciales,
      ultimoAcceso: 'Invitado ahora',
      convocatoria: this.nuevaConvocatoria,
      rolEtiqueta: this.nuevoRol === 'ADMIN' ? 'Tutor' : 'Opositor',
      estadoEtiqueta: 'Pendiente',
      avatarBgClass: 'bg-primary-subtle',
      avatarTextClass: 'text-primary',
      rolBadgeClass:
        this.nuevoRol === 'ADMIN'
          ? 'badge-tutor'
          : 'bg-body-secondary text-secondary',
      estadoBadgeClass: 'bg-warning-subtle text-warning-emphasis',
    };

    this.usuarios.update((lista) => [nuevo, ...lista]);
    this.estadoSeleccionado.set('TODOS');
    this.paginaActual.set(1);
    this.cerrarModal();
  }
}

2. Plantilla Bootstrap (usuario-page.html)
HTML

<div class="min-vh-100 bg-page-light">
  <!-- Barra superior -->
  <header class="bg-white border-bottom py-3 px-4 px-lg-5">
    <div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">
      <!-- Migas de pan -->
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb mb-0 small">
          <li class="breadcrumb-item text-secondary">Mi espacio</li>
          <li class="breadcrumb-item active text-dark fw-medium" aria-current="page">
            Usuarios
          </li>
        </ol>
      </nav>

      <!-- Buscador global + Avatar de sesión -->
      <div class="d-flex align-items-center gap-3">
        <input
          type="search"
          class="form-control form-control-sm bg-body-tertiary border-0 rounded-3 px-3 py-2 global-search"
          placeholder="Buscar en OpoBase"
          aria-label="Buscar en OpoBase"
        />
        <div
          class="rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center avatar-sm"
          title="Laura Morales"
        >
          LM
        </div>
      </div>
    </div>
  </header>

  <!-- Contenido principal -->
  <main class="container-fluid py-4 px-4 px-lg-5">
    <!-- Encabezado y botón principal -->
    <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">
      <div>
        <h1 class="h3 fw-bold text-dark mb-1">Usuarios</h1>
        <p class="text-secondary small mb-0">Gestiona el acceso y el progreso de tu equipo.</p>
      </div>
      <button
        type="button"
        class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"
        (click)="abrirModal()"
      >
        Invitar usuario
      </button>
    </div>

    <!-- Tarjetas de métricas (KPIs) -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">128</div>
            <div class="small fw-medium text-secondary">Usuarios activos</div>
            <div class="x-small text-muted mt-1">+12 este mes</div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">6</div>
            <div class="small fw-medium text-secondary">Invitaciones pendientes</div>
            <div class="x-small text-muted mt-1">2 caducan esta semana</div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">12</div>
            <div class="small fw-medium text-secondary">Grupos de estudio</div>
            <div class="x-small text-muted mt-1">3 convocatorias activas</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Contenedor de tabla y filtros -->
    <div class="card border rounded-4 shadow-none">
      <div class="card-body p-4">
        <!-- Barra de búsqueda y selectores -->
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
          <div class="flex-grow-1 search-filter-box">
            <input
              type="text"
              class="form-control rounded-3 py-2 text-secondary"
              placeholder="Nombre o correo electrónico"
              [ngModel]="busqueda()"
              (ngModelChange)="actualizarBusqueda($event)"
            />
          </div>

          <div class="d-flex flex-wrap align-items-center gap-2">
            <select
              class="form-select rounded-3 fw-medium text-dark w-auto py-2 px-3"
              aria-label="Filtrar por rol"
              [ngModel]="rolSeleccionado()"
              (ngModelChange)="cambiarFiltroRol($event)"
            >
              <option value="TODOS">Todos los roles</option>
              <option value="OPOSITOR">Opositores</option>
              <option value="TUTOR">Tutores</option>
            </select>

            <select
              class="form-select rounded-3 fw-medium text-dark w-auto py-2 px-3"
              aria-label="Filtrar por estado"
              [ngModel]="estadoSeleccionado()"
              (ngModelChange)="cambiarFiltroEstado($event)"
            >
              <option value="ACTIVO">Estado: activo</option>
              <option value="PENDIENTE">Estado: pendiente</option>
              <option value="TODOS">Estado: todos</option>
            </select>
          </div>
        </div>

        <!-- Tabla de usuarios -->
        <div class="table-responsive">
          <table class="table align-middle mb-0">
            <thead class="table-light">
              <tr class="text-uppercase text-secondary x-small">
                <th scope="col" class="border-0 py-2 ps-3 fw-semibold">Usuario</th>
                <th scope="col" class="border-0 py-2 fw-semibold">Correo</th>
                <th scope="col" class="border-0 py-2 fw-semibold">Convocatoria</th>
                <th scope="col" class="border-0 py-2 fw-semibold">Rol</th>
                <th scope="col" class="border-0 py-2 fw-semibold">Estado</th>
              </tr>
            </thead>
            <tbody>
              @for (usuario of usuariosPaginados(); track usuario.id) {
                <tr>
                  <td class="py-3 ps-3">
                    <div class="d-flex align-items-center gap-3">
                      <div
                        class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                        [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]"
                      >
                        {{ usuario.iniciales }}
                      </div>
                      <div>
                        <div class="fw-semibold text-dark small">{{ usuario.nombre }}</div>
                        <div class="x-small text-muted">{{ usuario.ultimoAcceso }}</div>
                      </div>
                    </div>
                  </td>
                  <td class="py-3 text-secondary small">{{ usuario.email }}</td>
                  <td class="py-3 fw-semibold text-dark small">{{ usuario.convocatoria }}</td>
                  <td class="py-3">
                    <span
                      class="badge rounded-pill fw-medium px-3 py-2"
                      [ngClass]="usuario.rolBadgeClass"
                    >
                      {{ usuario.rolEtiqueta }}
                    </span>
                  </td>
                  <td class="py-3">
                    <span
                      class="badge rounded-pill fw-medium px-3 py-2"
                      [ngClass]="usuario.estadoBadgeClass"
                    >
                      {{ usuario.estadoEtiqueta }}
                    </span>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="5" class="text-center py-5 text-secondary small">
                    No se encontraron usuarios que coincidan con los filtros aplicados.
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        <!-- Pie de tabla y paginación -->
        <div
          class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top"
        >
          <div class="small text-secondary">
            Mostrando {{ usuariosPaginados().length }} de {{ usuariosFiltrados().length }} usuarios
          </div>

          <nav aria-label="Paginación de usuarios">
            <ul class="pagination pagination-sm mb-0 gap-1">
              <li class="page-item" [class.disabled]="paginaActual() === 1">
                <button
                  type="button"
                  class="page-link rounded-3 text-dark px-3 py-2"
                  (click)="irAPagina(paginaActual() - 1)"
                >
                  Anterior
                </button>
              </li>

              @for (pagina of paginasArray(); track pagina) {
                <li class="page-item" [class.active]="paginaActual() === pagina">
                  <button
                    type="button"
                    class="page-link rounded-3 px-3 py-2"
                    (click)="irAPagina(pagina)"
                  >
                    {{ pagina }}
                  </button>
                </li>
              }

              <li class="page-item" [class.disabled]="paginaActual() === totalPaginas()">
                <button
                  type="button"
                  class="page-link rounded-3 text-dark px-3 py-2"
                  (click)="irAPagina(paginaActual() + 1)"
                >
                  Siguiente
                </button>
              </li>
            </ul>
          </nav>
        </div>
      </div>
    </div>
  </main>
</div>

<!-- Modal Bootstrap para Invitar Usuario -->
@if (mostrarModalInvitar()) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <h2 class="modal-title h5 fw-bold">Invitar nuevo usuario</h2>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            (click)="cerrarModal()"
          ></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label class="form-label small fw-medium">Nombre completo</label>
            <input
              type="text"
              class="form-control rounded-3"
              placeholder="Ej. Elena Gómez"
              [(ngModel)]="nuevoNombre"
            />
          </div>
          <div class="mb-3">
            <label class="form-label small fw-medium">Correo electrónico</label>
            <input
              type="email"
              class="form-control rounded-3"
              placeholder="elena.gomez@email.es"
              [(ngModel)]="nuevoEmail"
            />
          </div>
          <div class="row g-2">
            <div class="col-7">
              <label class="form-label small fw-medium">Convocatoria</label>
              <select class="form-select rounded-3" [(ngModel)]="nuevaConvocatoria">
                <option value="Auxiliar Administrativo">Auxiliar Administrativo</option>
                <option value="Gestión del Estado">Gestión del Estado</option>
                <option value="Administrativo AGE">Administrativo AGE</option>
              </select>
            </div>
            <div class="col-5">
              <label class="form-label small fw-medium">Rol</label>
              <select class="form-select rounded-3" [(ngModel)]="nuevoRol">
                <option value="USER">Opositor/a</option>
                <option value="ADMIN">Tutor/a</option>
              </select>
            </div>
          </div>
        </div>
        <div class="modal-footer border-top-0 pt-0">
          <button
            type="button"
            class="btn btn-light rounded-3"
            (click)="cerrarModal()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-primary rounded-3"
            (click)="invitarUsuario()"
          >
            Enviar invitación
          </button>
        </div>
      </div>
    </div>
  </div>
}

3. Hoja de estilos mínima (usuario-page.css)
CSS

/* Fondo general y detalles mínimos no cubiertos por utilidades estándar de Bootstrap */
.bg-page-light {
  background-color: #f8fafc;
}

.global-search {
  width: 220px;
}

.search-filter-box {
  max-width: 280px;
}

.status-dot {
  width: 8px;
  height: 8px;
}

.avatar-sm {
  width: 34px;
  height: 34px;
  font-size: 0.75rem;
}

.avatar-md {
  width: 38px;
  height: 38px;
  font-size: 0.8rem;
}

.x-small {
  font-size: 0.75rem;
}

/* Color púrpura suave para el badge de Tutor y avatar JT */
.badge-tutor {
  background-color: #f3e8ff;
  color: #7e22ce;
}

.text-purple {
  color: #7e22ce;
}

Revisa el boton de todos los roles, la flecha del desplegable se superpone al texto. Adicionalmente, las columnas de las tablas cambian ligeramente de posicion al aplicar distintos parámetros de búsqueda, pero deberían de permaneceer inmóviles. Sigue varios patrones de diseño hasta encontrar un asolución óptima y con un código sencillo y legible

Para resolver ambos problemas manteniendo el código limpio, nativo de Bootstrap 5 y con cero desviaciones visuales al filtrar, aplicamos dos ajustes estructurales clave:

    Superposición en el <select> de roles: En Bootstrap 5, la clase .form-select dibuja su flecha SVG como imagen de fondo en el extremo derecho y reserva espacio mediante padding-right (pe-5). Al poner px-3 en la plantilla anterior, sobrescribimos ese padding derecho y el texto chocaba con la flecha. La solución óptima y más sencilla es respetar el padding nativo de .form-select (eliminando px-3 y usando pe-5 o dejando el espaciado por defecto de Bootstrap).

    Columnas inamovibles en la tabla (table-layout: fixed): Por defecto, las tablas HTML recalculan el ancho de cada columna en función del contenido visible (table-layout: auto), por lo que al filtrar o cambiar de página las columnas "bailan". Aplicar table-layout: fixed junto con anchos porcentuales fijos en los <th> (y text-truncate en celdas largas) congela la estructura de la tabla sin importar qué resultados aparezcan o si la tabla está vacía.

Aquí tienes los archivos actualizados y simplificados:
1. Plantilla Bootstrap (usuario-page.html)
HTML

<div class="min-vh-100 bg-page-light">
  <!-- Barra superior -->
  <header class="bg-white border-bottom py-3 px-4 px-lg-5">
    <div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb mb-0 small">
          <li class="breadcrumb-item text-secondary">Mi espacio</li>
          <li class="breadcrumb-item active text-dark fw-medium" aria-current="page">
            Usuarios
          </li>
        </ol>
      </nav>

      <div class="d-flex align-items-center gap-3">
        <input
          type="search"
          class="form-control form-control-sm bg-body-tertiary border-0 rounded-3 px-3 py-2 global-search"
          placeholder="Buscar en OpoBase"
          aria-label="Buscar en OpoBase"
        />
        <div
          class="rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center avatar-sm"
          title="Laura Morales"
        >
          LM
        </div>
      </div>
    </div>
  </header>

  <!-- Contenido principal -->
  <main class="container-fluid py-4 px-4 px-lg-5">
    <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">
      <div>
        <h1 class="h3 fw-bold text-dark mb-1">Usuarios</h1>
        <p class="text-secondary small mb-0">Gestiona el acceso y el progreso de tu equipo.</p>
      </div>
      <button
        type="button"
        class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"
        (click)="abrirModal()"
      >
        Invitar usuario
      </button>
    </div>

    <!-- Tarjetas de métricas (KPIs) -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">128</div>
            <div class="small fw-medium text-secondary">Usuarios activos</div>
            <div class="x-small text-muted mt-1">+12 este mes</div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">6</div>
            <div class="small fw-medium text-secondary">Invitaciones pendientes</div>
            <div class="x-small text-muted mt-1">2 caducan esta semana</div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">12</div>
            <div class="small fw-medium text-secondary">Grupos de estudio</div>
            <div class="x-small text-muted mt-1">3 convocatorias activas</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Contenedor de tabla y filtros -->
    <div class="card border rounded-4 shadow-none">
      <div class="card-body p-4">
        <!-- Barra de búsqueda y selectores -->
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
          <div class="flex-grow-1 search-filter-box">
            <input
              type="text"
              class="form-control rounded-3 py-2 text-secondary"
              placeholder="Nombre o correo electrónico"
              [ngModel]="busqueda()"
              (ngModelChange)="actualizarBusqueda($event)"
            />
          </div>

          <div class="d-flex flex-wrap align-items-center gap-2">
            <!-- Se elimina px-3 para respetar el padding-end nativo de .form-select y evitar solapamiento -->
            <select
              class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
              aria-label="Filtrar por rol"
              [ngModel]="rolSeleccionado()"
              (ngModelChange)="cambiarFiltroRol($event)"
            >
              <option value="TODOS">Todos los roles</option>
              <option value="OPOSITOR">Opositores</option>
              <option value="TUTOR">Tutores</option>
            </select>

            <select
              class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
              aria-label="Filtrar por estado"
              [ngModel]="estadoSeleccionado()"
              (ngModelChange)="cambiarFiltroEstado($event)"
            >
              <option value="ACTIVO">Estado: activo</option>
              <option value="PENDIENTE">Estado: pendiente</option>
              <option value="TODOS">Estado: todos</option>
            </select>
          </div>
        </div>

        <!-- Tabla de usuarios con anchos fijos -->
        <div class="table-responsive">
          <table class="table align-middle mb-0 tabla-fija">
            <thead class="table-light">
              <tr class="text-uppercase text-secondary x-small">
                <th scope="col" class="border-0 py-2 ps-3 fw-semibold col-usuario">Usuario</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-correo">Correo</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-convocatoria">Convocatoria</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-rol">Rol</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-estado">Estado</th>
              </tr>
            </thead>
            <tbody>
              @for (usuario of usuariosPaginados(); track usuario.id) {
                <tr>
                  <td class="py-3 ps-3">
                    <div class="d-flex align-items-center gap-3">
                      <div
                        class="rounded-circle fw-semibold d-flex align-items-center justify-content-center flex-shrink-0 avatar-md"
                        [ngClass]="[usuario.avatarBgClass, usuario.avatarTextClass]"
                      >
                        {{ usuario.iniciales }}
                      </div>
                      <div class="min-w-0">
                        <div class="fw-semibold text-dark small text-truncate">{{ usuario.nombre }}</div>
                        <div class="x-small text-muted text-truncate">{{ usuario.ultimoAcceso }}</div>
                      </div>
                    </div>
                  </td>
                  <td class="py-3 text-secondary small text-truncate">{{ usuario.email }}</td>
                  <td class="py-3 fw-semibold text-dark small text-truncate">{{ usuario.convocatoria }}</td>
                  <td class="py-3">
                    <span
                      class="badge rounded-pill fw-medium px-3 py-2"
                      [ngClass]="usuario.rolBadgeClass"
                    >
                      {{ usuario.rolEtiqueta }}
                    </span>
                  </td>
                  <td class="py-3">
                    <span
                      class="badge rounded-pill fw-medium px-3 py-2"
                      [ngClass]="usuario.estadoBadgeClass"
                    >
                      {{ usuario.estadoEtiqueta }}
                    </span>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="5" class="text-center py-5 text-secondary small">
                    No se encontraron usuarios que coincidan con los filtros aplicados.
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        <!-- Pie de tabla y paginación -->
        <div
          class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top"
        >
          <div class="small text-secondary">
            Mostrando {{ usuariosPaginados().length }} de {{ usuariosFiltrados().length }} usuarios
          </div>

          <nav aria-label="Paginación de usuarios">
            <ul class="pagination pagination-sm mb-0 gap-1">
              <li class="page-item" [class.disabled]="paginaActual() === 1">
                <button
                  type="button"
                  class="page-link rounded-3 text-dark px-3 py-2"
                  (click)="irAPagina(paginaActual() - 1)"
                >
                  Anterior
                </button>
              </li>

              @for (pagina of paginasArray(); track pagina) {
                <li class="page-item" [class.active]="paginaActual() === pagina">
                  <button
                    type="button"
                    class="page-link rounded-3 px-3 py-2"
                    (click)="irAPagina(pagina)"
                  >
                    {{ pagina }}
                  </button>
                </li>
              }

              <li class="page-item" [class.disabled]="paginaActual() === totalPaginas()">
                <button
                  type="button"
                  class="page-link rounded-3 text-dark px-3 py-2"
                  (click)="irAPagina(paginaActual() + 1)"
                >
                  Siguiente
                </button>
              </li>
            </ul>
          </nav>
        </div>
      </div>
    </div>
  </main>
</div>

<!-- Modal Bootstrap para Invitar Usuario -->
@if (mostrarModalInvitar()) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <h2 class="modal-title h5 fw-bold">Invitar nuevo usuario</h2>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            (click)="cerrarModal()"
          ></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label class="form-label small fw-medium">Nombre completo</label>
            <input
              type="text"
              class="form-control rounded-3"
              placeholder="Ej. Elena Gómez"
              [(ngModel)]="nuevoNombre"
            />
          </div>
          <div class="mb-3">
            <label class="form-label small fw-medium">Correo electrónico</label>
            <input
              type="email"
              class="form-control rounded-3"
              placeholder="elena.gomez@email.es"
              [(ngModel)]="nuevoEmail"
            />
          </div>
          <div class="row g-2">
            <div class="col-7">
              <label class="form-label small fw-medium">Convocatoria</label>
              <select class="form-select rounded-3" [(ngModel)]="nuevaConvocatoria">
                <option value="Auxiliar Administrativo">Auxiliar Administrativo</option>
                <option value="Gestión del Estado">Gestión del Estado</option>
                <option value="Administrativo AGE">Administrativo AGE</option>
              </select>
            </div>
            <div class="col-5">
              <label class="form-label small fw-medium">Rol</label>
              <select class="form-select rounded-3" [(ngModel)]="nuevoRol">
                <option value="USER">Opositor/a</option>
                <option value="ADMIN">Tutor/a</option>
              </select>
            </div>
          </div>
        </div>
        <div class="modal-footer border-top-0 pt-0">
          <button
            type="button"
            class="btn btn-light rounded-3"
            (click)="cerrarModal()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-primary rounded-3"
            (click)="invitarUsuario()"
          >
            Enviar invitación
          </button>
        </div>
      </div>
    </div>
  </div>
}

2. Hoja de estilos (usuario-page.css)
CSS

.bg-page-light {
  background-color: #f8fafc;
}

.global-search {
  width: 220px;
}

.search-filter-box {
  max-width: 280px;
}

.status-dot {
  width: 8px;
  height: 8px;
}

.avatar-sm {
  width: 34px;
  height: 34px;
  font-size: 0.75rem;
}

.avatar-md {
  width: 38px;
  height: 38px;
  font-size: 0.8rem;
}

.x-small {
  font-size: 0.75rem;
}

/* Badges personalizados */
.badge-tutor {
  background-color: #f3e8ff;
  color: #7e22ce;
}

.text-purple {
  color: #7e22ce;
}

/* Bloqueo de geometría de tabla para evitar desplazamientos al filtrar */
.tabla-fija {
  table-layout: fixed;
  min-width: 760px;
}

.col-usuario {
  width: 28%;
}

.col-correo {
  width: 25%;
}

.col-convocatoria {
  width: 23%;
}

.col-rol {
  width: 12%;
}

.col-estado {
  width: 12%;
}

3. Lógica del componente (usuario-page.ts)

(El archivo usuario-page.ts no requiere cambios respecto a la versión anterior; se mantiene íntegro).
¿Por qué esta solución es la óptima?

    Respeto a la anatomía de Bootstrap (.form-select): Usar ps-3 pe-5 (padding izquierdo de 1rem y derecho de 3rem) preserva exactamente el espacio reservado por Bootstrap (2.25rem + margen) para el icono background-image de la flecha desplegable, garantizando que nunca se solape con textos largos como "Todos los roles".

    Inmovilidad garantizada (table-layout: fixed): Al combinar table-layout: fixed con anchos porcentuales que suman 100% y min-width: 760px, el navegador calcula la anchura de cada columna exclusivamente a partir de la cabecera (<thead>) desde el primer renderizado. Aunque filtres a 1 fila o 0 filas, cada columna permanece exactamente en el mismo píxel horizontal, y en pantallas móviles activa el scroll horizontal de .table-responsive sin aplastar el texto.

Sigue el mismo procedimiento para las etiquetas

Aquí tienes los tres archivos (etiqueta-page.ts, etiqueta-page.html y etiqueta-page.css) siguiendo exactamente la misma arquitectura visual, responsiva, con Bootstrap 5, geometría fija (table-layout: fixed) y selectores limpios (ps-3 pe-5) que aplicamos en la página de usuarios.

Además, incorpora funcionalidad dinámica completa en memoria para buscar etiquetas, filtrar por gama cromática, crear nuevas etiquetas (con selector de color nativo <input type="color"> convertido automáticamente al formato rgb(R, G, B) de tu entidad Spring Boot
), editar y eliminar etiquetas existentes.
1. Lógica y estado dinámico (etiqueta-page.ts)
TypeScript

import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Etiqueta } from '../../interfaces/etiqueta';

export type GamaColor = 'ROJO' | 'AZUL' | 'VERDE' | 'AMARILLO' | 'MORADO';

export interface EtiquetaVista extends Etiqueta {
  gama: GamaColor;
  gamaEtiqueta: string;
  preguntasAsociadas: number;
  ultimaActualizacion: string;
}

@Component({
  selector: 'app-etiqueta-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './etiqueta-page.html',
  styleUrl: './etiqueta-page.css',
})
export class EtiquetaPage {
  // Filtros reactivos con Signals
  readonly busqueda = signal<string>('');
  readonly gamaSeleccionada = signal<string>('TODAS');
  readonly ordenSeleccionado = signal<string>('RECIENTES');

  // Paginación
  readonly paginaActual = signal<number>(1);
  readonly itemsPorPagina = 4;

  // Estado del modal (crear / editar)
  readonly mostrarModal = signal<boolean>(false);
  readonly etiquetaEditandoId = signal<number | null>(null);
  formNombre = '';
  formColorHex = '#0d6efd';

  // Listado inicial alineado con los datos semilla del backend[cite: 2]
  readonly etiquetas = signal<EtiquetaVista[]>([
    {
      id: 1,
      nombre: 'Constitución',
      color: 'rgb(220, 53, 69)',
      gama: 'ROJO',
      gamaEtiqueta: 'Rojo',
      preguntasAsociadas: 142,
      ultimaActualizacion: 'Hoy, 10:15',
    },
    {
      id: 2,
      nombre: 'Derecho Administrativo',
      color: 'rgb(13, 110, 253)',
      gama: 'AZUL',
      gamaEtiqueta: 'Azul',
      preguntasAsociadas: 218,
      ultimaActualizacion: 'Ayer',
    },
    {
      id: 3,
      nombre: 'Informática Básica',
      color: 'rgb(25, 135, 84)',
      gama: 'VERDE',
      gamaEtiqueta: 'Verde',
      preguntasAsociadas: 95,
      ultimaActualizacion: 'Lun, 16:40',
    },
    {
      id: 4,
      nombre: 'Psicotécnicos',
      color: 'rgb(255, 193, 7)',
      gama: 'AMARILLO',
      gamaEtiqueta: 'Amarillo',
      preguntasAsociadas: 184,
      ultimaActualizacion: 'Hace 2 días',
    },
    {
      id: 5,
      nombre: 'Estatuto Básico del Empleado Público',
      color: 'rgb(126, 34, 206)',
      gama: 'MORADO',
      gamaEtiqueta: 'Morado',
      preguntasAsociadas: 110,
      ultimaActualizacion: 'Hace 4 días',
    },
    {
      id: 6,
      nombre: 'Igualdad y Violencia de Género',
      color: 'rgb(13, 110, 253)',
      gama: 'AZUL',
      gamaEtiqueta: 'Azul',
      preguntasAsociadas: 64,
      ultimaActualizacion: 'Hace 5 días',
    },
  ]);

  // Métricas dinámicas para las tarjetas superiores
  readonly totalEtiquetas = computed(() => this.etiquetas().length);
  readonly totalPreguntasEtiquetadas = computed(() =>
    this.etiquetas().reduce((acc, e) => acc + e.preguntasAsociadas, 0)
  );
  readonly etiquetaMasUsada = computed(() => {
    const lista = this.etiquetas();
    if (lista.length === 0) return '—';
    return [...lista].sort((a, b) => b.preguntasAsociadas - a.preguntasAsociadas)[0].nombre;
  });

  // Filtrado y ordenación combinados
  readonly etiquetasFiltradas = computed(() => {
    const termino = this.busqueda().toLowerCase().trim();
    const gama = this.gamaSeleccionada();
    const orden = this.ordenSeleccionado();

    const filtradas = this.etiquetas().filter((e) => {
      const coincideTexto =
        !termino ||
        e.nombre.toLowerCase().includes(termino) ||
        (e.color ?? '').toLowerCase().includes(termino);

      const coincideGama = gama === 'TODAS' || e.gama === gama;

      return coincideTexto && coincideGama;
    });

    if (orden === 'NOMBRE_ASC') {
      return [...filtradas].sort((a, b) => a.nombre.localeCompare(b.nombre));
    }
    if (orden === 'MAS_USADAS') {
      return [...filtradas].sort((a, b) => b.preguntasAsociadas - a.preguntasAsociadas);
    }
    return filtradas;
  });

  // Etiquetas visibles en la página actual
  readonly etiquetasPaginadas = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.itemsPorPagina;
    return this.etiquetasFiltradas().slice(inicio, inicio + this.itemsPorPagina);
  });

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.etiquetasFiltradas().length / this.itemsPorPagina))
  );

  readonly paginasArray = computed(() =>
    Array.from({ length: this.totalPaginas() }, (_, i) => i + 1)
  );

  actualizarBusqueda(valor: string): void {
    this.busqueda.set(valor);
    this.paginaActual.set(1);
  }

  cambiarFiltroGama(gama: string): void {
    this.gamaSeleccionada.set(gama);
    this.paginaActual.set(1);
  }

  cambiarOrden(orden: string): void {
    this.ordenSeleccionado.set(orden);
    this.paginaActual.set(1);
  }

  irAPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  abrirModalNueva(): void {
    this.etiquetaEditandoId.set(null);
    this.formNombre = '';
    this.formColorHex = '#0d6efd';
    this.mostrarModal.set(true);
  }

  abrirModalEditar(etiqueta: EtiquetaVista): void {
    this.etiquetaEditandoId.set(etiqueta.id);
    this.formNombre = etiqueta.nombre;
    this.formColorHex = this.rgbToHex(etiqueta.color ?? 'rgb(13, 110, 253)');
    this.mostrarModal.set(true);
  }

  cerrarModal(): void {
    this.mostrarModal.set(false);
    this.etiquetaEditandoId.set(null);
    this.formNombre = '';
  }

  guardarEtiqueta(): void {
    const nombreLimpio = this.formNombre.trim();
    if (!nombreLimpio) return;

    const colorRgb = this.hexToRgb(this.formColorHex);
    const { gama, gamaEtiqueta } = this.clasificarColor(this.formColorHex);
    const idEdicion = this.etiquetaEditandoId();

    if (idEdicion !== null) {
      this.etiquetas.update((lista) =>
        lista.map((item) =>
          item.id === idEdicion
            ? {
                ...item,
                nombre: nombreLimpio,
                color: colorRgb,
                gama,
                gamaEtiqueta,
                ultimaActualizacion: 'Editada ahora',
              }
            : item
        )
      );
    } else {
      const nueva: EtiquetaVista = {
        id: Date.now(),
        nombre: nombreLimpio,
        color: colorRgb,
        gama,
        gamaEtiqueta,
        preguntasAsociadas: 0,
        ultimaActualizacion: 'Creada ahora',
      };
      this.etiquetas.update((lista) => [nueva, ...lista]);
      this.paginaActual.set(1);
    }

    this.cerrarModal();
  }

  eliminarEtiqueta(id: number): void {
    this.etiquetas.update((lista) => lista.filter((e) => e.id !== id));
    if (this.paginaActual() > this.totalPaginas()) {
      this.paginaActual.set(this.totalPaginas());
    }
  }

  /**
   * Convierte el color hexadecimal del input nativo al formato rgb(R, G, B)
   * validado por el backend en Spring Boot.
   */
  hexToRgb(hex: string): string {
    const limpio = hex.replace('#', '');
    const r = parseInt(limpio.substring(0, 2), 16) || 0;
    const g = parseInt(limpio.substring(2, 4), 16) || 0;
    const b = parseInt(limpio.substring(4, 6), 16) || 0;
    return `rgb(${r}, ${g}, ${b})`;
  }

  private rgbToHex(rgb: string): string {
    const match = rgb.match(/\d+/g);
    if (!match || match.length < 3) return '#0d6efd';
    const toHex = (n: string) => Number(n).toString(16).padStart(2, '0');
    return `#${toHex(match[0])}${toHex(match[1])}${toHex(match[2])}`;
  }

  private clasificarColor(hex: string): { gama: GamaColor; gamaEtiqueta: string } {
    const limpio = hex.replace('#', '');
    const r = parseInt(limpio.substring(0, 2), 16) || 0;
    const g = parseInt(limpio.substring(2, 4), 16) || 0;
    const b = parseInt(limpio.substring(4, 6), 16) || 0;

    if (r > 180 && g > 150 && b < 100) return { gama: 'AMARILLO', gamaEtiqueta: 'Amarillo' };
    if (r > g && r > b && b > 100) return { gama: 'MORADO', gamaEtiqueta: 'Morado' };
    if (r >= g && r >= b) return { gama: 'ROJO', gamaEtiqueta: 'Rojo' };
    if (g >= r && g >= b) return { gama: 'VERDE', gamaEtiqueta: 'Verde' };
    return { gama: 'AZUL', gamaEtiqueta: 'Azul' };
  }
}

2. Plantilla Bootstrap (etiqueta-page.html)
HTML

<div class="min-vh-100 bg-page-light">
  <!-- Barra superior -->
  <header class="bg-white border-bottom py-3 px-4 px-lg-5">
    <div class="container-fluid d-flex flex-wrap align-items-center justify-content-between gap-3">
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb mb-0 small">
          <li class="breadcrumb-item text-secondary">Mi espacio</li>
          <li class="breadcrumb-item active text-dark fw-medium" aria-current="page">
            Etiquetas
          </li>
        </ol>
      </nav>

      <div class="d-flex align-items-center gap-3">
        <input
          type="search"
          class="form-control form-control-sm bg-body-tertiary border-0 rounded-3 px-3 py-2 global-search"
          placeholder="Buscar en OpoBase"
          aria-label="Buscar en OpoBase"
        />
        <div
          class="rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center avatar-sm"
          title="Laura Morales"
        >
          LM
        </div>
      </div>
    </div>
  </header>

  <!-- Contenido principal -->
  <main class="container-fluid py-4 px-4 px-lg-5">
    <!-- Encabezado y botón principal -->
    <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-4">
      <div>
        <h1 class="h3 fw-bold text-dark mb-1">Etiquetas</h1>
        <p class="text-secondary small mb-0">
          Organiza y clasifica las preguntas del temario por bloques y materias.
        </p>
      </div>
      <button
        type="button"
        class="btn btn-primary fw-medium px-4 py-2 rounded-3 shadow-sm"
        (click)="abrirModalNueva()"
      >
        Nueva etiqueta
      </button>
    </div>

    <!-- Tarjetas de métricas (KPIs) -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-primary status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">{{ totalEtiquetas() }}</div>
            <div class="small fw-medium text-secondary">Etiquetas activas</div>
            <div class="x-small text-muted mt-1">Clasificación por temario</div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-success status-dot mb-2"></span>
            <div class="h3 fw-bold text-dark mb-1">{{ totalPreguntasEtiquetadas() }}</div>
            <div class="small fw-medium text-secondary">Preguntas etiquetadas</div>
            <div class="x-small text-muted mt-1">Distribuidas en bloques</div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-4">
        <div class="card border rounded-4 shadow-none h-100">
          <div class="card-body p-4">
            <span class="d-inline-block rounded-circle bg-warning status-dot mb-2"></span>
            <div class="h5 fw-bold text-dark mb-1 text-truncate">{{ etiquetaMasUsada() }}</div>
            <div class="small fw-medium text-secondary">Etiqueta más usada</div>
            <div class="x-small text-muted mt-1">Mayor volumen de test</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Contenedor de tabla y filtros -->
    <div class="card border rounded-4 shadow-none">
      <div class="card-body p-4">
        <!-- Barra de búsqueda y selectores -->
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
          <div class="flex-grow-1 search-filter-box">
            <input
              type="text"
              class="form-control rounded-3 py-2 text-secondary"
              placeholder="Nombre o código RGB"
              [ngModel]="busqueda()"
              (ngModelChange)="actualizarBusqueda($event)"
            />
          </div>

          <div class="d-flex flex-wrap align-items-center gap-2">
            <select
              class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
              aria-label="Filtrar por color"
              [ngModel]="gamaSeleccionada()"
              (ngModelChange)="cambiarFiltroGama($event)"
            >
              <option value="TODAS">Todos los colores</option>
              <option value="ROJO">Gama: Rojo</option>
              <option value="AZUL">Gama: Azul</option>
              <option value="VERDE">Gama: Verde</option>
              <option value="AMARILLO">Gama: Amarillo</option>
              <option value="MORADO">Gama: Morado</option>
            </select>

            <select
              class="form-select rounded-3 fw-medium text-dark w-auto py-2 ps-3 pe-5"
              aria-label="Ordenar etiquetas"
              [ngModel]="ordenSeleccionado()"
              (ngModelChange)="cambiarOrden($event)"
            >
              <option value="RECIENTES">Orden: recientes</option>
              <option value="NOMBRE_ASC">Orden: A – Z</option>
              <option value="MAS_USADAS">Orden: más usadas</option>
            </select>
          </div>
        </div>

        <!-- Tabla de etiquetas con geometría fija -->
        <div class="table-responsive">
          <table class="table align-middle mb-0 tabla-fija">
            <thead class="table-light">
              <tr class="text-uppercase text-secondary x-small">
                <th scope="col" class="border-0 py-2 ps-3 fw-semibold col-etiqueta">Etiqueta</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-rgb">Color RGB</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-preguntas">Preguntas</th>
                <th scope="col" class="border-0 py-2 fw-semibold col-vista">Vista previa</th>
                <th scope="col" class="border-0 py-2 pe-3 text-end fw-semibold col-acciones">Acciones</th>
              </tr>
            </thead>
            <tbody>
              @for (etiqueta of etiquetasPaginadas(); track etiqueta.id) {
                <tr>
                  <td class="py-3 ps-3">
                    <div class="d-flex align-items-center gap-3">
                      <span
                        class="rounded-circle flex-shrink-0 color-swatch border"
                        [style.background-color]="etiqueta.color"
                      ></span>
                      <div class="min-w-0">
                        <div class="fw-semibold text-dark small text-truncate">
                          {{ etiqueta.nombre }}
                        </div>
                        <div class="x-small text-muted text-truncate">
                          {{ etiqueta.ultimaActualizacion }}
                        </div>
                      </div>
                    </div>
                  </td>
                  <td class="py-3 text-secondary small font-monospace text-truncate">
                    {{ etiqueta.color }}
                  </td>
                  <td class="py-3 fw-semibold text-dark small">
                    {{ etiqueta.preguntasAsociadas }} preguntas
                  </td>
                  <td class="py-3">
                    <span
                      class="badge rounded-pill fw-medium px-3 py-2 text-white text-truncate mw-100"
                      [style.background-color]="etiqueta.color"
                    >
                      {{ etiqueta.nombre }}
                    </span>
                  </td>
                  <td class="py-3 pe-3 text-end">
                    <div class="d-inline-flex gap-1">
                      <button
                        type="button"
                        class="btn btn-sm btn-light border rounded-3 px-2 py-1 text-dark"
                        (click)="abrirModalEditar(etiqueta)"
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        class="btn btn-sm btn-outline-danger rounded-3 px-2 py-1"
                        (click)="eliminarEtiqueta(etiqueta.id)"
                      >
                        Eliminar
                      </button>
                    </div>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="5" class="text-center py-5 text-secondary small">
                    No se encontraron etiquetas que coincidan con los filtros aplicados.
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        <!-- Pie de tabla y paginación -->
        <div
          class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-4 mt-2 border-top"
        >
          <div class="small text-secondary">
            Mostrando {{ etiquetasPaginadas().length }} de {{ etiquetasFiltradas().length }} etiquetas
          </div>

          <nav aria-label="Paginación de etiquetas">
            <ul class="pagination pagination-sm mb-0 gap-1">
              <li class="page-item" [class.disabled]="paginaActual() === 1">
                <button
                  type="button"
                  class="page-link rounded-3 text-dark px-3 py-2"
                  (click)="irAPagina(paginaActual() - 1)"
                >
                  Anterior
                </button>
              </li>

              @for (pagina of paginasArray(); track pagina) {
                <li class="page-item" [class.active]="paginaActual() === pagina">
                  <button
                    type="button"
                    class="page-link rounded-3 px-3 py-2"
                    (click)="irAPagina(pagina)"
                  >
                    {{ pagina }}
                  </button>
                </li>
              }

              <li class="page-item" [class.disabled]="paginaActual() === totalPaginas()">
                <button
                  type="button"
                  class="page-link rounded-3 text-dark px-3 py-2"
                  (click)="irAPagina(paginaActual() + 1)"
                >
                  Siguiente
                </button>
              </li>
            </ul>
          </nav>
        </div>
      </div>
    </div>
  </main>
</div>

<!-- Modal Bootstrap para Crear / Editar Etiqueta -->
@if (mostrarModal()) {
  <div class="modal fade show d-block bg-dark bg-opacity-50" tabindex="-1" role="dialog">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content rounded-4 border-0 shadow">
        <div class="modal-header border-bottom-0 pb-0">
          <h2 class="modal-title h5 fw-bold">
            {{ etiquetaEditandoId() !== null ? 'Editar etiqueta' : 'Nueva etiqueta' }}
          </h2>
          <button
            type="button"
            class="btn-close"
            aria-label="Cerrar"
            (click)="cerrarModal()"
          ></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label class="form-label small fw-medium">Nombre de la etiqueta</label>
            <input
              type="text"
              maxlength="40"
              class="form-control rounded-3"
              placeholder="Ej. Derecho Constitucional"
              [(ngModel)]="formNombre"
            />
            <div class="form-text x-small">Máximo 40 caracteres.</div>
          </div>

          <div class="mb-2">
            <label class="form-label small fw-medium">Color identificador</label>
            <div class="d-flex align-items-center gap-3">
              <input
                type="color"
                class="form-control form-control-color rounded-3"
                title="Elige un color"
                [(ngModel)]="formColorHex"
              />
              <span class="badge bg-body-secondary text-dark font-monospace px-3 py-2">
                {{ hexToRgb(formColorHex) }}
              </span>
            </div>
          </div>
        </div>
        <div class="modal-footer border-top-0 pt-0">
          <button
            type="button"
            class="btn btn-light rounded-3"
            (click)="cerrarModal()"
          >
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-primary rounded-3"
            (click)="guardarEtiqueta()"
          >
            {{ etiquetaEditandoId() !== null ? 'Guardar cambios' : 'Crear etiqueta' }}
          </button>
        </div>
      </div>
    </div>
  </div>
}

3. Hoja de estilos (etiqueta-page.css)
CSS

.bg-page-light {
  background-color: #f8fafc;
}

.global-search {
  width: 220px;
}

.search-filter-box {
  max-width: 280px;
}

.status-dot {
  width: 8px;
  height: 8px;
}

.avatar-sm {
  width: 34px;
  height: 34px;
  font-size: 0.75rem;
}

.color-swatch {
  width: 14px;
  height: 14px;
}

.x-small {
  font-size: 0.75rem;
}

/* Bloqueo de geometría de tabla para evitar desplazamientos al filtrar */
.tabla-fija {
  table-layout: fixed;
  min-width: 780px;
}

.col-etiqueta {
  width: 32%;
}

.col-rgb {
  width: 18%;
}

.col-preguntas {
  width: 15%;
}

.col-vista {
  width: 18%;
}

.col-acciones {
  width: 17%;
}

Finalmente, crea el componente navbar para viajar a usuarios y etiquetas en base a este modelo

Aquí tienes el componente Navbar (barra lateral de navegación) siguiendo fielmente el diseño de la captura, construido con Bootstrap 5, RouterLink y RouterLinkActive para navegar entre Usuarios, Etiquetas y el resto de secciones, además de un snippet opcional de cómo integrarlo junto al <router-outlet /> en tu layout principal.
1. Lógica del componente (navbar.ts)
TypeScript

import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  readonly tuEspacioItems: NavItem[] = [
    { label: 'Resumen', route: '/resumen' },
    { label: 'Temario', route: '/temario' },
    { label: 'Tests', route: '/tests' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];
}

2. Plantilla Bootstrap (navbar.html)
HTML

<aside class="sidebar bg-white border-end d-flex flex-column justify-content-between min-vh-100 p-3">
  <!-- Bloque superior: Marca + Navegación -->
  <div>
    <!-- Cabecera OpoBase -->
    <a
      routerLink="/usuarios"
      class="d-flex align-items-center gap-3 text-decoration-none px-2 py-2 mb-4"
    >
      <div
        class="brand-logo rounded-4 bg-primary text-white fw-bold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        O
      </div>
      <div>
        <div class="fw-bold text-dark lh-sm fs-6">OpoBase</div>
        <div class="text-secondary x-small">Estudio y preparación</div>
      </div>
    </a>

    <!-- Sección: TU ESPACIO -->
    <div class="mb-4">
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Tu espacio
      </div>
      <nav class="nav flex-column gap-1" aria-label="Tu espacio">
        @for (item of tuEspacioItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>

    <!-- Sección: GESTIÓN -->
    <div>
      <div class="text-uppercase text-secondary fw-semibold section-title px-3 mb-2">
        Gestión
      </div>
      <nav class="nav flex-column gap-1" aria-label="Gestión">
        @for (item of gestionItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="active-nav"
            class="nav-link nav-item-link rounded-3 fw-medium py-2 px-4"
          >
            {{ item.label }}
          </a>
        }
      </nav>
    </div>
  </div>

  <!-- Bloque inferior: Centro de ayuda + Perfil de sesión -->
  <div class="pt-3">
    <a
      href="javascript:void(0)"
      class="d-block text-decoration-none text-secondary small px-4 py-2 mb-3 help-link"
    >
      Centro de ayuda
    </a>

    <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
      <div
        class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
      >
        LM
      </div>
      <div class="min-w-0">
        <div class="fw-semibold text-dark small text-truncate">Lucía Martín</div>
        <div class="text-secondary x-small text-truncate">Administradora</div>
      </div>
    </div>
  </div>
</aside>

3. Hoja de estilos (navbar.css)
CSS

.sidebar {
  width: 250px;
  flex-shrink: 0;
}

.brand-logo {
  width: 40px;
  height: 40px;
  font-size: 1.25rem;
}

.section-title {
  font-size: 0.7rem;
  letter-spacing: 0.04em;
}

.x-small {
  font-size: 0.75rem;
}

.avatar-sm {
  width: 36px;
  height: 36px;
  font-size: 0.8rem;
}

.nav-item-link {
  color: #334155;
  font-size: 0.92rem;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.nav-item-link:hover {
  background-color: #f8fafc;
  color: #0f172a;
}

/* Estado activo idéntico al resaltado azul suave de la captura */
.nav-item-link.active-nav {
  background-color: #eef4ff;
  color: #2563eb;
  font-weight: 600;
}

.help-link:hover {
  color: #0f172a !important;
}

Cómo conectarlo con tus rutas (app.routes.ts y app.html)

Para que al pulsar Usuarios o Etiquetas cambie automáticamente la vista y se ilumine el botón correspondiente en el menú lateral:
TypeScript

// app.routes.ts
import { Routes } from '@angular/router';
import { UsuarioPage } from './pages/usuario-page/usuario-page';
import { EtiquetaPage } from './pages/etiqueta-page/etiqueta-page';

export const routes: Routes = [
  { path: '', redirectTo: 'usuarios', pathMatch: 'full' },
  { path: 'usuarios', component: UsuarioPage },
  { path: 'etiquetas', component: EtiquetaPage },
  { path: '**', redirectTo: 'usuarios' },
];

HTML

<!-- app.html -->
<div class="d-flex min-vh-100">
  <app-navbar />
  <div class="flex-grow-1 min-w-0">
    <router-outlet />
  </div>
</div>

