package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.model.Usuario;
import io.micrometer.observation.ObservationFilter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    List<Usuario> findAllByOrderByNombreAsc();
    List<Usuario> findByActivoOrderByNombreAsc(boolean activo);

    Optional<Usuario> findByEmail(String email);
}
