# OpoBase · App de estudio de oposiciones

OpoBase es una aplicación web para preparar oposiciones con tests. El administrador gestiona el banco de preguntas, las etiquetas y los tests. El opositor hace exámenes, revisa sus fallos y sigue su progreso con estadísticas.

Proyecto interdisciplinar de 2.º DAM (Salesianos San Pedro, Triana), desarrollado del 14 al 22 de diciembre de 2026.

---

## Índice

1. [Equipo y reparto](#equipo-y-reparto)
2. [Tecnologías](#tecnologías)
3. [Estructura del repositorio](#estructura-del-repositorio)
4. [Puesta en marcha](#puesta-en-marcha)
5. [Perfiles de configuración](#perfiles-de-configuración)
6. [Usuarios de prueba](#usuarios-de-prueba)
7. [Roles y seguridad](#roles-y-seguridad)
8. [API REST](#api-rest)
9. [Gestión de errores](#gestión-de-errores)
10. [Aplicación web](#aplicación-web)
11. [Pruebas](#pruebas)
12. [Forma de trabajo](#forma-de-trabajo)
13. [Uso de IA](#uso-de-ia)

---

## Equipo y reparto

El trabajo se dividió en cuatro carriles independientes, para que cada persona tocara sus propias entidades, endpoints y pantallas sin pisarse con las demás.

| Carril | Responsable | Ámbito | Historias |
|---|---|---|---|
| **A** | Francisco Aguilar | Usuarios, login, roles y etiquetas | HU-00 y HU-01 a HU-12 |
| **B** | Manuel Sancho | Preguntas y respuestas | HU-00B y HU-13 a HU-22 |
| **C** | Rocío Calero | Tests y sus preguntas | HU-00C y HU-23 a HU-32 |
| **D** | Álvaro Sánchez | Realización de exámenes e historial | HU-00D y HU-33 a HU-42 |

Cada historia de usuario se divide en cinco tareas: diseño en Figma, backend en Spring, frontend en Angular, pruebas y pull request a `develop`.

---

## Tecnologías

**Backend** (`oposiciones/`)
- Java 25 y Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation)
- Hibernate 7 y Jackson 3
- Autenticación con JWT (jjwt)
- H2 en desarrollo y PostgreSQL en producción
- Lombok
- JUnit 5, Mockito, MockMvc y Spring Security Test

**Frontend** (`oposiciones-angular/oposiciones/`)
- Angular 22: componentes standalone, signals, formularios reactivos, rutas lazy, guards e interceptores funcionales
- Bootstrap 5 y ng-bootstrap
- Chart.js y ng2-charts
- Vitest (`ng test`)

---

## Estructura del repositorio

```
App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM/
├── oposiciones/                      Backend Spring Boot
│   └── src/main/java/com/salesianos/dam/oposiciones/
│       ├── controller/               Controladores REST
│       ├── dto/                      DTOs de petición y respuesta (records)
│       ├── error/                    Excepciones propias y GlobalExceptionHandler
│       ├── model/                    Entidades JPA
│       ├── repo/                     Repositorios Spring Data
│       ├── seguridad/                SecurityConfig, filtro JWT y manejadores 401/403
│       ├── service/                  Lógica de negocio
│       └── DataSeed.java             Datos de prueba
├── oposiciones-angular/oposiciones/  Frontend Angular
│   ├── public/                       Logos y favicon
│   └── src/app/
│       ├── components/               Pantallas por carril (usuario, etiqueta, pregunta, test, realizaciones…)
│       ├── guards/                   authGuard y roleGuard
│       ├── interceptors/             JWT y errores
│       ├── interfaces/               Tipos de TypeScript
│       └── services/                 Acceso a la API
└── IA/                               Registro del uso de IA de cada miembro
```

---

## Puesta en marcha

### Requisitos
- JDK 25
- Maven (o el wrapper `mvnw` incluido)
- Node.js con npm, en una versión compatible con Angular 22
- PostgreSQL, solo para el perfil `prod`

### 1. Backend

```bash
cd oposiciones
./mvnw spring-boot:run
```

En Windows, `mvnw.cmd spring-boot:run`. También se puede ejecutar `OposicionesApplication` desde IntelliJ.

La API queda en **http://localhost:8080**. Por defecto arranca con el perfil `dev`: base de datos H2 en memoria y datos de prueba cargados.

### 2. Frontend

```bash
cd oposiciones-angular/oposiciones
npm install
ng serve
```

La web queda en **http://localhost:4200**. La URL de la API se configura en `src/environments/environment.ts` (`apiUrl`).

### Problemas habituales
- **"Port 8080 was already in use":** hay otra instancia de Spring abierta. En Windows, `netstat -ano | findstr :8080` y luego `taskkill /PID <pid> /F`.
- **La web muestra "Sin conexión":** el backend no está arrancado o la `apiUrl` no es correcta.
- **Cambios del backend que no aparecen:** reinicia Spring después de hacer `git pull`.

---

## Perfiles de configuración

| Perfil | Base de datos | Esquema | Uso |
|---|---|---|---|
| `dev` (por defecto) | H2 en memoria | `create-drop`: se crea al arrancar y se borra al parar | Desarrollo local, con datos de prueba |
| `prod` | PostgreSQL | `update` | Entrega o producción |

El perfil se elige con la variable `SPRING_PROFILES_ACTIVE`. En `prod`, los datos de conexión se leen de variables de entorno, nunca del fichero:

```bash
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://localhost:5432/oposiciones
DB_USER=postgres
DB_PASSWORD=********
```

---

## Usuarios de prueba

Los crea el `DataSeed` al arrancar con el perfil `dev`:

| Nombre | Email | Contraseña | Rol | Estado |
|---|---|---|---|---|
| Administrador | `admin@admin.com` | `Admin123!` | ADMIN | Activo |
| Usuario | `user@user.com` | `User123` | USER | Activo |
| Carlos Pérez | `carlos.perez@email.com` | `User1234!` | USER | Activo |
| Laura Gómez | `laura.gomez@email.com` | `User1234!` | USER | Inactivo (no puede entrar) |

El seed también carga etiquetas, preguntas con sus respuestas, tests y algunos exámenes ya enviados, para que haya datos en el historial y en las estadísticas.

---

## Roles y seguridad

- **Autenticación:** `POST /auth/login` devuelve un token JWT. La web lo guarda y lo manda en cada petición con la cabecera `Authorization: Bearer <token>`.
- **Sesión sin estado:** no hay sesión en el servidor; el filtro JWT identifica al usuario en cada petición.
- **Roles:**
  - **ADMIN:** gestiona usuarios, etiquetas, el banco de preguntas y los tests. También puede hacer exámenes.
  - **USER:** consulta el catálogo de tests, hace exámenes y simulacros, ve su historial, repasa sus fallos, consulta sus estadísticas y gestiona su perfil.
- **Control de acceso:** las reglas por URL están en `SecurityConfig` y, además, los métodos sensibles llevan `@PreAuthorize("hasRole('ADMIN')")` (con `@EnableMethodSecurity`).
- **"Solo mis datos":** realizaciones, respuestas y estadísticas usan siempre el usuario del token, nunca un id que llegue en la URL.
- **En la web:** `authGuard` protege las rutas privadas, `roleGuard` las de administrador, y el menú solo muestra las opciones de cada rol.
- **Códigos de error:**
  - **401:** sin login o con el token caducado. La web cierra la sesión y lleva al login.
  - **403:** no tienes permiso para esa operación. La web muestra un aviso.

---

## API REST

Todas las rutas necesitan token salvo las marcadas como públicas. Las respuestas paginadas usan este formato común:

```json
{ "content": [ ... ], "page": 0, "size": 10, "totalElements": 25, "totalPages": 3 }
```

### Autenticación (carril A)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | `/auth/login` | Inicia sesión y devuelve el JWT | Público |

### Usuarios (carril A)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/usuarios` | Lista de usuarios | ADMIN |
| GET | `/usuarios/{id}` | Detalle de un usuario | ADMIN |
| POST | `/usuarios` | Crear un usuario (registro) | ADMIN |
| PUT | `/usuarios/{id}` | Actualizar datos y rol | ADMIN |
| DELETE | `/usuarios/{id}` | Borrar un usuario | ADMIN |
| GET | `/usuarios/me` | Mi perfil | Autenticado |
| PUT | `/usuarios/me` | Actualizar mi perfil | Autenticado |
| PATCH | `/usuarios/me/password` | Cambiar mi contraseña | Autenticado |
| DELETE | `/usuarios/me` | Borrar mi cuenta | Autenticado |

### Etiquetas (carril A)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/etiquetas` | Lista de etiquetas | USER, ADMIN |
| GET | `/etiquetas/{id}` | Detalle | ADMIN |
| POST | `/etiquetas` | Crear | ADMIN |
| PUT | `/etiquetas/{id}` | Actualizar | ADMIN |
| DELETE | `/etiquetas/{id}` | Borrar | ADMIN |

### Preguntas y respuestas (carril B)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/preguntas?texto=&activa=&page=&size=&sort=` | Listado **paginado** con filtro por texto y estado | ADMIN |
| GET | `/preguntas/{id}` | Detalle con sus respuestas | ADMIN |
| POST | `/preguntas` | Crear (mínimo 2 respuestas y 1 correcta) → 201 | ADMIN |
| PUT | `/preguntas/{id}` | Actualizar enunciado y explicación | ADMIN |
| DELETE | `/preguntas/{id}` | Borrar → 204, o **409** si está en un test o ya se ha respondido | ADMIN |
| POST | `/preguntas/importacion` | Importar desde CSV o JSON (multipart, campo `fichero`); devuelve importadas y rechazos | ADMIN |
| GET | `/preguntas/{id}/respuestas` | Opciones de una pregunta | ADMIN |
| POST | `/preguntas/{id}/respuestas` | Añadir una opción → 201 | ADMIN |
| PUT | `/preguntas/{id}/respuestas/{rid}` | Editar una opción (siempre queda 1 correcta) | ADMIN |
| DELETE | `/preguntas/{id}/respuestas/{rid}` | Quitar una opción (quedan al menos 2 y 1 correcta) → 204 | ADMIN |
| GET | `/estadisticas/falladas?limite=10` | Mis preguntas más falladas | Autenticado |

Formato CSV para importar (separador `;`, opciones separadas por `|`, correctas indicadas por su posición):

```
enunciado;explicacion;opciones;correctas
¿Qué anotación marca la clave primaria?;@Id indica la clave primaria;@Id|@Key|@PrimaryKey;1
```

### Tests (carril C)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/tests` | Catálogo **paginado**, con filtro por etiqueta | USER, ADMIN |
| GET | `/tests/{id}` | Detalle de un test | USER, ADMIN |
| POST | `/tests` | Crear un test | ADMIN |
| PUT | `/tests/{id}` | Actualizar | ADMIN |
| DELETE | `/tests/{id}` | Borrar | ADMIN |
| GET | `/tests/{id}/preguntas` | Preguntas del test | USER, ADMIN |
| POST | `/tests/{id}/preguntas` | Añadir una pregunta al test | ADMIN |
| PUT | `/tests/{id}/preguntas/{pid}` | Cambiar orden o puntuación | ADMIN |
| DELETE | `/tests/{id}/preguntas/{pid}` | Quitar una pregunta del test | ADMIN |
| POST | `/tests/simulacro` | Generar un simulacro | USER, ADMIN |
| GET | `/estadisticas/etiquetas` | Mi nota media por etiqueta | Autenticado |
| GET | `/estadisticas/tests-por-semana` | Mi actividad semanal | Autenticado |

### Realizaciones (carril D)
| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | `/tests/{testId}/realizaciones` | Empezar un examen | USER, ADMIN |
| GET | `/realizaciones` | Mi historial **paginado** | USER, ADMIN |
| GET | `/realizaciones/{id}` | Detalle de un examen | USER, ADMIN |
| PUT | `/realizaciones/{id}/envio` | Enviar y corregir el examen | USER, ADMIN |
| DELETE | `/realizaciones/{id}` | Borrar un examen | USER, ADMIN |
| GET | `/realizaciones/{id}/repaso` | Repasar las preguntas falladas | USER, ADMIN |
| GET | `/realizaciones/{id}/respuestas` | Revisar mis respuestas | USER, ADMIN |
| POST | `/realizaciones/{id}/respuestas` | Guardar una respuesta | USER, ADMIN |
| PUT | `/realizaciones/{id}/respuestas/{preguntaId}` | Cambiar una respuesta | USER, ADMIN |
| DELETE | `/realizaciones/{id}/respuestas/{preguntaId}` | Dejar una pregunta en blanco | USER, ADMIN |
| GET | `/estadisticas/evolucion` | Evolución de mis notas | Autenticado |

---

## Gestión de errores

La API responde a todos los errores con **Problem Details (RFC 7807)**, desde un `GlobalExceptionHandler` común:

```json
{
  "type": "https://oposiciones.salesianos.edu/errores/conflicto",
  "title": "Conflicto",
  "status": 409,
  "detail": "La pregunta 5 está incluida en al menos un test y no se puede borrar",
  "timestamp": "2026-12-18T10:15:00Z"
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos no válidos (incluye una lista `errores` con `{campo, mensaje}`) o una regla de negocio incumplida |
| 401 | Sin login, token no válido o credenciales incorrectas |
| 403 | Sin permiso para la operación |
| 404 | El recurso no existe |
| 409 | Conflicto: recurso en uso o violación de integridad |

En la web, un interceptor convierte estos errores en mensajes legibles y los muestra como notificación. Las pantallas que enseñan el error ellas mismas lo desactivan con el token `SIN_AVISO_ERROR`.

---

## Aplicación web

| Ruta | Pantalla | Rol |
|---|---|---|
| `/login`, `/register` | Inicio de sesión y registro | Público |
| `/test`, `/test/:id` | Catálogo y detalle de tests | Todos |
| `/test/simulacro` | Generar un simulacro | Todos |
| `/examen/:testId` | Hacer un examen | Todos |
| `/historial`, `/historial/:id` | Historial y revisión de exámenes | Todos |
| `/repaso/:realizacionId` | Repasar las preguntas falladas | Todos |
| `/realizaciones` | Panel de estadísticas | Todos |
| `/perfil` | Mi perfil y cambio de contraseña | Todos |
| `/usuarios` | Gestión de usuarios | ADMIN |
| `/etiquetas`, `/etiquetas/nueva` | Gestión de etiquetas | ADMIN |
| `/preguntas`, `/preguntas/nueva`, `/preguntas/:id`, `/preguntas/:id/editar` | Banco de preguntas y sus opciones | ADMIN |
| `/preguntas/importar` | Importar preguntas desde CSV o JSON | ADMIN |
| `/test/nuevo`, `/test/:id/editar`, `/test/:id/preguntas` | Gestión de tests | ADMIN |

El **panel de estadísticas** reúne los gráficos de varios carriles: preguntas más falladas (B), nota media por etiqueta (C) y evolución de notas (D).

---

## Pruebas

### Backend
```bash
cd oposiciones
./mvnw test
```
Hay tests unitarios de servicios (Mockito), tests de controladores (MockMvc) y tests de integración con seguridad (`@SpringBootTest` y `@WithMockUser`). Estos últimos comprueban, por ejemplo, que un USER recibe 403 en las operaciones de administrador y que cada usuario solo ve sus propios datos.

### Frontend
```bash
cd oposiciones-angular/oposiciones
ng test
```
Para ejecutar solo una parte:
```bash
ng test --include "src/app/components/pregunta/**/*.spec.ts"
```
Los tests de Vitest necesitan el fichero `tsconfig.spec.json` en la raíz del proyecto Angular.

---

## Forma de trabajo

- **Ramas:**
  - `main`: versiones entregadas.
  - `develop`: integración.
  - Una rama por historia, con el formato `<nº issue>-hu-XX-<descripción>`.
- **Pull requests:** cada historia se integra en `develop` mediante una PR que revisa otro miembro del equipo. Si una PR toca ficheros de otro carril, se indica en la descripción.
- **Commits:** mensajes cortos con prefijo, por ejemplo `add: …` para funcionalidad nueva y `fix: …` para correcciones.
- **Planificación:** el reparto por días y carriles está en `IA/Todos/reparticionTareas_14_12_2026.md`, y las decisiones de equipo en `IA/Todos/Acta de reunion.md`.

---

## Uso de IA

La carpeta `IA/` recoge, para cada miembro, los prompts utilizados, las respuestas obtenidas y un log de trabajo diario.
