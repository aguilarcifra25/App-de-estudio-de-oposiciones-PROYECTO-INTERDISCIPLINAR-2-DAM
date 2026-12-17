package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.RespuestaResponse;
import com.salesianos.dam.oposiciones.error.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RespuestaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
                .isInstanceOf(PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");

        verifyNoInteractions(respuestaRepository);
    }
}