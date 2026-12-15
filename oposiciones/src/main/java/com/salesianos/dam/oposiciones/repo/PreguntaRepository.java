package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    Optional<Pregunta> findByEnunciado(String enunciado);

}
