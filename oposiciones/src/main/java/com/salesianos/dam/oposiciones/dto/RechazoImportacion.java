package com.salesianos.dam.oposiciones.dto;

public record RechazoImportacion(
        int fila,
        String enunciado,
        String motivo
) {
}