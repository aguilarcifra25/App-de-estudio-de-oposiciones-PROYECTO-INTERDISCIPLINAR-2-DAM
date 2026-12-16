package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.*;
import com.salesianos.dam.oposiciones.error.EntidadNoEncontradaException;
import com.salesianos.dam.oposiciones.error.TestNoEncontradoException;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.TestRepository;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TestService {

    private final TestRepository testRepository;
    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;

    public PageResponse<TestResumenResponse> listarCatalogo(Long etiquetaId, Pageable pageable) {
        Page<TestResumenResponse> page = testRepository
                .findCatalogoActivos(etiquetaId, pageable)
                .map(this::toResumenResponse);

        return PageResponse.of(page);
    }

    public TestDetalleResponse obtenerDetalle(Long id) {
        Test test = testRepository.findDetalleActivoById(id)
                .orElseThrow(() -> new TestNoEncontradoException(id));

        return toDetalleResponse(test);
    }

    @Transactional
    public TestDetalleResponse crearTest(CrearTestRequest request) {
        Usuario creador = usuarioRepository.findById(request.creadorId())
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el usuario con id: " + request.creadorId()) {});

        Set<Etiqueta> etiquetas = new HashSet<>();
        if (request.etiquetaIds() != null && !request.etiquetaIds().isEmpty()) {
            etiquetas.addAll(etiquetaRepository.findAllById(request.etiquetaIds()));
        }

        Test test = Test.builder()
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .creador(creador)
                .etiquetas(etiquetas)
                .activo(true)
                .build();

        for (PreguntaTestRequest item : request.preguntas()) {
            Pregunta pregunta = preguntaRepository.findById(item.preguntaId())
                    .orElseThrow(() -> new EntidadNoEncontradaException("No existe la pregunta con id: " + item.preguntaId()) {});

            PreguntaTest linea = PreguntaTest.builder()
                    .pregunta(pregunta)
                    .puntuacion(item.puntuacion())
                    .orden(item.orden())
                    .build();

            test.addPregunta(linea);
        }

        Test guardado = testRepository.save(test);
        return toDetalleResponse(guardado);
    }

    private TestResumenResponse toResumenResponse(Test test) {
        List<String> etiquetas = test.getEtiquetas().stream()
                .map(Etiqueta::getNombre)
                .sorted()
                .toList();

        return new TestResumenResponse(
                test.getId(),
                test.getNombre(),
                test.getDescripcion(),
                etiquetas
        );
    }

    private TestDetalleResponse toDetalleResponse(Test test) {
        List<String> etiquetas = test.getEtiquetas().stream()
                .map(Etiqueta::getNombre)
                .sorted()
                .toList();

        List<PreguntaTestResponse> preguntas = test.getPreguntas().stream()
                .sorted(Comparator.comparing(PreguntaTest::getOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(pt -> new PreguntaTestResponse(
                        pt.getPregunta().getId(),
                        pt.getPregunta().getEnunciado(),
                        pt.getPuntuacion(),
                        pt.getOrden()
                ))
                .toList();

        return new TestDetalleResponse(
                test.getId(),
                test.getNombre(),
                test.getDescripcion(),
                etiquetas,
                preguntas
        );
    }
}