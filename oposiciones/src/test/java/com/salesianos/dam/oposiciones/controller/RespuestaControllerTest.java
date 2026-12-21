package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.pregunta.RespuestaResponse;
import com.salesianos.dam.oposiciones.error.GlobalExceptionHandler;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestaNoEncontradaException;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.service.RespuestaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RespuestaControllerTest {

    private RespuestaService respuestaService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        respuestaService = mock(RespuestaService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new RespuestaController(respuestaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void crearConTextoVacioDevuelve400() throws Exception {
        mockMvc.perform(post("/preguntas/1/respuestas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "   ", "correcta": false }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos no válidos"))
                .andExpect(jsonPath("$.errores[0].campo").value("texto"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El texto de la respuesta es obligatorio"));

        verifyNoInteractions(respuestaService);
    }

    @Test
    void crearDevuelve201ConLocation() throws Exception {
        when(respuestaService.crear(eq(1L), any()))
                .thenReturn(new RespuestaResponse(20L, "@EmbeddedId", false, true));

        mockMvc.perform(post("/preguntas/1/respuestas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "@EmbeddedId", "correcta": false }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/preguntas/1/respuestas/20"))
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.texto").value("@EmbeddedId"));
    }

    @Test
    void crearEnPreguntaInexistenteDevuelve404() throws Exception {
        when(respuestaService.crear(eq(99L), any())).thenThrow(new PreguntaNoEncontradaException(99L));

        mockMvc.perform(post("/preguntas/99/respuestas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "@Id", "correcta": true }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la pregunta con id 99"));
    }

    @Test
    void actualizarDevuelve200() throws Exception {
        when(respuestaService.actualizar(eq(1L), eq(11L), any()))
                .thenReturn(new RespuestaResponse(11L, "@EmbeddedId", false, true));

        mockMvc.perform(put("/preguntas/1/respuestas/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "@EmbeddedId", "correcta": false }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("@EmbeddedId"));
    }

    @Test
    void desmarcarLaUnicaCorrectaDevuelve400() throws Exception {
        when(respuestaService.actualizar(eq(1L), eq(10L), any()))
                .thenThrow(RespuestasNoValidasException.unicaCorrecta());

        mockMvc.perform(put("/preguntas/1/respuestas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "@Id", "correcta": false }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Regla de negocio incumplida"))
                .andExpect(jsonPath("$.detail").value("No se puede desmarcar la única respuesta correcta de la pregunta"));
    }

    @Test
    void actualizarConTextoVacioDevuelve400() throws Exception {
        mockMvc.perform(put("/preguntas/1/respuestas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "", "correcta": true }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("texto"));

        verifyNoInteractions(respuestaService);
    }

    @Test
    void borrarDevuelve204() throws Exception {
        mockMvc.perform(delete("/preguntas/1/respuestas/12"))
                .andExpect(status().isNoContent());

        verify(respuestaService).borrar(1L, 12L);
    }

    @Test
    void borrarDejandoUnaSolaDevuelve400() throws Exception {
        doThrow(RespuestasNoValidasException.borrarDejaMenosDeDos())
                .when(respuestaService).borrar(1L, 11L);

        mockMvc.perform(delete("/preguntas/1/respuestas/11"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Regla de negocio incumplida"))
                .andExpect(jsonPath("$.detail").value("No se puede borrar: la pregunta debe conservar al menos 2 respuestas"));
    }

    @Test
    void borrarRespuestaInexistenteDevuelve404() throws Exception {
        doThrow(new RespuestaNoEncontradaException(1L, 99L))
                .when(respuestaService).borrar(1L, 99L);

        mockMvc.perform(delete("/preguntas/1/respuestas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la respuesta 99 en la pregunta 1"));
    }
}