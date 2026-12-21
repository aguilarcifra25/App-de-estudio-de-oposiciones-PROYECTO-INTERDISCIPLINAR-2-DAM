package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioCreateRequest;
import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioDto;
import com.salesianos.dam.oposiciones.dto.RespuestaUsuarioUpdateRequest;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import com.salesianos.dam.oposiciones.repo.Test.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.usuario.RespuestaUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RespuestaUsuarioService {

    private final RealizacionRepository realizacionRepository;
    private final RespuestaUsuarioRepository respuestaUsuarioRepository;
    private final PreguntaTestRepository preguntaTestRepository;
    private final RespuestaRepository respuestaRepository;

    @Transactional
    public RespuestaUsuarioDto crear(Long realizacionId, Long usuarioId, RespuestaUsuarioCreateRequest request) {
        Realizacion realizacion = realizacionRepository.findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Realización no encontrada"));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La realización ya está enviada");
        }

        PreguntaTest preguntaTest = preguntaTestRepository
                .findByTestIdAndPreguntaId(realizacion.getTest().getId(), request.preguntaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La pregunta no pertenece a este test"));

        if (respuestaUsuarioRepository.existsByRealizacionIdAndPreguntaId(realizacionId, request.preguntaId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has respondido esta pregunta; modifica la respuesta existente");
        }

        Set<Respuesta> opciones = buscarOpciones(request.preguntaId(), request.opcionesIds());

        RespuestaUsuario respuestaUsuario = RespuestaUsuario.builder()
                .pregunta(preguntaTest.getPregunta())
                .opciones(opciones)
                .build();
        realizacion.addRespuestaUsuario(respuestaUsuario);
        respuestaUsuarioRepository.saveAndFlush(respuestaUsuario);

        return RespuestaUsuarioDto.from(respuestaUsuario);
    }

    private Set<Respuesta> buscarOpciones(Long preguntaId, List<Long> ids) {
        Set<Long> idsUnicos = new HashSet<>(ids);
        List<Respuesta> encontradas = respuestaRepository.findAllById(idsUnicos);

        boolean todasValidas = encontradas.size() == idsUnicos.size()
                && encontradas.stream()
                .allMatch(r -> r.isActiva() && r.getPregunta().getId().equals(preguntaId));

        if (!todasValidas) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Alguna opción no existe o no pertenece a la pregunta");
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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Realización no encontrada"
                ));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La realización ya está enviada"
            );
        }

        RespuestaUsuario respuestaUsuario = respuestaUsuarioRepository
                .findByRealizacionIdAndPreguntaId(realizacionId, preguntaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Respuesta no encontrada"
                ));

        Set<Respuesta> opciones = buscarOpciones(preguntaId, request.opcionesIds());
        respuestaUsuario.setOpciones(opciones);

        return RespuestaUsuarioDto.from(respuestaUsuario);
    }

    @Transactional
    public void borrar(Long realizacionId, Long usuarioId, Long preguntaId) {
        Realizacion realizacion = realizacionRepository
                .findByIdAndUsuarioId(realizacionId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Realización no encontrada"));

        if (realizacion.getEstado() != Estado.EN_CURSO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La realización ya está enviada");
        }

        RespuestaUsuario respuestaUsuario = respuestaUsuarioRepository
                .findByRealizacionIdAndPreguntaId(realizacionId, preguntaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Respuesta no encontrada"));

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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Realización no encontrada"
                ));

        if (realizacion.getEstado() != Estado.ENVIADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo puedes revisar un examen enviado"
            );
        }

        return respuestaUsuarioRepository
                .findByRealizacionId(realizacionId)
                .stream()
                .map(RespuestaUsuarioDto::from)
                .toList();
    }

}