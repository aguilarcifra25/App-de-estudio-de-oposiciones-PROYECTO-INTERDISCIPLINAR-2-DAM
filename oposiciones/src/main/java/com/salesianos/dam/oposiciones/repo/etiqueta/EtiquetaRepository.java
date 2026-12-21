package com.salesianos.dam.oposiciones.repo.etiqueta;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    List<Etiqueta> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    List<Etiqueta> findAllByOrderByNombreAsc();
}
