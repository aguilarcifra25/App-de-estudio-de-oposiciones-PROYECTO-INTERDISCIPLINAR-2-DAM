package com.salesianos.dam.oposiciones.service;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RespuestaServiceTest {

    @Mock
    private RespuestaRepository respuestaRepository;

    @Mock
    private PreguntaRepository preguntaRepository;

    @InjectMocks
    private RespuestaService respuestaService;

    private Pregunta preguntaConRespuestas(Respuesta... respuestas) {
        Pregunta pregunta = Pregunta.builder().id(1L).enunciado("¿Clave primaria?").build();
        for (Respuesta r : respuestas) {
            pregunta.addRespuesta(r);
        }
        return pregunta;
    }

    @Test
    void listarDevuelveLasRespuestasDeLaPregunta() {
        when(preguntaRepository.existsById(1L)).thenReturn(true);
        when(respuestaRepository.findByPreguntaIdOrderByIdAsc(1L)).thenReturn(List.of(
                Respuesta.builder().id(10L).texto("@Id").correcta(true).build(),
                Respuesta.builder().id(11L).texto("@Key").correcta(false).build()
        ));

        List<RespuestaResponse> resultado = respuestaService.listar(1L);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.getFirst().texto()).isEqualTo("@Id");
        assertThat(resultado.getFirst().correcta()).isTrue();
        assertThat(resultado.get(1).activa()).isTrue();
    }

    @Test
    void listarDePreguntaInexistenteLanzaExcepcion() {
        when(preguntaRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> respuestaService.listar(99L))
                .isInstanceOf(com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");

        verifyNoInteractions(respuestaRepository);
    }

    @Test
    void crearAnadeLaRespuestaALaPregunta() {
        Pregunta pregunta = Pregunta.builder().id(1L).enunciado("¿Clave primaria?").build();
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));
        when(respuestaRepository.save(any(Respuesta.class))).thenAnswer(inv -> {
            Respuesta r = inv.getArgument(0);
            r.setId(20L);
            return r;
        });

        RespuestaResponse resultado = respuestaService.crear(1L, new CrearRespuestaRequest("  @EmbeddedId  ", false));

        assertThat(resultado.id()).isEqualTo(20L);
        assertThat(resultado.texto()).isEqualTo("@EmbeddedId");
        assertThat(resultado.correcta()).isFalse();
        assertThat(resultado.activa()).isTrue();
        assertThat(pregunta.getRespuestas()).hasSize(1);
        assertThat(pregunta.getRespuestas().getFirst().getPregunta()).isSameAs(pregunta);
    }

    @Test
    void crearRespuestaCorrecta() {
        Pregunta pregunta = Pregunta.builder().id(1L).enunciado("¿Clave primaria?").build();
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));
        when(respuestaRepository.save(any(Respuesta.class))).thenAnswer(inv -> inv.getArgument(0));

        RespuestaResponse resultado = respuestaService.crear(1L, new CrearRespuestaRequest("@Id", true));

        assertThat(resultado.correcta()).isTrue();
    }

    @Test
    void crearEnPreguntaInexistenteLanzaExcepcion() {
        when(preguntaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> respuestaService.crear(99L, new CrearRespuestaRequest("@Id", true)))
                .isInstanceOf(com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");

        verifyNoInteractions(respuestaRepository);
    }

    @Test
    void actualizarCambiaElTexto() {
        Respuesta respuesta = Respuesta.builder().id(11L).texto("@Key").correcta(false).build();
        when(preguntaRepository.existsById(1L)).thenReturn(true);
        when(respuestaRepository.findByIdAndPreguntaId(11L, 1L)).thenReturn(Optional.of(respuesta));

        RespuestaResponse resultado = respuestaService.actualizar(1L, 11L,
                new ActualizarRespuestaRequest("  @EmbeddedId  ", false));

        assertThat(resultado.texto()).isEqualTo("@EmbeddedId");
        assertThat(resultado.correcta()).isFalse();
    }

    @Test
    void actualizarPuedeMarcarComoCorrecta() {
        Respuesta respuesta = Respuesta.builder().id(11L).texto("@Key").correcta(false).build();
        when(preguntaRepository.existsById(1L)).thenReturn(true);
        when(respuestaRepository.findByIdAndPreguntaId(11L, 1L)).thenReturn(Optional.of(respuesta));

        RespuestaResponse resultado = respuestaService.actualizar(1L, 11L,
                new ActualizarRespuestaRequest("@Key", true));

        assertThat(resultado.correcta()).isTrue();
    }

    @Test
    void desmarcarLaUnicaCorrectaLanzaExcepcion() {
        Respuesta respuesta = Respuesta.builder().id(10L).texto("@Id").correcta(true).build();
        when(preguntaRepository.existsById(1L)).thenReturn(true);
        when(respuestaRepository.findByIdAndPreguntaId(10L, 1L)).thenReturn(Optional.of(respuesta));
        when(respuestaRepository.countByPreguntaIdAndCorrectaTrueAndIdNot(1L, 10L)).thenReturn(0L);

        assertThatThrownBy(() -> respuestaService.actualizar(1L, 10L,
                new ActualizarRespuestaRequest("@Id", false)))
                .isInstanceOf(RespuestasNoValidasException.class)
                .hasMessage("No se puede desmarcar la única respuesta correcta de la pregunta");

        assertThat(respuesta.isCorrecta()).isTrue();
    }

    @Test
    void desmarcarUnaCorrectaCuandoHayOtraSePermite() {
        Respuesta respuesta = Respuesta.builder().id(10L).texto("@Id").correcta(true).build();
        when(preguntaRepository.existsById(1L)).thenReturn(true);
        when(respuestaRepository.findByIdAndPreguntaId(10L, 1L)).thenReturn(Optional.of(respuesta));
        when(respuestaRepository.countByPreguntaIdAndCorrectaTrueAndIdNot(1L, 10L)).thenReturn(1L);

        RespuestaResponse resultado = respuestaService.actualizar(1L, 10L,
                new ActualizarRespuestaRequest("@Id", false));

        assertThat(resultado.correcta()).isFalse();
    }

    @Test
    void actualizarRespuestaInexistenteLanzaExcepcion() {
        when(preguntaRepository.existsById(1L)).thenReturn(true);
        when(respuestaRepository.findByIdAndPreguntaId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> respuestaService.actualizar(1L, 99L,
                new ActualizarRespuestaRequest("@Id", true)))
                .isInstanceOf(RespuestaNoEncontradaException.class)
                .hasMessage("No existe la respuesta 99 en la pregunta 1");
    }

    @Test
    void actualizarEnPreguntaInexistenteLanzaExcepcion() {
        when(preguntaRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> respuestaService.actualizar(99L, 10L,
                new ActualizarRespuestaRequest("@Id", true)))
                .isInstanceOf(com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException.class);

        verifyNoInteractions(respuestaRepository);
    }

    @Test
    void borrarQuitaLaRespuestaDeLaPregunta() {
        Pregunta pregunta = preguntaConRespuestas(
                Respuesta.builder().id(10L).texto("@Id").correcta(true).build(),
                Respuesta.builder().id(11L).texto("@Key").correcta(false).build(),
                Respuesta.builder().id(12L).texto("@PrimaryKey").correcta(false).build()
        );
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));

        respuestaService.borrar(1L, 12L);

        assertThat(pregunta.getRespuestas()).hasSize(2);
        assertThat(pregunta.getRespuestas()).extracting(Respuesta::getId).containsExactly(10L, 11L);
    }

    @Test
    void borrarDejandoUnaSolaLanzaExcepcion() {
        Pregunta pregunta = preguntaConRespuestas(
                Respuesta.builder().id(10L).texto("@Id").correcta(true).build(),
                Respuesta.builder().id(11L).texto("@Key").correcta(false).build()
        );
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));

        assertThatThrownBy(() -> respuestaService.borrar(1L, 11L))
                .isInstanceOf(RespuestasNoValidasException.class)
                .hasMessage("No se puede borrar: la pregunta debe conservar al menos 2 respuestas");

        assertThat(pregunta.getRespuestas()).hasSize(2);
    }

    @Test
    void borrarLaUnicaCorrectaLanzaExcepcion() {
        Pregunta pregunta = preguntaConRespuestas(
                Respuesta.builder().id(10L).texto("@Id").correcta(true).build(),
                Respuesta.builder().id(11L).texto("@Key").correcta(false).build(),
                Respuesta.builder().id(12L).texto("@PrimaryKey").correcta(false).build()
        );
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));

        assertThatThrownBy(() -> respuestaService.borrar(1L, 10L))
                .isInstanceOf(RespuestasNoValidasException.class)
                .hasMessage("No se puede borrar la única respuesta correcta de la pregunta");

        assertThat(pregunta.getRespuestas()).hasSize(3);
    }

    @Test
    void borrarRespuestaInexistenteLanzaExcepcion() {
        Pregunta pregunta = preguntaConRespuestas(
                Respuesta.builder().id(10L).texto("@Id").correcta(true).build(),
                Respuesta.builder().id(11L).texto("@Key").correcta(false).build(),
                Respuesta.builder().id(12L).texto("@PrimaryKey").correcta(false).build()
        );
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));

        assertThatThrownBy(() -> respuestaService.borrar(1L, 99L))
                .isInstanceOf(RespuestaNoEncontradaException.class)
                .hasMessage("No existe la respuesta 99 en la pregunta 1");
    }

    @Test
    void borrarEnPreguntaInexistenteLanzaExcepcion() {
        when(preguntaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> respuestaService.borrar(99L, 10L))
                .isInstanceOf(PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");
    }
}