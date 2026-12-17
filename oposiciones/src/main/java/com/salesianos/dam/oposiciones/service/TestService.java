package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.*;
import com.salesianos.dam.oposiciones.error.TestNoEncontradoException;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;

    @Transactional
    public TestResponse crearTest(CreateTestRequest req) {
        // Usuario creador por defecto (cargado en DataSeed)
        Usuario creador = usuarioRepository.findByEmail("admin@salesianos.edu")
                .orElseGet(() -> usuarioRepository.findById(1L)
                        .orElseThrow(() -> new EntityNotFoundException("Usuario creador no encontrado")));

        // Recuperar etiquetas si se han enviado IDs
        Set<Etiqueta> etiquetas = new HashSet<>();
        if (req.etiquetaIds() != null && !req.etiquetaIds().isEmpty()) {
            etiquetas.addAll(etiquetaRepository.findAllById(req.etiquetaIds()));
            if (etiquetas.size() != req.etiquetaIds().size()) {
                throw new TestNoEncontradoException("Alguna de las etiquetas indicadas no existe");
            }
        }

        Test test = Test.builder()
                .nombre(req.nombre().trim())
                .descripcion(req.descripcion())
                .creador(creador)
                .etiquetas(etiquetas)
                .build();

        // Asociar preguntas mediante el helper addPregunta de Test
        if (req.preguntas() != null) {
            for (CreateTestRequest.LineaPreguntaRequest item : req.preguntas()) {
                Pregunta pregunta = preguntaRepository.findById(item.preguntaId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Pregunta no encontrada con id: " + item.preguntaId()));

                PreguntaTest linea = PreguntaTest.builder()
                        .pregunta(pregunta)
                        .puntuacion(item.puntuacion())
                        .orden(item.orden())
                        .build();

                test.addPregunta(linea);
            }
        }

        Test guardado = testRepository.save(test);
        return TestResponse.of(guardado);
    }

    @Transactional(readOnly = true)
    public PageResponse<TestResumenResponse> listarCatalogo(Long etiquetaId, Pageable pageable) {
        Page<Test> pagina = (etiquetaId != null)
                ? testRepository.findByActivoTrueAndEtiquetasId(etiquetaId, pageable)
                : testRepository.findByActivoTrue(pageable);

        Page<TestResumenResponse> dtoPage = pagina.map(TestResumenResponse::of);
        return PageResponse.of(dtoPage);
    }

    @Transactional(readOnly = true)
    public TestDetalleResponse obtenerDetalle(Long id) {
        Test test = testRepository.findDetalleActivoById(id)
                .orElseThrow(() -> new TestNoEncontradoException(id));
        return TestDetalleResponse.of(test);
    }
    @Transactional
    public TestResponse update(Long id, TestUpdateRequest req) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new TestNoEncontradoException(id));

        Set<Etiqueta> etiquetas = new HashSet<>();
        if (req.etiquetaIds() != null && !req.etiquetaIds().isEmpty()) {
            Set<Long> idsUnicos = req.etiquetaIds().stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            etiquetas.addAll(etiquetaRepository.findAllById(idsUnicos));
            if (etiquetas.size() != idsUnicos.size()) {
                throw new TestNoEncontradoException("Alguna de las etiquetas indicadas no existe");
            }
        }

        // Solo se actualizan nombre, descripcion y etiquetas
        // NO se tocan id, creador, fechaCreacion, activo ni preguntas
        test.setNombre(req.nombre().trim());
        test.setDescripcion(req.descripcion());
        test.setEtiquetas(etiquetas);

        Test guardado = testRepository.save(test);
        return TestResponse.of(guardado);
    }
}