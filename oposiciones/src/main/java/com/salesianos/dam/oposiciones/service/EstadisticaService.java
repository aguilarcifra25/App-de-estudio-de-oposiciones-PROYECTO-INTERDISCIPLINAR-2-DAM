package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaFalladaResponse;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstadisticaService {

    static final int LIMITE_MINIMO = 1;
    static final int LIMITE_MAXIMO = 50;

    private final RealizacionRepository.PreguntaRepository preguntaRepository;

    @Transactional(readOnly = true)
    public List<PreguntaFalladaResponse> preguntasMasFalladas(String email, int limite) {
        int tamanio = Math.clamp(limite, LIMITE_MINIMO, LIMITE_MAXIMO);
        return preguntaRepository.buscarMasFalladas(email, PageRequest.of(0, tamanio));
    }
}