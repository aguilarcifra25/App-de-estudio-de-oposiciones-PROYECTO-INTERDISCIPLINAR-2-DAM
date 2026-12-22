package com.salesianos.dam.oposiciones.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ImportacionPreguntaControllerTest {

    private static final String CSV = """
            enunciado;explicacion;opciones;correctas
            ¿Pregunta importada en el test de integración?;;Sí|No;1
            ¿Pregunta sin correcta en el test de integración?;;Sí|No;
            """;

    @Autowired
    private MockMvc mockMvc;

    private MockMultipartFile fichero(String nombre, String contenido) {
        return new MockMultipartFile("fichero", nombre, "text/plain", contenido.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @WithMockUser(username = "admin@admin.com", roles = "ADMIN")
    void adminImportaUnCsvYRecibeLosRechazos() throws Exception {
        mockMvc.perform(multipart("/preguntas/importacion").file(fichero("preguntas.csv", CSV)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.importadas").value(1))
                .andExpect(jsonPath("$.rechazadas").value(1))
                .andExpect(jsonPath("$.rechazos[0].fila").value(3))
                .andExpect(jsonPath("$.rechazos[0].motivo").value("Una pregunta debe tener al menos 1 respuesta correcta"));
    }

    @Test
    @WithMockUser(username = "admin@admin.com", roles = "ADMIN")
    void ficheroConOtroFormatoDevuelve400() throws Exception {
        mockMvc.perform(multipart("/preguntas/importacion").file(fichero("preguntas.txt", "hola")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Solo se admiten ficheros .csv o .json"));
    }

    @Test
    @WithMockUser(username = "admin@admin.com", roles = "ADMIN")
    void sinFicheroDevuelve400() throws Exception {
        mockMvc.perform(multipart("/preguntas/importacion"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "carlos.perez@email.com", roles = "USER")
    void usuarioUserNoPuedeImportar() throws Exception {
        mockMvc.perform(multipart("/preguntas/importacion").file(fichero("preguntas.csv", CSV)))
                .andExpect(status().isForbidden());
    }
}