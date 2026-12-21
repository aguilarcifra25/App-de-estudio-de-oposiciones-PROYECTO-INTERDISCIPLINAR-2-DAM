package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.pregunta.ActualizarPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.PageResponse;
import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaResponse;
import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaResumenResponse;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaEnUsoException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Respuesta;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreguntaServiceTest {

    @Mock
    private PreguntaRepository preguntaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PreguntaService preguntaService;

    private Usuario admin() {
        return Usuario.builder()
                .id(1L)
                .nombre("Administrador")
                .email("admin@salesianos.edu")
                .password("x")
                .rol(Rol.ADMIN)
                .build();
    }

    private Pregunta pregunta(Long id, String enunciado) {
        return Pregunta.builder()
                .id(id)
                .enunciado(enunciado)
                .creador(admin())
                .numRespuestas(2)
                .build();
    }

    @Test
    void sinRespuestaCorrectaLanzaExcepcion() {
        CrearPreguntaRequest request = new CrearPreguntaRequest(
                "¿Qué anotación marca la clave primaria?",
                null,
                List.of(
                        new CrearRespuestaRequest("@Key", false),
                        new CrearRespuestaRequest("@PrimaryKey", false)
                )
        );

        assertThatThrownBy(() -> preguntaService.crear(request, "admin@salesianos.edu"))
                .isInstanceOf(RespuestasNoValidasException.class)
                .hasMessage("Una pregunta debe tener al menos 1 respuesta correcta");

        verifyNoInteractions(preguntaRepository);
    }

    @Test
    void conUnaSolaRespuestaLanzaExcepcion() {
        CrearPreguntaRequest request = new CrearPreguntaRequest(
                "¿Qué anotación marca la clave primaria?",
                null,
                List.of(new CrearRespuestaRequest("@Id", true))
        );

        assertThatThrownBy(() -> preguntaService.crear(request, "admin@salesianos.edu"))
                .isInstanceOf(RespuestasNoValidasException.class)
                .hasMessage("Una pregunta debe tener al menos 2 respuestas");

        verifyNoInteractions(preguntaRepository);
    }

    @Test
    void preguntaValidaSeGuardaConSusRespuestas() {
        when(usuarioRepository.findByEmailIgnoreCase("admin@salesianos.edu")).thenReturn(Optional.of(admin()));
        when(preguntaRepository.save(any(Pregunta.class))).thenAnswer(inv -> inv.getArgument(0));

        CrearPreguntaRequest request = new CrearPreguntaRequest(
                "¿Qué anotación marca la clave primaria?",
                "@Id indica la clave primaria.",
                List.of(
                        new CrearRespuestaRequest("@Id", true),
                        new CrearRespuestaRequest("@Key", false)
                )
        );

        PreguntaResponse respuesta = preguntaService.crear(request, "admin@salesianos.edu");

        assertThat(respuesta.creadorNombre()).isEqualTo("Administrador");
        assertThat(respuesta.respuestas()).hasSize(2);
        assertThat(respuesta.respuestas()).filteredOn(r -> r.correcta()).hasSize(1);
    }

    @Test
    void listarDevuelvePaginaConResumen() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Pregunta> pagina = new PageImpl<>(List.of(pregunta(1L, "¿Qué es la clave primaria?")), pageable, 11);
        when(preguntaRepository.buscar("clave", true, pageable)).thenReturn(pagina);

        PageResponse<PreguntaResumenResponse> resultado = preguntaService.listar("  clave  ", true, pageable);

        assertThat(resultado.content()).hasSize(1);
        assertThat(resultado.totalElements()).isEqualTo(11);
        assertThat(resultado.totalPages()).isEqualTo(2);
        assertThat(resultado.content().getFirst().creadorNombre()).isEqualTo("Administrador");
        assertThat(resultado.content().getFirst().numRespuestas()).isEqualTo(2);
    }

    @Test
    void listarSinFiltroBuscaConTextoVacio() {
        Pageable pageable = PageRequest.of(1, 5);
        when(preguntaRepository.buscar("", null, pageable)).thenReturn(Page.empty(pageable));

        PageResponse<PreguntaResumenResponse> resultado = preguntaService.listar(null, null, pageable);

        verify(preguntaRepository).buscar("", null, pageable);
        assertThat(resultado.page()).isEqualTo(1);
        assertThat(resultado.size()).isEqualTo(5);
        assertThat(resultado.content()).isEmpty();
    }

    @Test
    void buscarPorIdInexistenteLanzaExcepcion() {
        when(preguntaRepository.findConDetalleById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preguntaService.buscarPorId(99L))
                .isInstanceOf(com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");
    }

    @Test
    void buscarPorIdDevuelveDetalleConRespuestas() {
        Pregunta pregunta = pregunta(1L, "¿Qué anotación marca la clave primaria?");
        pregunta.addRespuesta(Respuesta.builder().id(10L).texto("@Id").correcta(true).build());
        pregunta.addRespuesta(Respuesta.builder().id(11L).texto("@Key").correcta(false).build());
        when(preguntaRepository.findConDetalleById(1L)).thenReturn(Optional.of(pregunta));

        PreguntaResponse resultado = preguntaService.buscarPorId(1L);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.respuestas()).hasSize(2);
        assertThat(resultado.respuestas()).filteredOn(r -> r.correcta()).hasSize(1);
    }

    @Test
    void actualizarCambiaEnunciadoYExplicacion() {
        Pregunta pregunta = pregunta(1L, "Enunciado antiguo");
        pregunta.setExplicacion("Explicación antigua");
        pregunta.addRespuesta(Respuesta.builder().id(10L).texto("@Id").correcta(true).build());
        pregunta.addRespuesta(Respuesta.builder().id(11L).texto("@Key").correcta(false).build());
        when(preguntaRepository.findConDetalleById(1L)).thenReturn(Optional.of(pregunta));

        PreguntaResponse resultado = preguntaService.actualizar(1L,
                new ActualizarPreguntaRequest("  Enunciado nuevo  ", "  Explicación nueva  "));

        assertThat(resultado.enunciado()).isEqualTo("Enunciado nuevo");
        assertThat(resultado.explicacion()).isEqualTo("Explicación nueva");
        assertThat(resultado.respuestas()).hasSize(2);
        verify(preguntaRepository, never()).save(any());
    }

    @Test
    void actualizarConExplicacionVaciaLaDejaANull() {
        Pregunta pregunta = pregunta(1L, "Enunciado");
        pregunta.setExplicacion("Explicación antigua");
        when(preguntaRepository.findConDetalleById(1L)).thenReturn(Optional.of(pregunta));

        PreguntaResponse resultado = preguntaService.actualizar(1L,
                new ActualizarPreguntaRequest("Enunciado", "   "));

        assertThat(resultado.explicacion()).isNull();
    }

    @Test
    void actualizarInexistenteLanzaExcepcion() {
        when(preguntaRepository.findConDetalleById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preguntaService.actualizar(99L,
                new ActualizarPreguntaRequest("Enunciado", null)))
                .isInstanceOf(com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");
    }

    @Test
    void borrarPreguntaSinUsarLaElimina() {
        Pregunta pregunta = pregunta(1L, "Pregunta sin usar");
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));
        when(preguntaRepository.estaEnAlgunTest(1L)).thenReturn(false);
        when(preguntaRepository.tieneRespuestasDeUsuarios(1L)).thenReturn(false);

        preguntaService.borrar(1L);

        verify(preguntaRepository).delete(pregunta);
    }

    @Test
    void borrarPreguntaUsadaEnUnTestLanzaExcepcion() {
        Pregunta pregunta = pregunta(1L, "Pregunta en un test");
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));
        when(preguntaRepository.estaEnAlgunTest(1L)).thenReturn(true);

        assertThatThrownBy(() -> preguntaService.borrar(1L))
                .isInstanceOf(com.salesianos.dam.oposiciones.error.pregunta.PreguntaEnUsoException.class)
                .hasMessage("La pregunta 1 está incluida en al menos un test y no se puede borrar");

        verify(preguntaRepository, never()).delete(any());
    }

    @Test
    void borrarPreguntaYaRespondidaLanzaExcepcion() {
        Pregunta pregunta = pregunta(1L, "Pregunta ya respondida");
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));
        when(preguntaRepository.estaEnAlgunTest(1L)).thenReturn(false);
        when(preguntaRepository.tieneRespuestasDeUsuarios(1L)).thenReturn(true);

        assertThatThrownBy(() -> preguntaService.borrar(1L))
                .isInstanceOf(PreguntaEnUsoException.class);

        verify(preguntaRepository, never()).delete(any());
    }

    @Test
    void borrarPreguntaInexistenteLanzaExcepcion() {
        when(preguntaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preguntaService.borrar(99L))
                .isInstanceOf(PreguntaNoEncontradaException.class)
                .hasMessage("No existe la pregunta con id 99");

        verify(preguntaRepository, never()).delete(any());
    }
}