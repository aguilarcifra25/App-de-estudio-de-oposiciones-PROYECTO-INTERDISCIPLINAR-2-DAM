package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Respuesta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {

    List<Respuesta> findByPreguntaIdOrderByIdAsc(Long preguntaId);

    Optional<Respuesta> findByIdAndPreguntaId(Long id, Long preguntaId);

    long countByPreguntaIdAndCorrectaTrueAndIdNot(Long preguntaId, Long id);
}