package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.RespuestaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaUsuarioRepository extends JpaRepository<RespuestaUsuario, Long> {

    boolean existsByRealizacionIdAndPreguntaId(Long realizacionId, Long preguntaId);

}