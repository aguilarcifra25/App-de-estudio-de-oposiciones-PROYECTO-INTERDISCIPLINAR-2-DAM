package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.*;
import com.salesianos.dam.oposiciones.error.RealizacionNoEncontradaException;
import com.salesianos.dam.oposiciones.error.RealizacionYaEnviadaException;
import com.salesianos.dam.oposiciones.error.TestNoEncontradoException;
import com.salesianos.dam.oposiciones.error.UsuarioIdNoEncontradoException;
import com.salesianos.dam.oposiciones.error.TestConflictoException;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.RespuestaUsuarioRepository;
import com.salesianos.dam.oposiciones.repo.TestRepository;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RealizacionService {

    private final RealizacionRepository realizacionRepository;
    private final TestRepository testRepository;
    private final PreguntaTestRepository preguntaTestRepository;
    private final UsuarioRepository usuarioRepository;
    private final RespuestaUsuarioRepository respuestaUsuarioRepository;
    private final MessageSource messageSource;

    private String mensaje(String codigo) {
        return messageSource.getMessage(
                codigo,
                null,
                Locale.getDefault()
        );
    }

    @Transactional
    public RealizacionDetalleDto crear(Long testId, Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioIdNoEncontradoException(
                        mensaje("usuario.no-encontrado")
                ));

        Test test = testRepository.findById(testId)
                .filter(Test::isActivo)
                .filter(t -> TestService.esVisiblePara(t, usuarioId))
                .orElseThrow(() -> new TestNoEncontradoException(
                        mensaje("test.no-encontrado")
                ));

        List<PreguntaTest> preguntas = preguntaTestRepository
                .findExamenByTestId(testId)
                .stream()
                .filter(pt -> pt.getPregunta().isActiva())
                .toList();

        if (preguntas.isEmpty()) {
            throw new TestConflictoException(
                    mensaje("realizacion.test.sin-preguntas")
            );
        }

        BigDecimal puntuacionMaxima = preguntas.stream()
                .map(PreguntaTest::getPuntuacion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Realizacion realizacion = Realizacion.builder()
                .usuario(usuario)
                .test(test)
                .puntuacionMaxima(puntuacionMaxima)
                .build();

        realizacionRepository.saveAndFlush(realizacion);

        return RealizacionDetalleDto.from(realizacion, preguntas);
    }

    @Transactional
    public RealizacionDto enviar(Long realizacionId, Long usuarioId) {

        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new RealizacionNoEncontradaException(
                        mensaje("realizacion.no-encontrada")
                ));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new RealizacionYaEnviadaException(
                    mensaje("realizacion.ya-enviada")
            );
        }

        List<PreguntaTest> preguntas = preguntaTestRepository
                .findExamenByTestId(realizacion.getTest().getId())
                .stream()
                .filter(pt -> pt.getPregunta().isActiva())
                .toList();

        BigDecimal puntuacionTotal = BigDecimal.ZERO;

        for (PreguntaTest preguntaTest : preguntas) {

            Long preguntaId = preguntaTest.getPregunta().getId();

            Set<Long> opcionesCorrectas = preguntaTest.getPregunta()
                    .getRespuestas()
                    .stream()
                    .filter(Respuesta::isActiva)
                    .filter(Respuesta::isCorrecta)
                    .map(Respuesta::getId)
                    .collect(Collectors.toSet());

            var respuestaUsuario = respuestaUsuarioRepository
                    .findByRealizacionIdAndPreguntaId(
                            realizacionId,
                            preguntaId
                    );

            Set<Long> opcionesMarcadas = respuestaUsuario
                    .map(respuesta -> respuesta.getOpciones()
                            .stream()
                            .map(Respuesta::getId)
                            .collect(Collectors.toSet()))
                    .orElse(Set.of());

            boolean acertada = respuestaUsuario.isPresent()
                    && !opcionesCorrectas.isEmpty()
                    && opcionesMarcadas.equals(opcionesCorrectas);

            BigDecimal puntos = acertada
                    ? preguntaTest.getPuntuacion()
                    : BigDecimal.ZERO;

            if (respuestaUsuario.isPresent()) {
                respuestaUsuario.get().setAcertada(acertada);
                respuestaUsuario.get().setPuntos(puntos);
            }

            puntuacionTotal = puntuacionTotal.add(puntos);
        }

        realizacion.setPuntuacionObtenida(puntuacionTotal);
        realizacion.setFechaEnvio(Instant.now());
        realizacion.setEstado(Estado.ENVIADA);

        realizacionRepository.save(realizacion);

        return RealizacionDto.from(realizacion);
    }

    @Transactional(readOnly = true)
    public PageResponse<RealizacionDto> listar(
            Long usuarioId,
            Estado estado,
            Long testId,
            Instant desde,
            Instant hasta,
            int page,
            int size
    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "fechaInicio")
        );

        PredicateSpecification<Realizacion> spec =
                (from, cb) -> cb.equal(
                        from.get("usuario").get("id"),
                        usuarioId
                );

        if (estado != null) {
            spec = spec.and((from, cb) ->
                    cb.equal(from.get("estado"), estado)
            );
        }

        if (testId != null) {
            spec = spec.and((from, cb) ->
                    cb.equal(from.get("test").get("id"), testId)
            );
        }

        if (desde != null) {
            spec = spec.and((from, cb) ->
                    cb.greaterThanOrEqualTo(
                            from.get("fechaInicio"),
                            desde
                    )
            );
        }

        if (hasta != null) {
            spec = spec.and((from, cb) ->
                    cb.lessThanOrEqualTo(
                            from.get("fechaInicio"),
                            hasta
                    )
            );
        }

        Page<RealizacionDto> realizaciones =
                realizacionRepository.findBy(spec, pageable)
                        .map(RealizacionDto::from);

        return PageResponse.of(realizaciones);
    }

    @Transactional(readOnly = true)
    public RealizacionDetalleDto detalle(
            Long realizacionId,
            Long usuarioId
    ) {

        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new RealizacionNoEncontradaException(
                        mensaje("realizacion.no-encontrada")
                ));

        List<PreguntaTest> preguntas = preguntaTestRepository
                .findExamenByTestId(realizacion.getTest().getId());

        return RealizacionDetalleDto.from(realizacion, preguntas);
    }

    @Transactional
    public void borrar(Long realizacionId, Long usuarioId) {

        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new RealizacionNoEncontradaException(
                        mensaje("realizacion.no-encontrada")
                ));

        realizacionRepository.delete(realizacion);
    }

    @Transactional(readOnly = true)
    public List<RepasoPreguntaDto> repasar(
            Long realizacionId,
            Long usuarioId
    ) {

        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new RealizacionNoEncontradaException(
                        mensaje("realizacion.no-encontrada")
                ));

        if (realizacion.getEstado() != Estado.ENVIADA) {
            throw new RealizacionYaEnviadaException(
                    mensaje("realizacion.repaso.no-enviada")
            );
        }

        Set<Long> acertadas = respuestaUsuarioRepository
                .findByRealizacionId(realizacionId)
                .stream()
                .filter(r -> Boolean.TRUE.equals(r.getAcertada()))
                .map(r -> r.getPregunta().getId())
                .collect(Collectors.toSet());

        return preguntaTestRepository
                .findExamenByTestId(realizacion.getTest().getId())
                .stream()
                .map(PreguntaTest::getPregunta)
                .filter(Pregunta::isActiva)
                .filter(pregunta -> !acertadas.contains(pregunta.getId()))
                .map(RepasoPreguntaDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EvolucionNotaDto> evolucion(Long usuarioId) {

        return realizacionRepository
                .findByUsuarioIdAndEstadoOrderByFechaEnvioAsc(
                        usuarioId,
                        Estado.ENVIADA
                )
                .stream()
                .map(EvolucionNotaDto::from)
                .toList();
    }

}