package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioDto;
import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.error.realizacion.RealizacionNoEncontradaException;
import com.salesianos.dam.oposiciones.error.realizacion.RealizacionYaEnviadaException;
import com.salesianos.dam.oposiciones.error.usuario.RespuestaUsuarioDuplicadaException;
import com.salesianos.dam.oposiciones.error.usuario.RespuestaUsuarioNoEncontradaException;
import com.salesianos.dam.oposiciones.error.usuario.RespuestaUsuarioReglaException;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import com.salesianos.dam.oposiciones.repo.Test.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.usuario.RespuestaUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RespuestaUsuarioService {

    private final RealizacionRepository realizacionRepository;
    private final RespuestaUsuarioRepository respuestaUsuarioRepository;
    private final PreguntaTestRepository preguntaTestRepository;
    private final RespuestaRepository respuestaRepository;
    private final MessageSource messageSource;

    private String mensaje(String codigo) {
        return messageSource.getMessage(
                codigo,
                null,
                Locale.getDefault()
        );
    }

    @Transactional
    public RespuestaUsuarioDto crear(
            Long realizacionId,
            Long usuarioId,
            RespuestaUsuarioCreateRequest request
    ) {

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

        PreguntaTest preguntaTest = preguntaTestRepository
                .findByTestIdAndPreguntaId(
                        realizacion.getTest().getId(),
                        request.preguntaId()
                )
                .orElseThrow(() -> new RespuestaUsuarioReglaException(
                        mensaje("respuesta.pregunta.no-pertenece")
                ));

        if (respuestaUsuarioRepository
                .existsByRealizacionIdAndPreguntaId(
                        realizacionId,
                        request.preguntaId()
                )) {

            throw new RespuestaUsuarioDuplicadaException(
                    mensaje("respuesta.duplicada")
            );
        }

        Set<Respuesta> opciones = buscarOpciones(
                request.preguntaId(),
                request.opcionesIds()
        );

        RespuestaUsuario respuestaUsuario = RespuestaUsuario.builder()
                .pregunta(preguntaTest.getPregunta())
                .opciones(opciones)
                .build();

        realizacion.addRespuestaUsuario(respuestaUsuario);

        respuestaUsuarioRepository.saveAndFlush(respuestaUsuario);

        return RespuestaUsuarioDto.from(respuestaUsuario);
    }

    private Set<Respuesta> buscarOpciones(
            Long preguntaId,
            List<Long> ids
    ) {

        Set<Long> idsUnicos = new HashSet<>(ids);

        List<Respuesta> encontradas =
                respuestaRepository.findAllById(idsUnicos);

        boolean todasValidas = encontradas.size() == idsUnicos.size()
                && encontradas.stream()
                .allMatch(r -> r.isActiva()
                        && r.getPregunta().getId().equals(preguntaId));

        if (!todasValidas) {
            throw new RespuestaUsuarioReglaException(
                    mensaje("respuesta.opciones.no-validas")
            );
        }

        return new HashSet<>(encontradas);
    }

    @Transactional
    public RespuestaUsuarioDto actualizar(
            Long realizacionId,
            Long usuarioId,
            Long preguntaId,
            RespuestaUsuarioUpdateRequest request
    ) {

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

        RespuestaUsuario respuestaUsuario = respuestaUsuarioRepository
                .findByRealizacionIdAndPreguntaId(
                        realizacionId,
                        preguntaId
                )
                .orElseThrow(() -> new RespuestaUsuarioNoEncontradaException(
                        mensaje("respuesta.no-encontrada")
                ));

        Set<Respuesta> opciones = buscarOpciones(
                preguntaId,
                request.opcionesIds()
        );

        respuestaUsuario.setOpciones(opciones);

        return RespuestaUsuarioDto.from(respuestaUsuario);
    }

    @Transactional
    public void borrar(
            Long realizacionId,
            Long usuarioId,
            Long preguntaId
    ) {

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

        RespuestaUsuario respuestaUsuario = respuestaUsuarioRepository
                .findByRealizacionIdAndPreguntaId(
                        realizacionId,
                        preguntaId
                )
                .orElseThrow(() -> new RespuestaUsuarioNoEncontradaException(
                        mensaje("respuesta.no-encontrada")
                ));

        realizacion.getRespuestas().remove(respuestaUsuario);

        respuestaUsuarioRepository.delete(respuestaUsuario);
    }

    @Transactional(readOnly = true)
    public List<RespuestaUsuarioDto> listar(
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

        return respuestaUsuarioRepository
                .findByRealizacionId(realizacionId)
                .stream()
                .map(RespuestaUsuarioDto::from)
                .toList();
    }
}