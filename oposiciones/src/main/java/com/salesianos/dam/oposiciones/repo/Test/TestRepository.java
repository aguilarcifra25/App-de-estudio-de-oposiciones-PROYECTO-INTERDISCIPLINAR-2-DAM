package com.salesianos.dam.oposiciones.repo.Test;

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

    // Lista solo los tests activos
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

    Page<Test> findByActivoTrue(Pageable pageable);

    Page<Test> findByActivoTrueAndEtiquetasId(Long etiquetaId, Pageable pageable);

    // Catálogo de un usuario: tests oficiales + SUS simulacros (nunca los de otros)
    @Query("""
            SELECT t FROM Test t
            WHERE t.activo = true
              AND (t.simulacro = false OR t.creador.id = :usuarioId)
            """)
    Page<Test> findCatalogoVisible(@Param("usuarioId") Long usuarioId, Pageable pageable);

    @Query(value = """
            SELECT DISTINCT t FROM Test t
            JOIN t.etiquetas e
            WHERE t.activo = true
              AND e.id = :etiquetaId
              AND (t.simulacro = false OR t.creador.id = :usuarioId)
            """,
            countQuery = """
            SELECT COUNT(DISTINCT t) FROM Test t
            JOIN t.etiquetas e
            WHERE t.activo = true
              AND e.id = :etiquetaId
              AND (t.simulacro = false OR t.creador.id = :usuarioId)
            """)
    Page<Test> findCatalogoVisiblePorEtiqueta(@Param("usuarioId") Long usuarioId,
                                              @Param("etiquetaId") Long etiquetaId,
                                              Pageable pageable);

    // Detalle de test activo con etiquetas y preguntas (HU-24)
    @Query("""
        SELECT DISTINCT t
        FROM Test t
        LEFT JOIN FETCH t.etiquetas
        LEFT JOIN FETCH t.preguntas pt
        LEFT JOIN FETCH pt.pregunta
        WHERE t.id = :id AND t.activo = true
        """)
    Optional<Test> findDetalleActivoById(@Param("id") Long id);

}