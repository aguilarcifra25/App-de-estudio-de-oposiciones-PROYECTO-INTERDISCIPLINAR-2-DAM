package com.salesianos.dam.oposiciones.repo.Test;

import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.PreguntaTest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PreguntaTestRepository extends JpaRepository<PreguntaTest, Long> {

    @EntityGraph(attributePaths = "pregunta")
    List<PreguntaTest> findByTestIdOrderByOrdenAsc(Long testId);

    boolean existsByTestIdAndPreguntaId(Long testId, Long preguntaId);

    Optional<PreguntaTest> findByTestIdAndPreguntaId(Long testId, Long preguntaId);

    @EntityGraph(attributePaths = {"pregunta", "pregunta.respuestas"})
    @Query("select pt from PreguntaTest pt where pt.test.id = :testId order by pt.orden")
    List<PreguntaTest> findExamenByTestId(@Param("testId") Long testId);

    boolean existsByTestIdAndOrdenAndPreguntaIdNot(Long testId, Integer orden, Long preguntaId);
    @Query("""
            SELECT DISTINCT pt.pregunta
            FROM PreguntaTest pt
            JOIN pt.test t
            JOIN t.etiquetas e
            JOIN pt.pregunta p
            WHERE e.id = :etiquetaId
              AND t.simulacro = false
              AND p.activa = true
            """)
    List<Pregunta> findPreguntasActivasByEtiquetaId(@Param("etiquetaId") Long etiquetaId);
}
