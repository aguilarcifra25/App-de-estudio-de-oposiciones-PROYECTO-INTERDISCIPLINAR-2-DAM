package com.salesianos.dam.oposiciones.Error;

import com.salesianos.dam.oposiciones.error.GlobalExceptionHandler;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaEnUsoException;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.error.pregunta.PreguntaNoEncontradaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @RestController
    static class ControladorPrueba {

        @GetMapping("/prueba/no-encontrada")
        void noEncontrada() {
            throw new PreguntaNoEncontradaException(99L);
        }

        @GetMapping("/prueba/en-uso")
        void enUso() {
            throw new PreguntaEnUsoException(5L);
        }

        @GetMapping("/prueba/sin-correcta")
        void sinCorrecta() {
            throw RespuestasNoValidasException.sinCorrecta();
        }
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControladorPrueba())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void preguntaNoEncontradaDevuelve404EnProblemDetails() throws Exception {
        mockMvc.perform(get("/prueba/no-encontrada"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.detail").value("No existe la pregunta con id 99"));
    }

    @Test
    void preguntaEnUsoDevuelve409() throws Exception {
        mockMvc.perform(get("/prueba/en-uso"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflicto"));
    }

    @Test
    void reglaDeNegocioDevuelve400() throws Exception {
        mockMvc.perform(get("/prueba/sin-correcta"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Una pregunta debe tener al menos 1 respuesta correcta"));
    }
}