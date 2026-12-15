package com.salesianos.dam.oposiciones.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PreguntaTestRepository extends JpaRepository<PreguntaTestRepository, Long> {
    //Obtener todas las preguntas ordenadas por su posicion
    List<PreguntaTestRepository> findByTestIdOrderByOrdenAsc(Long testId);

    //Compronar si una pregunta ya esta añadida a un test
    boolean existsByTestIdAndPreguntaId(Long testId, Long preguntaId);

    //Busca la relación concreta entre un test y una pregunta
    Optional<PreguntaTestRepository> findByTestIdAndPreguntaId(Long testId, Long preguntaId);
}
