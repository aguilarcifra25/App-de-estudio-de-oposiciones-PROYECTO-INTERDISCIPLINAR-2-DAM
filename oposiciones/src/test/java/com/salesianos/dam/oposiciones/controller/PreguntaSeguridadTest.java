package com.salesianos.dam.oposiciones.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PreguntaSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserPuedeListarPreguntas() throws Exception {
        mockMvc.perform(get("/preguntas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeCrearPreguntas() throws Exception {
        mockMvc.perform(post("/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "enunciado": "Pregunta de prueba",
                                  "explicacion": null,
                                  "respuestas": [
                                    { "texto": "A", "correcta": true },
                                    { "texto": "B", "correcta": false }
                                  ]
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Acceso denegado"));
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeEditarPreguntas() throws Exception {
        mockMvc.perform(put("/preguntas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "enunciado": "Cambio", "explicacion": null }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeBorrarPreguntas() throws Exception {
        mockMvc.perform(delete("/preguntas/1"))
                .andExpect(status().isForbidden());
    }
}