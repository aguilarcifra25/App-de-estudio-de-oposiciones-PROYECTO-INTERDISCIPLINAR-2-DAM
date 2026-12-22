package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Realizacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RealizacionRepository extends JpaRepository<Realizacion, Long> {

    Page<Realizacion> findByUsuarioId(Long usuarioId, Pageable pageable);

    Optional<Realizacion> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByTestId(Long testId);

    List<Realizacion> findByUsuarioIdAndEstadoOrderByFechaEnvioAsc(
            Long usuarioId,
            Estado estado
    );

    void deleteByUsuarioId(Long usuarioId);

    @EntityGraph(
            value = "Realizacion.conRespuestasYOpciones",
            type = EntityGraph.EntityGraphType.LOAD
    )
    Optional<Realizacion> findCompletaByIdAndUsuarioId(
            Long id,
            Long usuarioId
    );

    @EntityGraph(attributePaths = {"test"})
    Optional<Realizacion> findWithTestByIdAndUsuarioId(
            Long id,
            Long usuarioId
    );

    @Override
    @EntityGraph(attributePaths = {"test"})
    Optional<Realizacion> findById(Long id);

    @Query("""
    SELECT DISTINCT r
    FROM Realizacion r
    JOIN FETCH r.test
    LEFT JOIN FETCH r.respuestas ru
    LEFT JOIN FETCH ru.opciones
    WHERE r.id = :id
    AND r.usuario.id = :usuarioId
""")
    Optional<Realizacion> findCompletaConJoinFetch(
            @Param("id") Long id,
            @Param("usuarioId") Long usuarioId
    );

    Page<Realizacion> findBy(
            PredicateSpecification<Realizacion> spec,
            Pageable pageable
    );

}