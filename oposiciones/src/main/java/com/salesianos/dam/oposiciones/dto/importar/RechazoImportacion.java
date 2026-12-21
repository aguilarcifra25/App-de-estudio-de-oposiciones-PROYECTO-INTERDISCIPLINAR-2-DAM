package com.salesianos.dam.oposiciones.dto.importar;

public record RechazoImportacion(
        int fila,
        String enunciado,
        String motivo
) {
}