package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaFalladaResponse;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstadisticaServiceTest {

    @Mock
    private PreguntaRepository preguntaRepository;

    @InjectMocks
    private EstadisticaService estadisticaService;

    @Test
    void devuelveLasPreguntasFalladasDelUsuario() {
        List<PreguntaFalladaResponse> falladas = List.of(
                new PreguntaFalladaResponse(3L, "¿Qué hace orphanRemoval?", 4L, 3L),
                new PreguntaFalladaResponse(1L, "¿Qué es @Id?", 2L, 1L)
        );
        when(preguntaRepository.buscarMasFalladas("carlos.perez@email.com", PageRequest.of(0, 10)))
                .thenReturn(falladas);

        List<PreguntaFalladaResponse> resultado =
                estadisticaService.preguntasMasFalladas("carlos.perez@email.com", 10);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.getFirst().fallos()).isEqualTo(3);
        assertThat(resultado.getFirst().porcentajeFallo()).isEqualTo(75.0);
        assertThat(resultado.get(1).porcentajeFallo()).isEqualTo(50.0);
    }

    @Test
    void limiteMayorQueElMaximoSeAjustaA50() {
        when(preguntaRepository.buscarMasFalladas("carlos.perez@email.com", PageRequest.of(0, 50)))
                .thenReturn(List.of());

        estadisticaService.preguntasMasFalladas("carlos.perez@email.com", 500);

        verify(preguntaRepository).buscarMasFalladas("carlos.perez@email.com", PageRequest.of(0, 50));
    }

    @Test
    void limiteCeroONegativoSeAjustaA1() {
        when(preguntaRepository.buscarMasFalladas("carlos.perez@email.com", PageRequest.of(0, 1)))
                .thenReturn(List.of());

        estadisticaService.preguntasMasFalladas("carlos.perez@email.com", 0);

        verify(preguntaRepository).buscarMasFalladas("carlos.perez@email.com", PageRequest.of(0, 1));
    }

    @Test
    void sinFallosDevuelveListaVacia() {
        when(preguntaRepository.buscarMasFalladas("nuevo@email.com", PageRequest.of(0, 10)))
                .thenReturn(List.of());

        assertThat(estadisticaService.preguntasMasFalladas("nuevo@email.com", 10)).isEmpty();
    }
}