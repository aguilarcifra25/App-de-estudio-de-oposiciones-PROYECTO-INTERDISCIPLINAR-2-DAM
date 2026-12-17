package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.CreateTestRequest;
import com.salesianos.dam.oposiciones.dto.TestResponse;
import com.salesianos.dam.oposiciones.dto.TestUpdateRequest;
import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Test;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.TestRepository;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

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
                throw new EntityNotFoundException("Alguna de las etiquetas indicadas no existe");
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

    @Transactional
    public TestResponse update(Long id, TestUpdateRequest req) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Test no encontrado con id: " + id));
        Set<Etiqueta> etiquetas = new HashSet<>();
        if (req.etiquetaIds() != null && !req.etiquetaIds().isEmpty()) {
            etiquetas.addAll(etiquetaRepository.findAllById(req.etiquetaIds()));
            if (etiquetas.size() != req.etiquetaIds().size()) {
                throw new EntityNotFoundException("Alguna de las etiquetas indicadas no existe");
            }
        }

        test.setNombre(req.nombre().trim());
        test.setDescripcion(req.descripcion());
        test.setEtiquetas(etiquetas);

        Test guardado = testRepository.save(test);
        return TestResponse.of(guardado);
    }
}