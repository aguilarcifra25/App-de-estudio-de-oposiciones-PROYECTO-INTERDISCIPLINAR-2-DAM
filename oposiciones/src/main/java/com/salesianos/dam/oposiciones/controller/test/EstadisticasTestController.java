package com.salesianos.dam.oposiciones.controller.test;

import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticasTestController {
    private final TestService testService;

    @GetMapping("/etiquetas")
    public List<EtiquetaNotaMediaDto> notaMediaPorEtiqueta(){
        return testService.notaMediaPorEtiqueta(usuarioActualId());
    }

    private Long usuarioActualId() {
        return 1L;
    }
}
