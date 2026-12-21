package com.salesianos.dam.oposiciones.repo;

import com.salesianos.dam.oposiciones.dto.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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

    @Query("""
            SELECT new com.salesianos.dam.oposiciones.dto.estadistica.TestsPorSemanaDto(
                CAST(EXTRACT(YEAR FROM r.fechaFin) AS integer),
                CAST(EXTRACT(WEEK FROM r.fechaFin) AS integer),
                COUNT(r.id),
                AVG((CAST(r.puntuacionObtenida AS double) / CAST(r.puntuacionMaxima AS double)) * 10.0)
            )
            FROM Realizacion r
            WHERE r.usuario.id = :usuarioId
              AND r.estado = :estado
              AND r.fechaFin >= :desde
              AND r.puntuacionMaxima > 0
              AND r.puntuacionObtenida IS NOT NULL
            GROUP BY EXTRACT(YEAR FROM r.fechaFin), EXTRACT(WEEK FROM r.fechaFin)
            ORDER BY EXTRACT(YEAR FROM r.fechaFin) ASC, EXTRACT(WEEK FROM r.fechaFin) ASC
            """)
    List<TestsPorSemanaDto> obtenerTestsPorSemana(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") Estado estado,
            @Param("desde") LocalDateTime desde
    );
}