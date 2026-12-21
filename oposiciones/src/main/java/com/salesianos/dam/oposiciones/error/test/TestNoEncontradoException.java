package com.salesianos.dam.oposiciones.error.test;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;

public class TestNoEncontradoException extends EntidadNoEncontradaException {
    public TestNoEncontradoException(Long id){
        super("No se ha encontrado ningún test con id: " + id);
    }

    public TestNoEncontradoException(String mensaje){
        super(mensaje);
    }
}
