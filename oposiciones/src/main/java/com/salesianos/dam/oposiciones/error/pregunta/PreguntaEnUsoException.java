package com.salesianos.dam.oposiciones.error.pregunta;

import com.salesianos.dam.oposiciones.error.ConflictoException;

public class PreguntaEnUsoException extends ConflictoException {

    public PreguntaEnUsoException(Long id) {
        super("La pregunta " + id + " está incluida en al menos un test y no se puede borrar");
    }

}