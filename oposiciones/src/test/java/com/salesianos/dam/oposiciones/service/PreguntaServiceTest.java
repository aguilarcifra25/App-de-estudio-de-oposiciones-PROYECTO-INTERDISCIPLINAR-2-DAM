package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.PreguntaResponse;
import com.salesianos.dam.oposiciones.error.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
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
class PreguntaServiceTest {

    @Mock
    private PreguntaRepository preguntaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PreguntaService preguntaService;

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
        Usuario admin = Usuario.builder()
                .id(1L)
                .nombre("Administrador")
                .email("admin@salesianos.edu")
                .password("x")
                .rol(Rol.ADMIN)
                .build();

        when(usuarioRepository.findByEmail("admin@salesianos.edu")).thenReturn(Optional.of(admin));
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
        assertThat(respuesta.respuestas()).filteredOn(RespuestaResponse -> RespuestaResponse.correcta()).hasSize(1);
    }
}