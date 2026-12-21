package com.salesianos.dam.oposiciones.dto.test;

import com.salesianos.dam.oposiciones.model.Respuesta;

// Lo que ve el usuario durante el examen: NO tiene el campo "correcta"
public record OpcionExamenDto(Long id, String texto) {
    public static OpcionExamenDto from(Respuesta r) {
        return new OpcionExamenDto(r.getId(), r.getTexto());
    }
}
