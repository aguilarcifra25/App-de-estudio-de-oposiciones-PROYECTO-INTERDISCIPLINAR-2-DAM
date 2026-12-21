package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.pregunta.RepasoPreguntaDto;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.Test.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.usuario.RespuestaUsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RealizacionServiceRepasoTest {

    @Mock
    RealizacionRepository realizacionRepository;
    @Mock
    RespuestaUsuarioRepository respuestaUsuarioRepository;
    @Mock
    PreguntaTestRepository preguntaTestRepository;
    @InjectMocks
    RealizacionService service;

    private Realizacion realizacion(Estado estado) {
        // Nombre completo porque "Test" choca con la anotación de JUnit
        com.salesianos.dam.oposiciones.model.Test test =
                com.salesianos.dam.oposiciones.model.Test.builder().id(10L).build();
        return Realizacion.builder().id(1L).test(test).estado(estado).build();
    }

    private Pregunta pregunta(Long id) {
        return Pregunta.builder().id(id).enunciado("Pregunta " + id).build();
    }

    @Test
    void repasar_realizacionDeOtroUsuario_lanza404() {
        when(realizacionRepository.findByIdAndUsuarioId(1L, 2L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class, () -> service.repasar(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void repasar_examenEnCurso_lanza409() {
        when(realizacionRepository.findByIdAndUsuarioId(1L, 1L))
                .thenReturn(Optional.of(realizacion(Estado.EN_CURSO)));

        var ex = assertThrows(ResponseStatusException.class, () -> service.repasar(1L, 1L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void repasar_devuelveLasFalladasYLasEnBlanco() {
        Pregunta acertada = pregunta(1L);
        Pregunta fallada = pregunta(2L);
        Pregunta enBlanco = pregunta(3L);

        when(realizacionRepository.findByIdAndUsuarioId(1L, 1L))
                .thenReturn(Optional.of(realizacion(Estado.ENVIADA)));
        when(respuestaUsuarioRepository.findByRealizacionId(1L)).thenReturn(List.of(
                RespuestaUsuario.builder().pregunta(acertada).acertada(true).build(),
                RespuestaUsuario.builder().pregunta(fallada).acertada(false).build()));
        when(preguntaTestRepository.findExamenByTestId(10L)).thenReturn(List.of(
                PreguntaTest.builder().pregunta(acertada).build(),
                PreguntaTest.builder().pregunta(fallada).build(),
                PreguntaTest.builder().pregunta(enBlanco).build()));

        var resultado = service.repasar(1L, 1L);

        assertEquals(List.of(2L, 3L), resultado.stream().map(RepasoPreguntaDto::id).toList());
    }
}