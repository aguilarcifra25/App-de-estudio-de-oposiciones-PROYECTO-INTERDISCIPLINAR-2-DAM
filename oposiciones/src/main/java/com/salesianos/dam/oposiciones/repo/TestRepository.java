package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {

    List<Test> findByEtiquetasId(Long etiquetaId);

    //Lista solo los test activos
    List<Test> findByActivoTrue();

    @EntityGraph(attributePaths = {"etiquetas"})
    @Query("""
            SELECT DISTINCT t
            FROM Test t
            LEFT JOIN t.etiquetas e
            WHERE t.activo = true
              AND (:etiquetaId IS NULL OR e.id = :etiquetaId)
            """)
    Page<Test> findCatalogoActivos(@Param("etiquetaId") Long etiquetaId, Pageable pageable);

    @EntityGraph(attributePaths = {"etiquetas", "preguntas", "preguntas.pregunta"})
    @Query("SELECT t FROM Test t WHERE t.id = :id AND t.activo = true")
    Optional<Test> findDetalleActivoById(@Param("id") Long id);
}