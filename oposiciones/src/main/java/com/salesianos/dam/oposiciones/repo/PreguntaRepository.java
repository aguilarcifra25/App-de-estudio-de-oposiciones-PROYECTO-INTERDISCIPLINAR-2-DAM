package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
}
