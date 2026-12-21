# Corregir el usuario del historial

**Alumno** Alvaro Sánchez  
**Fecha de referencia** 18 de diciembre de 2026

## Contexto y objetivo

Corregir el usuario del historial en el carril D de OpoBase. Proyecto de 2.º DAM con Spring Boot y Angular.

## Prompt formulado

Revisar por qué dos cuentas muestran el mismo historial. Localizar los identificadores provisionales, obtener la identidad desde Spring Security y reutilizar UsuarioService.buscarPorEmail para aplicar el ID autenticado a las operaciones de realizaciones y respuestas.

## Resultado documentado

Se sustituyó el ID fijo por el usuario obtenido de la autenticación. Los registros antiguos conservan su propietario original.

## Comprobación propuesta

Consultar el historial con dos cuentas, borrar una realización propia y revisar un examen enviado.

## Respuesta

La respuesta explica la solución con fragmentos del proyecto registrados en Git. Los métodos se incorporan a sus clases existentes; los archivos compartidos pueden contener otras historias.

### RealizacionController.java

Obtiene el identificador desde el usuario autenticado y evita utilizar un ID fijo.

Código del proyecto en el commit a09efd7.

```java
    private Long usuarioActualId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return usuarioService.buscarPorEmail(email).id();
    }
```

### RespuestaUsuarioController.java

Obtiene el identificador desde el usuario autenticado y evita utilizar un ID fijo.

Código del proyecto en el commit a09efd7.

```java
                usuarioActualId(),
                preguntaId,
                request
        );

        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/realizaciones/{realizacionId}
```
