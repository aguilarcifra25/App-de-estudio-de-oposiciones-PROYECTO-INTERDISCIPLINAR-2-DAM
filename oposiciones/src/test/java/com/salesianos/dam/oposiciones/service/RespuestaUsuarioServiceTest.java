package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.usuario.RespuestaUsuarioCreateRequest;
import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import com.salesianos.dam.oposiciones.repo.Test.PreguntaTestRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RespuestaUsuarioServiceTest {

    @Mock
    RealizacionRepository realizacionRepository;
    @Mock
    RespuestaUsuarioRepository respuestaUsuarioRepository;
    @Mock
    PreguntaTestRepository preguntaTestRepository;
    @Mock
    RespuestaRepository respuestaRepository;
    @InjectMocks
    RespuestaUsuarioService service;

    private Realizacion realizacion(Estado estado) {
        // Nombre completo porque "Test" choca con la anotación de JUnit
        com.salesianos.dam.oposiciones.model.Test test =
                com.salesianos.dam.oposiciones.model.Test.builder().id(10L).build();
        return Realizacion.builder().id(1L).test(test).estado(estado).build();
    }

    @Test
    void crear_opcionDeOtraPregunta_lanza400() {
        Pregunta pregunta = Pregunta.builder().id(5L).build();
        Pregunta otraPregunta = Pregunta.builder().id(6L).build();
        Respuesta deOtraPregunta = Respuesta.builder().id(99L).texto("x").pregunta(otraPregunta).build();

        when(realizacionRepository.findByIdAndUsuarioId(1L, 1L))
                .thenReturn(Optional.of(realizacion(Estado.EN_CURSO)));
        when(preguntaTestRepository.findByTestIdAndPreguntaId(10L, 5L))
                .thenReturn(Optional.of(PreguntaTest.builder().pregunta(pregunta).build()));
        when(respuestaUsuarioRepository.existsByRealizacionIdAndPreguntaId(1L, 5L)).thenReturn(false);
        when(respuestaRepository.findAllById(any())).thenReturn(List.of(deOtraPregunta));

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(1L, 1L, new RespuestaUsuarioCreateRequest(5L, List.of(99L))));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(respuestaUsuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void crear_realizacionEnviada_lanza409() {
        when(realizacionRepository.findByIdAndUsuarioId(1L, 1L))
                .thenReturn(Optional.of(realizacion(Estado.ENVIADA)));

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(1L, 1L, new RespuestaUsuarioCreateRequest(5L, List.of(7L))));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(respuestaUsuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void crear_realizacionDeOtroUsuario_lanza404() {
        when(realizacionRepository.findByIdAndUsuarioId(1L, 2L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(1L, 2L, new RespuestaUsuarioCreateRequest(5L, List.of(7L))));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void crear_datosValidos_devuelveLaRespuestaSinCorregir() {
        Pregunta pregunta = Pregunta.builder().id(5L).build();
        Respuesta opcion = Respuesta.builder().id(7L).texto("@Id").pregunta(pregunta).build();

        when(realizacionRepository.findByIdAndUsuarioId(1L, 1L))
                .thenReturn(Optional.of(realizacion(Estado.EN_CURSO)));
        when(preguntaTestRepository.findByTestIdAndPreguntaId(10L, 5L))
                .thenReturn(Optional.of(PreguntaTest.builder().pregunta(pregunta).build()));
        when(respuestaUsuarioRepository.existsByRealizacionIdAndPreguntaId(1L, 5L)).thenReturn(false);
        when(respuestaRepository.findAllById(any())).thenReturn(List.of(opcion));
        when(respuestaUsuarioRepository.saveAndFlush(any())).thenAnswer(inv -> {
            RespuestaUsuario ru = inv.getArgument(0);
            ru.setId(3L);
            return ru;
        });

        var dto = service.crear(1L, 1L, new RespuestaUsuarioCreateRequest(5L, List.of(7L)));

        assertEquals(3L, dto.id());
        assertEquals(5L, dto.preguntaId());
        assertEquals(List.of(7L), dto.opcionesIds());
        assertNull(dto.acertada());
    }
}