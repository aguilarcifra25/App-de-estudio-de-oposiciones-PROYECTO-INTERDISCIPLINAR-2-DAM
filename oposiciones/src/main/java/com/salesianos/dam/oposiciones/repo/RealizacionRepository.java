package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.dto.pregunta.PreguntaFalladaResponse;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.Realizacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

        Optional<Pregunta> findByEnunciado(String enunciado);

        boolean existsByEnunciadoIgnoreCase(String enunciado);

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

        @Query("""
                select new com.salesianos.dam.oposiciones.dto.PreguntaFalladaResponse(
                    p.id,
                    p.enunciado,
                    count(ru),
                    cast(sum(case when ru.acertada = false then 1 else 0 end) as Long)
                )
                from RespuestaUsuario ru
                join ru.realizacion r
                join ru.pregunta p
                where lower(r.usuario.email) = lower(:email)
                  and r.estado = com.salesianos.dam.oposiciones.model.Estado.ENVIADA
                  and ru.acertada is not null
                group by p.id, p.enunciado
                having sum(case when ru.acertada = false then 1 else 0 end) > 0
                order by sum(case when ru.acertada = false then 1 else 0 end) desc, p.id asc
                """)
        List<PreguntaFalladaResponse> buscarMasFalladas(@Param("email") String email, Pageable pageable);

        List<Pregunta> findByCreadorId(Long creadorId);
    }
}