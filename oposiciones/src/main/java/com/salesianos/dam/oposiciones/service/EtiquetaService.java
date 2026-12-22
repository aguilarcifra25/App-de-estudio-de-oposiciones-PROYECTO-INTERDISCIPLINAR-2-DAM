package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.controller.etiqueta.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaCreateRequest;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaResponse;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaUpdateRequest;
import com.salesianos.dam.oposiciones.error.etiquetas.*;
import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.Test;
import com.salesianos.dam.oposiciones.repo.Test.TestRepository;
import com.salesianos.dam.oposiciones.repo.etiqueta.EtiquetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final EtiquetaMapper mapper;
    private final TestRepository testRepository;
    private final MessageSource messageSource;

    private String mensaje(String codigo, Object... args) {
        return messageSource.getMessage(codigo, args, Locale.getDefault());
    }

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
                .orElseThrow(() -> new EtiquetaNoEncontradaException(
                        mensaje("etiqueta.no-encontrada.id", id)
                ));
    }

    @Transactional
    public EtiquetaResponse crear(EtiquetaCreateRequest request) {
        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new EtiquetaDuplicadaException(
                    mensaje("etiqueta.duplicada", nombre)
            );
        }

        Etiqueta guardada = etiquetaRepository.save(mapper.toEntity(request));
        return mapper.toResponse(guardada);
    }

    @Transactional
    public EtiquetaResponse editar(Long id, EtiquetaUpdateRequest request) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new EtiquetaNoEncontradaException(
                        mensaje("etiqueta.no-encontrada.id", id)
                ));

        String nombre = request.nombre().trim();

        if (etiquetaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new EtiquetaDuplicadaException(
                    mensaje("etiqueta.duplicada.otra", nombre)
            );
        }

        etiqueta.setNombre(nombre);
        etiqueta.setColor(request.color() != null ? request.color().trim() : null);

        return mapper.toResponse(etiqueta);
    }

    @Transactional
    public void eliminar(Long id) {
        Etiqueta etiqueta = etiquetaRepository.findById(id)
                .orElseThrow(() -> new EtiquetaNoEncontradaException(
                        mensaje("etiqueta.no-encontrada.id", id)
                ));

        // Desvincula la etiqueta de todos los tests asociados
        List<Test> testsAsociados = testRepository.findByEtiquetasId(id);
        for (Test test : testsAsociados) {
            test.getEtiquetas().remove(etiqueta);
        }

        etiquetaRepository.delete(etiqueta);
    }
}