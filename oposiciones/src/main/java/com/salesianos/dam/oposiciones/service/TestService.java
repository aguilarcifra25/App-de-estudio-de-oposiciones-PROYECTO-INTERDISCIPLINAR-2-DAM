package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.*;
import com.salesianos.dam.oposiciones.dto.PreguntaTest.*;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.dto.test.*;
import com.salesianos.dam.oposiciones.error.test.TestConflictoException;
import com.salesianos.dam.oposiciones.error.test.TestNoEncontradoException;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import com.salesianos.dam.oposiciones.repo.Test.EstadisticasTestRepository;
import com.salesianos.dam.oposiciones.repo.Test.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.Test.TestRepository;
import com.salesianos.dam.oposiciones.repo.etiqueta.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;
    private final PreguntaTestRepository preguntaTestRepository;
    private final EstadisticasTestRepository estadisticasTestRepository;

    @Transactional
    public TestResponse crearTest(CreateTestRequest req) {
        Usuario creador = usuarioRepository.findByEmail("admin@salesianos.edu")
                .orElseGet(() -> usuarioRepository.findById(1L)
                        .orElseThrow(() -> new EntityNotFoundException("Usuario creador no encontrado")));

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
    public PageResponse<TestResumenResponse> listarCatalogo(Long etiquetaId, Long usuarioId, Pageable pageable) {
        Page<Test> pagina = (etiquetaId != null)
                ? testRepository.findCatalogoVisiblePorEtiqueta(usuarioId, etiquetaId, pageable)
                : testRepository.findCatalogoVisible(usuarioId, pageable);

        Page<TestResumenResponse> dtoPage = pagina.map(TestResumenResponse::of);
        return PageResponse.of(dtoPage);
    }

    @Transactional(readOnly = true)
    public TestDetalleResponse obtenerDetalle(Long id, Long usuarioId) {
        Test test = testRepository.findDetalleActivoById(id)
                .filter(t -> esVisiblePara(t, usuarioId))
                .orElseThrow(() -> new TestNoEncontradoException(id));
        return TestDetalleResponse.of(test);
    }

    /** Un simulacro solo es visible para su creador; el resto de tests, para todos. */
    public static boolean esVisiblePara(Test test, Long usuarioId) {
        return !test.isSimulacro() || test.getCreador().getId().equals(usuarioId);
    }

    /** Para operaciones de gestión (ADMIN): los simulacros personales no se gestionan desde aquí. */
    private Test buscarGestionable(Long id) {
        return testRepository.findById(id)
                .filter(t -> !t.isSimulacro())
                .orElseThrow(() -> new TestNoEncontradoException(id));
    }

    @Transactional
    public TestResponse update(Long id, TestUpdateRequest req) {
        Test test = buscarGestionable(id);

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

        test.setNombre(req.nombre().trim());
        test.setDescripcion(req.descripcion());
        test.setEtiquetas(etiquetas);

        Test guardado = testRepository.save(test);
        return TestResponse.of(guardado);
    }

    @Transactional
    public PreguntaTestResponse añadirPregunta(Long testId, PreguntaTestCreateRequest req) {
        Test test = buscarGestionable(testId);

        // TODO (Carril D): Cuando añadan existsByTestId(Long testId) en RealizacionRepository, descomentar:
        // if (realizacionRepository.existsByTestId(testId)) {
        //     throw new TestConflictoException("No se pueden añadir preguntas a un test que ya tiene realizaciones");
        // }

        Pregunta pregunta = preguntaRepository.findById(req.preguntaId())
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Pregunta no encontrada con id: " + req.preguntaId()));

        if (preguntaTestRepository.existsByTestIdAndPreguntaId(testId, req.preguntaId())) {
            throw new TestConflictoException("La pregunta ya está incluida en este test");
        }

        PreguntaTest preguntaTest = PreguntaTest.builder()
                .pregunta(pregunta)
                .puntuacion(req.puntuacion())
                .orden(req.orden())
                .build();

        test.addPregunta(preguntaTest);
        PreguntaTest guardada = preguntaTestRepository.save(preguntaTest);

        return PreguntaTestResponse.of(guardada);
    }

    @Transactional(readOnly = true)
    public List<PreguntaTestResponse> preguntasDelTest(Long testId, Long usuarioId) {
        testRepository.findById(testId)
                .filter(t -> esVisiblePara(t, usuarioId))
                .orElseThrow(() -> new TestNoEncontradoException(testId));

        return preguntaTestRepository.findByTestIdOrderByOrdenAsc(testId).stream()
                .map(PreguntaTestResponse::of)
                .toList();
    }

    @Transactional
    public PreguntaTestResponse actualizarPregunta(Long testId, Long preguntaId, PreguntaTestActualizarDto req) {
        buscarGestionable(testId);

        PreguntaTest preguntaTest = preguntaTestRepository.findByTestIdAndPreguntaId(testId, preguntaId)
                .orElseThrow(() -> new TestNoEncontradoException(
                        "La pregunta con id " + preguntaId + " no pertenece al test con id " + testId));

        // TODO (Carril D): Cuando añadan existsByTestId(Long testId) en RealizacionRepository, descomentar:
        // if (realizacionRepository.existsByTestId(testId)) {
        //     throw new TestConflictoException("No se pueden modificar preguntas de un test que ya tiene realizaciones");
        // }

        if (preguntaTestRepository.existsByTestIdAndOrdenAndPreguntaIdNot(testId, req.orden(), preguntaId)) {
            throw new TestConflictoException("Ya existe otra pregunta en el test con el orden " + req.orden());
        }

        preguntaTest.setPuntuacion(req.puntuacion());
        preguntaTest.setOrden(req.orden());

        PreguntaTest guardada = preguntaTestRepository.save(preguntaTest);
        return PreguntaTestResponse.of(guardada);
    }

    @Transactional
    public void quitarPregunta(Long testId, Long preguntaId) {
        Test test = buscarGestionable(testId);

        PreguntaTest preguntaTest = preguntaTestRepository.findByTestIdAndPreguntaId(testId, preguntaId)
                .orElseThrow(() -> new TestNoEncontradoException(
                        "La pregunta con id " + preguntaId + " no pertenece al test con id " + testId));

        // TODO (Carril D): Cuando añadan existsByTestId(Long testId) en RealizacionRepository, descomentar:
        // if (realizacionRepository.existsByTestId(testId)) {
        //     throw new TestConflictoException("No se pueden quitar preguntas de un test que ya tiene realizaciones");
        // }

        test.removePregunta(preguntaTest);
    }

    @Transactional
    public void eliminar(Long id) {
        Test test = buscarGestionable(id);

        // TODO (Carril D): Cuando añadan existsByTestId(Long testId) en RealizacionRepository, descomentar:
        // if (realizacionRepository.existsByTestId(id)) {
        //     if (test.isActivo()) {
        //         test.setActivo(false);
        //         testRepository.save(test);
        //     }
        //     return;
        // }

        testRepository.delete(test);
    }

    @Transactional(readOnly = true)
    public List<EtiquetaNotaMediaDto> notaMediaPorEtiqueta(Long usuarioId) {
        return estadisticasTestRepository.calcularNotaMediaPorEtiqueta(usuarioId, Estado.ENVIADA);
    }

    @Transactional
    public TestResponse crearSimulacro(SimulacroCrearDto req, Long usuarioId) {
        Etiqueta etiqueta = etiquetaRepository.findById(req.etiquetaId())
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Etiqueta no encontrada con id: " + req.etiquetaId()));

        Usuario creador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Usuario creador no encontrado con id: " + usuarioId));

        List<Pregunta> disponibles = new ArrayList<>(
                preguntaTestRepository.findPreguntasActivasByEtiquetaId(etiqueta.getId()));

        if (req.numeroPreguntas() > disponibles.size()) {
            throw new IllegalArgumentException(
                    "Solo hay " + disponibles.size() + " preguntas disponibles para esta etiqueta.");
        }

        Collections.shuffle(disponibles);
        List<Pregunta> seleccionadas = disponibles.subList(0, req.numeroPreguntas());

        String nombre = "Simulacro " + etiqueta.getNombre() + " " + LocalDate.now();
        Test simulacro = Test.builder()
                .nombre(nombre)
                .descripcion("Simulacro generado automáticamente para la etiqueta " + etiqueta.getNombre())
                .activo(true)
                .simulacro(true)
                .creador(creador)
                .etiquetas(new HashSet<>(Set.of(etiqueta)))
                .build();

        int orden = 1;
        for (Pregunta pregunta : seleccionadas) {
            PreguntaTest linea = PreguntaTest.builder()
                    .pregunta(pregunta)
                    .puntuacion(BigDecimal.ONE)
                    .orden(orden++)
                    .build();
            simulacro.addPregunta(linea);
        }

        Test guardado = testRepository.save(simulacro);
        return TestResponse.of(guardado);
    }

    @Transactional(readOnly = true)
    public List<TestsPorSemanaDto> obtenerTestsPorSemana(Long usuarioId, int semanas) {
        Instant desde = Instant.now().minus(semanas * 7L, ChronoUnit.DAYS);
        return estadisticasTestRepository.obtenerTestsPorSemana(
                usuarioId,
                Estado.ENVIADA.name(),
                desde
        );
    }
}