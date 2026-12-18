package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.*;
import com.salesianos.dam.oposiciones.error.TestConflictoException;
import com.salesianos.dam.oposiciones.error.TestNoEncontradoException;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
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

        test.setNombre(req.nombre().trim());
        test.setDescripcion(req.descripcion());
        test.setEtiquetas(etiquetas);

        Test guardado = testRepository.save(test);
        return TestResponse.of(guardado);
    }

    @Transactional
    public PreguntaTestResponse añadirPregunta(Long testId, PreguntaTestCreateRequest req) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new TestNoEncontradoException(testId));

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
    public List<PreguntaTestResponse> preguntasDelTest(Long testId) {
        if (!testRepository.existsById(testId)) {
            throw new TestNoEncontradoException(testId);
        }

        return preguntaTestRepository.findByTestIdOrderByOrdenAsc(testId).stream()
                .map(PreguntaTestResponse::of)
                .toList();
    }

    @Transactional
    public PreguntaTestResponse actualizarPregunta(Long testId, Long preguntaId, PreguntaTestActualizarDto req) {
        if (!testRepository.existsById(testId)) {
            throw new TestNoEncontradoException(testId);
        }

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
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new TestNoEncontradoException(testId));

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
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new TestNoEncontradoException(id));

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

<<<<<<< HEAD
    @Transactional(readOnly = true)
    public List<EtiquetaNotaMediaDto> notaMediaPorEtiqueta(Long usuarioId) {
        return estadisticasTestRepository.calcularNotaMediaPorEtiqueta(usuarioId, Estado.ENVIADA);
=======
    @Transactional
    public TestResponse crearSimulacro(SimulacroCrearDto req, Long usuarioId) {
        // 1. La etiqueta existe. Si no: 404
        Etiqueta etiqueta = etiquetaRepository.findById(req.etiquetaId())
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Etiqueta no encontrada con id: " + req.etiquetaId()));

        Usuario creador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Usuario creador no encontrado con id: " + usuarioId));

        // 2. Preguntas activas disponibles en tests con esa etiqueta (sin repetir)
        List<Pregunta> disponibles = new java.util.ArrayList<>(
                preguntaTestRepository.findPreguntasActivasByEtiquetaId(etiqueta.getId()));

        // 3. Comprobar disponibilidad
        if (req.numeroPreguntas() > disponibles.size()) {
            throw new IllegalArgumentException(
                    "Solo hay " + disponibles.size() + " preguntas disponibles para esta etiqueta.");
        }

        // 4. Elegir N al azar sin repetir
        java.util.Collections.shuffle(disponibles);
        List<Pregunta> seleccionadas = disponibles.subList(0, req.numeroPreguntas());

        // 5. Crear el Test y sus PreguntaTest (1 punto, orden 1..N)
        String nombre = "Simulacro " + etiqueta.getNombre() + " " + java.time.LocalDate.now();
        Test simulacro = Test.builder()
                .nombre(nombre)
                .descripcion("Simulacro generado automáticamente para la etiqueta " + etiqueta.getNombre())
                .activo(true)
                .creador(creador)
                .etiquetas(new HashSet<>(Set.of(etiqueta)))
                .build();

        int orden = 1;
        for (Pregunta pregunta : seleccionadas) {
            PreguntaTest linea = PreguntaTest.builder()
                    .pregunta(pregunta)
                    .puntuacion(java.math.BigDecimal.ONE)
                    .orden(orden++)
                    .build();
            simulacro.addPregunta(linea);
        }

        Test guardado = testRepository.save(simulacro);
        return TestResponse.of(guardado);
>>>>>>> dd92a59 (Simalacro)
    }

    @Transactional
    public TestResponse crearSimulacro(SimulacroCrearDto req, Long usuarioId) {
        // 1. La etiqueta existe. Si no: 404
        Etiqueta etiqueta = etiquetaRepository.findById(req.etiquetaId())
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Etiqueta no encontrada con id: " + req.etiquetaId()));

        Usuario creador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new TestNoEncontradoException(
                        "Usuario creador no encontrado con id: " + usuarioId));

        // 2. Preguntas activas disponibles en tests con esa etiqueta (sin repetir)
        List<Pregunta> disponibles = new ArrayList<>(
                preguntaTestRepository.findPreguntasActivasByEtiquetaId(etiqueta.getId()));

        // 3. Si numeroPreguntas > disponibles -> 400
        if (req.numeroPreguntas() > disponibles.size()) {
            throw new IllegalArgumentException(
                    "Solo hay " + disponibles.size() + " preguntas disponibles para esta etiqueta.");
        }

        // 4. Elegir N al azar sin repetir
        Collections.shuffle(disponibles);
        List<Pregunta> seleccionadas = disponibles.subList(0, req.numeroPreguntas());

        // 5. Crear el Test y sus PreguntaTest (1 punto, orden 1..N)
        String nombre = "Simulacro " + etiqueta.getNombre() + " " + LocalDate.now();
        Test simulacro = Test.builder()
                .nombre(nombre)
                .descripcion("Simulacro generado automáticamente para la etiqueta " + etiqueta.getNombre())
                .activo(true)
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
}