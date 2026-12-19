package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Pregunta;
import com.salesianos.dam.oposiciones.model.RespuestaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RespuestaUsuarioRepository extends JpaRepository<RespuestaUsuario, Long> {

    boolean existsByRealizacionIdAndPreguntaId(Long realizacionId, Long preguntaId);

    Optional<RespuestaUsuario> findByRealizacionIdAndPreguntaId(
            Long realizacionId,
            Long preguntaId
    );

    List<RespuestaUsuario> findByRealizacionId(Long realizacionId);

    @Query("""
        select distinct r.pregunta
        from RespuestaUsuario r
        where r.realizacion.usuario.id = :usuarioId
          and r.realizacion.estado = :estado
          and r.acertada = false
          and r.pregunta.activa = true
        """)
    List<Pregunta> buscarFalladas(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado
    );

}