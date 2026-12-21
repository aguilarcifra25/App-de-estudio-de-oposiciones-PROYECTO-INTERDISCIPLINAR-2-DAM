package com.salesianos.dam.oposiciones.error.etiquetas;

import com.salesianos.dam.oposiciones.error.ConflictoException;

public class EtiquetaDuplicadaException extends ConflictoException {
    public EtiquetaDuplicadaException(String message) {
        super(message);
    }
}