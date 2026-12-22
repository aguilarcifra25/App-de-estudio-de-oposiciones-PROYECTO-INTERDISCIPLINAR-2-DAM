package com.salesianos.dam.oposiciones.error.usuario;

import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;
import com.salesianos.dam.oposiciones.error.ReglaNegocioException;

public class RespuestaUsuarioReglaException
        extends ReglaNegocioException {

    public RespuestaUsuarioReglaException(String mensaje) {
        super(mensaje);
    }

    public static class UsuarioIdNoEncontradoException
            extends EntidadNoEncontradaException {

        public UsuarioIdNoEncontradoException(String mensaje) {
            super(mensaje);
        }
    }
}