package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Realizacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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

}