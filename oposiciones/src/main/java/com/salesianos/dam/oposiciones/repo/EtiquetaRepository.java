package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

}
