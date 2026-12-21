package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.repo.etiqueta.EtiquetaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.salesianos.dam.oposiciones.controller.etiqueta.EtiquetaMapper;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaCreateRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EtiquetaServiceTest {

    @Mock
    EtiquetaRepository repository;
    @Spy
    EtiquetaMapper mapper = new EtiquetaMapper();
    @InjectMocks
    EtiquetaService service;

    @Test
    void crear_nombreRepetido_lanza409() {
        when(repository.existsByNombreIgnoreCase("Derecho")).thenReturn(true);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.crear(new EtiquetaCreateRequest("Derecho", "#FF0000")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void crear_datosValidos_devuelveDto() {
        when(repository.existsByNombreIgnoreCase("Derecho")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> {
            Etiqueta e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });

        var resp = service.crear(new EtiquetaCreateRequest(" Derecho ", "#FF0000"));

        assertEquals(1L, resp.id());
        assertEquals("Derecho", resp.nombre());
    }
}