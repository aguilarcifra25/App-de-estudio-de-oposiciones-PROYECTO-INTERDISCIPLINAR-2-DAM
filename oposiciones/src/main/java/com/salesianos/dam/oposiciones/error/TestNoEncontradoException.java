package com.salesianos.dam.oposiciones.error;

public class TestNoEncontradoException extends EntidadNoEncontradaException{
    public TestNoEncontradoException(Long id){
        super("No se ha encontrado ningún test con id: " + id);
    }

    public TestNoEncontradoException(String mensaje){
        super(mensaje);
    }
}
