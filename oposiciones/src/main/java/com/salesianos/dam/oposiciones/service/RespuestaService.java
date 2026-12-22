package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.dto.pregunta.ActualizarRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.RespuestaResponse;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestaNoEncontradaException;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.RespuestaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RespuestaService {

    private final RespuestaRepository respuestaRepository;
    private final PreguntaRepository preguntaRepository;

    @Transactional(readOnly = true)
    public List<RespuestaResponse> listar(Long preguntaId) {
        if (!preguntaRepository.existsById(preguntaId)) {
            throw new com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException(preguntaId);
        }

        return respuestaRepository.findByPreguntaIdOrderByIdAsc(preguntaId).stream()
                .map(RespuestaResponse::of)
                .toList();
    }

    @Transactional
    public RespuestaResponse crear(Long preguntaId, CrearRespuestaRequest request) {
        Pregunta pregunta = preguntaRepository.findById(preguntaId)
                .orElseThrow(() -> new com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException(preguntaId));

        Respuesta respuesta = Respuesta.builder()
                .texto(request.texto().trim())
                .correcta(request.correcta())
                .build();

        pregunta.addRespuesta(respuesta);

        return RespuestaResponse.of(respuestaRepository.save(respuesta));
    }

    @Transactional
    public RespuestaResponse actualizar(Long preguntaId, Long respuestaId, ActualizarRespuestaRequest request) {
        if (!preguntaRepository.existsById(preguntaId)) {
            throw new com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException(preguntaId);
        }

        Respuesta respuesta = respuestaRepository.findByIdAndPreguntaId(respuestaId, preguntaId)
                .orElseThrow(() -> new RespuestaNoEncontradaException(preguntaId, respuestaId));

        boolean seDesmarca = respuesta.isCorrecta() && !request.correcta();
        if (seDesmarca && respuestaRepository.countByPreguntaIdAndCorrectaTrueAndIdNot(preguntaId, respuestaId) == 0) {
            throw RespuestasNoValidasException.unicaCorrecta();
        }

        respuesta.setTexto(request.texto().trim());
        respuesta.setCorrecta(request.correcta());

        return RespuestaResponse.of(respuesta);
    }

    @Transactional
    public void borrar(Long preguntaId, Long respuestaId) {
        Pregunta pregunta = preguntaRepository.findById(preguntaId)
                .orElseThrow(() -> new PreguntaNoEncontradaException(preguntaId));

        Respuesta respuesta = pregunta.getRespuestas().stream()
                .filter(r -> r.getId().equals(respuestaId))
                .findFirst()
                .orElseThrow(() -> new RespuestaNoEncontradaException(preguntaId, respuestaId));

        if (pregunta.getRespuestas().size() <= 2) {
            throw RespuestasNoValidasException.borrarDejaMenosDeDos();
        }

        long otrasCorrectas = pregunta.getRespuestas().stream()
                .filter(r -> r.isCorrecta() && !r.getId().equals(respuestaId))
                .count();
        if (respuesta.isCorrecta() && otrasCorrectas == 0) {
            throw RespuestasNoValidasException.borrarUnicaCorrecta();
        }

        pregunta.removeRespuesta(respuesta);
    }
}