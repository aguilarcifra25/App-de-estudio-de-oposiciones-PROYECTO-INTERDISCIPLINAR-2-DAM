package com.salesianos.dam.oposiciones.error.realizacion;

import com.salesianos.dam.oposiciones.error.ReglaNegocioException;

public class RespuestasNoValidasException extends ReglaNegocioException {

    public RespuestasNoValidasException(String mensaje) {
        super(mensaje);
    }

    public static RespuestasNoValidasException minimoDos() {
        return new RespuestasNoValidasException("Una pregunta debe tener al menos 2 respuestas");
    }

    public static RespuestasNoValidasException sinCorrecta() {
        return new RespuestasNoValidasException("Una pregunta debe tener al menos 1 respuesta correcta");
    }

    public static RespuestasNoValidasException unicaCorrecta() {
        return new RespuestasNoValidasException("No se puede desmarcar la única respuesta correcta de la pregunta");
    }

    public static RespuestasNoValidasException borrarDejaMenosDeDos() {
        return new RespuestasNoValidasException("No se puede borrar: la pregunta debe conservar al menos 2 respuestas");
    }

    public static RespuestasNoValidasException borrarUnicaCorrecta() {
        return new RespuestasNoValidasException("No se puede borrar la única respuesta correcta de la pregunta");
    }
}