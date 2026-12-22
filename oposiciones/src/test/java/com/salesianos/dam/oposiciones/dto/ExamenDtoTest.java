package com.salesianos.dam.oposiciones.dto;

import com.salesianos.dam.oposiciones.dto.test.OpcionExamenDto;
import com.salesianos.dam.oposiciones.model.Respuesta;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ExamenDtoTest {

    @Test
    void laOpcionDelExamenNoRevelaSiEsCorrecta() {
        Respuesta respuesta = Respuesta.builder()
                .id(1L)
                .texto("Madrid")
                .correcta(true)
                .build();

        OpcionExamenDto dto = OpcionExamenDto.from(respuesta);

        assertEquals(1L, dto.id());
        assertEquals("Madrid", dto.texto());
        assertFalse(dto.toString().contains("correcta"));
    }
}