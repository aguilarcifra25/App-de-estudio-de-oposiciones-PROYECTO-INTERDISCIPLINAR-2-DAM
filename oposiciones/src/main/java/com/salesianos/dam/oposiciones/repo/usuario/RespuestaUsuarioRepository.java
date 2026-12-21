package com.salesianos.dam.oposiciones.repo.usuario;

import com.salesianos.dam.oposiciones.model.RespuestaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RespuestaUsuarioRepository extends JpaRepository<RespuestaUsuario, Long> {

    boolean existsByRealizacionIdAndPreguntaId(Long realizacionId, Long preguntaId);

    Optional<RespuestaUsuario> findByRealizacionIdAndPreguntaId(
            Long realizacionId,
            Long preguntaId
    );

    List<RespuestaUsuario> findByRealizacionId(Long realizacionId);

}