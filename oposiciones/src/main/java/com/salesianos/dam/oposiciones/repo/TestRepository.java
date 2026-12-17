package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestRepository extends JpaRepository<Test, Long> {

    List<Test> findByEtiquetasId(Long etiquetaId);

    //Lista solo los test activos
    List<Test> findByActivoTrue();

    //Lista todos los test creados por un usuario concreto
    List<Test> findByCreadorId(Long creadorId);

    //Busca test por nombre
    List<Test> findByNombreContainingIgnoreCase(String nombre);
}
