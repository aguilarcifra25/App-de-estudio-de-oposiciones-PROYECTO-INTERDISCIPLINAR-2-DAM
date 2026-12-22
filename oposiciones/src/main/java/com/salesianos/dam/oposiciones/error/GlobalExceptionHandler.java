package com.salesianos.dam.oposiciones.error;

import io.jsonwebtoken.JwtException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BASE_TYPE = "https://oposiciones.salesianos.edu/errores/";

    @ExceptionHandler(EntidadNoEncontradaException.class)
    public ProblemDetail handleNoEncontrada(EntidadNoEncontradaException ex) {
        return crear(HttpStatus.NOT_FOUND, "Recurso no encontrado", "no-encontrado", ex.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail handleConflicto(ConflictoException ex) {
        return crear(HttpStatus.CONFLICT, "Conflicto", "conflicto", ex.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail handleReglaNegocio(ReglaNegocioException ex) {
        return crear(HttpStatus.BAD_REQUEST, "Regla de negocio incumplida", "regla-negocio", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegridad(DataIntegrityViolationException ex) {
        return crear(HttpStatus.CONFLICT, "Conflicto de datos", "integridad",
                "La operación viola una restricción de integridad de los datos");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleCredenciales(BadCredentialsException ex) {
        return crear(HttpStatus.UNAUTHORIZED, "Credenciales no válidas", "credenciales",
                "Email o contraseña incorrectos");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleNoAutenticado(AuthenticationException ex) {
        return crear(HttpStatus.UNAUTHORIZED, "No autenticado", "no-autenticado",
                "Debes iniciar sesión para acceder a este recurso");
    }

    @ExceptionHandler(JwtException.class)
    public ProblemDetail handleTokenNoValido(JwtException ex) {
        return crear(HttpStatus.UNAUTHORIZED, "Sesión no válida", "token-no-valido",
                "La sesión ha caducado o no es válida. Vuelve a iniciar sesión");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccesoDenegado(AccessDeniedException ex) {
        return crear(HttpStatus.FORBIDDEN, "Acceso denegado", "acceso-denegado",
                "No tienes permiso para realizar esta operación");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = crear(HttpStatus.BAD_REQUEST, "Datos no válidos", "validacion",
                "Uno o más campos no son válidos");

        List<Map<String, String>> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of(
                        "campo", fe.getField(),
                        "mensaje", Objects.requireNonNullElse(fe.getDefaultMessage(), "Valor no válido")))
                .toList();

        problem.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problem);
    }

    private ProblemDetail crear(HttpStatus status, String titulo, String tipo, String detalle) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalle);
        problem.setTitle(titulo);
        problem.setType(URI.create(BASE_TYPE + tipo));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Solicitud incorrecta");
        return problem;
    }
}