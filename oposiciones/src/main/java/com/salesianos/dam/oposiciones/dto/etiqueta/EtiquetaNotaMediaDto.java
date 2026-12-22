package com.salesianos.dam.oposiciones.dto.etiqueta;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record EtiquetaNotaMediaDto(
        Long etiquetaId,
        String etiqueta,
        BigDecimal notaMedia,
        Long numRealizaciones
) {
    public EtiquetaNotaMediaDto(Long etiquetaId, String etiqueta, Double notaMedia, Long numRealizaciones) {
        this(
                etiquetaId,
                etiqueta,
                notaMedia == null
                        ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.valueOf(notaMedia).setScale(2, RoundingMode.HALF_UP),
                numRealizaciones
        );
    }
}