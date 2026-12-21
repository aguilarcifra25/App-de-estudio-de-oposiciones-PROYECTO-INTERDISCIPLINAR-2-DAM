package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.dto.pregunta.ActualizarPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.PageResponse;
import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaResponse;
import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaResumenResponse;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaEnUsoException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.error.usuario.UsuarioNoEncontradoException;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PreguntaService {

    private final PreguntaRepository preguntaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public PageResponse<PreguntaResumenResponse> listar(String texto, Boolean activa, Pageable pageable) {
        String filtro = texto == null ? "" : texto.trim();
        return PageResponse.of(
                preguntaRepository.buscar(filtro, activa, pageable).map(PreguntaResumenResponse::of)
        );
    }

    @Transactional(readOnly = true)
    public PreguntaResponse buscarPorId(Long id) {
        return preguntaRepository.findConDetalleById(id)
                .map(PreguntaResponse::of)
                .orElseThrow(() -> new com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException(id));
    }

    @Transactional
    public PreguntaResponse crear(CrearPreguntaRequest request, String emailCreador) {
        validarRespuestas(request.respuestas());

        Usuario creador = usuarioRepository.findByEmailIgnoreCase(emailCreador)
                .orElseThrow(() -> new UsuarioNoEncontradoException(emailCreador));

        Pregunta pregunta = Pregunta.builder()
                .enunciado(request.enunciado().trim())
                .explicacion(limpiar(request.explicacion()))
                .creador(creador)
                .build();

        request.respuestas().forEach(r -> pregunta.addRespuesta(
                Respuesta.builder()
                        .texto(r.texto().trim())
                        .correcta(r.correcta())
                        .build()
        ));

        return PreguntaResponse.of(preguntaRepository.save(pregunta));
    }

    @Transactional
    public PreguntaResponse actualizar(Long id, ActualizarPreguntaRequest request) {
        Pregunta pregunta = preguntaRepository.findConDetalleById(id)
                .orElseThrow(() -> new com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException(id));

        pregunta.setEnunciado(request.enunciado().trim());
        pregunta.setExplicacion(limpiar(request.explicacion()));

        return PreguntaResponse.of(pregunta);
    }

    @Transactional
    public void borrar(Long id) {
        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new PreguntaNoEncontradaException(id));

        if (preguntaRepository.estaEnAlgunTest(id) || preguntaRepository.tieneRespuestasDeUsuarios(id)) {
            throw new PreguntaEnUsoException(id);
        }

        preguntaRepository.delete(pregunta);
    }

    private void validarRespuestas(List<CrearRespuestaRequest> respuestas) {
        if (respuestas == null || respuestas.size() < 2) {
            throw RespuestasNoValidasException.minimoDos();
        }
        if (respuestas.stream().noneMatch(CrearRespuestaRequest::correcta)) {
            throw RespuestasNoValidasException.sinCorrecta();
        }
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}