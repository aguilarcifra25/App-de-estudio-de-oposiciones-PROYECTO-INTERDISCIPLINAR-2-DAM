package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor   // Lombok; si no lo usáis, haced el constructor a mano
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final EtiquetaMapper mapper;

    @Transactional
    public EtiquetaResponse crear(EtiquetaCreateRequest request) {
        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una etiqueta con el nombre '" + nombre + "'");
        }

        Etiqueta guardada = etiquetaRepository.save(mapper.toEntity(request));
        return mapper.toResponse(guardada);
    }
}
