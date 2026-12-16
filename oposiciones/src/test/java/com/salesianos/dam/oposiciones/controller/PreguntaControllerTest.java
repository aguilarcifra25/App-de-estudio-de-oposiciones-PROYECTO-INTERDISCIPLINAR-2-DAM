package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.error.GlobalExceptionHandler;
import com.salesianos.dam.oposiciones.error.PreguntaNoEncontradaException;
import com.salesianos.dam.oposiciones.service.PreguntaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreguntaControllerTest {

    private PreguntaService preguntaService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        preguntaService = mock(PreguntaService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PreguntaController(preguntaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void actualizarConEnunciadoVacioDevuelve400() throws Exception {
        mockMvc.perform(put("/preguntas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "enunciado": "   ", "explicacion": "Algo" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos no válidos"))
                .andExpect(jsonPath("$.errores[0].campo").value("enunciado"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El enunciado es obligatorio"));

        verifyNoInteractions(preguntaService);
    }

    @Test
    void actualizarPreguntaInexistenteDevuelve404() throws Exception {
        when(preguntaService.actualizar(eq(99L), any())).thenThrow(new PreguntaNoEncontradaException(99L));

        mockMvc.perform(put("/preguntas/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "enunciado": "Nuevo enunciado", "explicacion": null }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la pregunta con id 99"));
    }
}