package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.RealizacionDetalleDto;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import com.salesianos.dam.oposiciones.model.Realizacion;
import com.salesianos.dam.oposiciones.model.Test;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.TestRepository;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RealizacionService {

    private final RealizacionRepository realizacionRepository;
    private final TestRepository testRepository;
    private final PreguntaTestRepository preguntaTestRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public RealizacionDetalleDto crear(Long testId, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Test test = testRepository.findById(testId)
                .filter(Test::isActivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test no encontrado"));

        List<PreguntaTest> preguntas = preguntaTestRepository.findExamenByTestId(testId).stream()
                .filter(pt -> pt.getPregunta().isActiva())
                .toList();

        if (preguntas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El test no tiene preguntas");
        }

        BigDecimal puntuacionMaxima = preguntas.stream()
                .map(PreguntaTest::getPuntuacion)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Realizacion realizacion = Realizacion.builder()
                .usuario(usuario)
                .test(test)
                .puntuacionMaxima(puntuacionMaxima)
                .build();

        realizacionRepository.saveAndFlush(realizacion);

        return RealizacionDetalleDto.from(realizacion, preguntas);
    }
}