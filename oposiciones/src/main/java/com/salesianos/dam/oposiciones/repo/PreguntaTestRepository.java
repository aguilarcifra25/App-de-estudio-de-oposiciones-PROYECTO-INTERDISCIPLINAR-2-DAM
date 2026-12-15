package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.PreguntaTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PreguntaTestRepository extends JpaRepository<PreguntaTest, Long> {

    List<PreguntaTest> findByTestIdOrderByOrdenAsc(Long testId);

    boolean existsByTestIdAndPreguntaId(Long testId, Long preguntaId);

    Optional<PreguntaTest> findByTestIdAndPreguntaId(Long testId, Long preguntaId);
}
