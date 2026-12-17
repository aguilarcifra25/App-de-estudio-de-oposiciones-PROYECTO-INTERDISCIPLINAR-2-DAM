package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.RespuestaResponse;
import com.salesianos.dam.oposiciones.error.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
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
            throw new PreguntaNoEncontradaException(preguntaId);
        }

        return respuestaRepository.findByPreguntaIdOrderByIdAsc(preguntaId).stream()
                .map(RespuestaResponse::of)
                .toList();
    }

    @Transactional
    public RespuestaResponse crear(Long preguntaId, CrearRespuestaRequest request) {
        Pregunta pregunta = preguntaRepository.findById(preguntaId)
                .orElseThrow(() -> new PreguntaNoEncontradaException(preguntaId));

        Respuesta respuesta = Respuesta.builder()
                .texto(request.texto().trim())
                .correcta(request.correcta())
                .build();

        pregunta.addRespuesta(respuesta);

        return RespuestaResponse.of(respuestaRepository.save(respuesta));
    }
}