package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Pregunta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    Optional<Pregunta> findByEnunciado(String enunciado);

    @EntityGraph(attributePaths = "creador")
    @Query("""
            select p from Pregunta p
            where lower(p.enunciado) like lower(concat('%', :texto, '%'))
              and (:activa is null or p.activa = :activa)
            """)
    Page<Pregunta> buscar(@Param("texto") String texto,
                          @Param("activa") Boolean activa,
                          Pageable pageable);

    @EntityGraph(attributePaths = {"creador", "respuestas"})
    Optional<Pregunta> findConDetalleById(Long id);

    @Query("""
            select case when count(pt) > 0 then true else false end
            from PreguntaTest pt
            where pt.pregunta.id = :id
            """)
    boolean estaEnAlgunTest(@Param("id") Long id);

    @Query("""
            select case when count(ru) > 0 then true else false end
            from RespuestaUsuario ru
            where ru.pregunta.id = :id
            """)
    boolean tieneRespuestasDeUsuarios(@Param("id") Long id);
}