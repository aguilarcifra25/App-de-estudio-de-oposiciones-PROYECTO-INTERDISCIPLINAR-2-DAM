package com.salesianos.dam.oposiciones.repo.Test;

import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EstadisticasTestRepository extends JpaRepository<Test, Long> {

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto(
                e.id,
                e.nombre,
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0),
                COUNT(r.id)
            )
            FROM Realizacion r
            JOIN r.test t
            JOIN t.etiquetas e
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY e.id, e.nombre
            ORDER BY e.nombre ASC
            """)
    List<EtiquetaNotaMediaDto> calcularNotaMediaPorEtiqueta(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado
    );
}