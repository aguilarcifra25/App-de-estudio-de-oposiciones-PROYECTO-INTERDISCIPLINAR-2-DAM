package com.salesianos.dam.oposiciones.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EstadisticaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin@admin.com", roles = "ADMIN")
    void adminVeSusPreguntasFalladas() throws Exception {
        mockMvc.perform(get("/estadisticas/falladas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].intentos").value(2))
                .andExpect(jsonPath("$[0].fallos").value(1))
                .andExpect(jsonPath("$[0].porcentajeFallo").value(50.0));
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioSinFallosRecibeListaVaciaAunqueOtrosHayanFallado() throws Exception {
        mockMvc.perform(get("/estadisticas/falladas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "admin@admin.com", roles = "ADMIN")
    void respetaElLimite() throws Exception {
        mockMvc.perform(get("/estadisticas/falladas").param("limite", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void sinLoginRecibe401() throws Exception {
        mockMvc.perform(get("/estadisticas/falladas"))
                .andExpect(status().isUnauthorized());
    }
}