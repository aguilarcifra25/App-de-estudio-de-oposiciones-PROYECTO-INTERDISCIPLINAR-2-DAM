package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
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
class RespuestaSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PreguntaRepository preguntaRepository;

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserRecibe403() throws Exception {
        mockMvc.perform(get("/preguntas/1/respuestas"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Acceso denegado"));
    }

    @Test
    @WithMockUser(username = "admin@salesianos.edu", roles = "ADMIN")
    void adminVeLasRespuestas() throws Exception {
        Long id = preguntaRepository.findAll().getFirst().getId();

        mockMvc.perform(get("/preguntas/" + id + "/respuestas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texto").exists())
                .andExpect(jsonPath("$[0].correcta").exists());
    }

    @Test
    @WithMockUser(username = "admin@salesianos.edu", roles = "ADMIN")
    void adminConPreguntaInexistenteRecibe404() throws Exception {
        mockMvc.perform(get("/preguntas/999999/respuestas"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la pregunta con id 999999"));
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeCrearRespuestas() throws Exception {
        mockMvc.perform(post("/preguntas/1/respuestas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "Nueva opción", "correcta": false }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeEditarRespuestas() throws Exception {
        mockMvc.perform(put("/preguntas/1/respuestas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "texto": "Cambio", "correcta": true }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeBorrarRespuestas() throws Exception {
        mockMvc.perform(delete("/preguntas/1/respuestas/1"))
                .andExpect(status().isForbidden());
    }
}