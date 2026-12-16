package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.controller.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.EtiquetaResponse;
import com.salesianos.dam.oposiciones.dto.EtiquetaUpdateRequest;
import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final EtiquetaMapper mapper;

    @Transactional(readOnly = true)
    public List<EtiquetaResponse> listar(String nombre) {
        List<Etiqueta> etiquetas = (nombre != null && !nombre.isBlank())
                ? etiquetaRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(nombre.trim())
                : etiquetaRepository.findAllByOrderByNombreAsc();

        return etiquetas.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EtiquetaResponse buscarPorId(Long id) {
        return etiquetaRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));
    }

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

    @Transactional
    public EtiquetaResponse editar(Long id, EtiquetaUpdateRequest request) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));

        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otra etiqueta con el nombre '" + nombre + "'");
        }

        etiqueta.setNombre(nombre);
        etiqueta.setColor(request.color() != null ? request.color().trim() : null);

        return mapper.toResponse(etiqueta);
    }

    @Transactional
    public void eliminar(Long id) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se ha encontrado ninguna etiqueta con el id " + id));

        etiquetaRepository.delete(etiqueta);
    }
}