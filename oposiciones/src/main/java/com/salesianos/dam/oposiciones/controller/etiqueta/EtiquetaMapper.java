package com.salesianos.dam.oposiciones.controller.etiqueta;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import org.springframework.stereotype.Component;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaResponse;

@Component
public class EtiquetaMapper {

    public Etiqueta toEntity(EtiquetaCreateRequest request) {
        Etiqueta etiqueta = new Etiqueta();
        etiqueta.setNombre(request.nombre().trim());
        etiqueta.setColor(request.color());
        return etiqueta;
    }

    public EtiquetaResponse toResponse(Etiqueta etiqueta) {
        return new EtiquetaResponse(etiqueta.getId(), etiqueta.getNombre(), etiqueta.getColor());
    }
}
