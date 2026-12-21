package com.salesianos.dam.oposiciones.controller;

import com.salesianos.dam.oposiciones.dto.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.service.TestService;
import com.salesianos.dam.oposiciones.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticasTestController {
    private final TestService testService;
    private final UsuarioService usuarioService;

    @GetMapping("/etiquetas")
    public List<EtiquetaNotaMediaDto> notaMediaPorEtiqueta(){
        return testService.notaMediaPorEtiqueta(usuarioActualId());
    }

    @GetMapping("/tests-por-semana")
    public ResponseEntity<List<TestsPorSemanaDto>> getTestsPorSemana(
            Authentication authentication,
            @RequestParam(defaultValue = "8") int semanas
    ) {
        Long usuarioId = usuarioService.buscarPorEmail(authentication.getName()).id();
        return ResponseEntity.ok(testService.obtenerTestsPorSemana(usuarioId, semanas));
    }

    private Long usuarioActualId() {
        return 1L;
    }
}
