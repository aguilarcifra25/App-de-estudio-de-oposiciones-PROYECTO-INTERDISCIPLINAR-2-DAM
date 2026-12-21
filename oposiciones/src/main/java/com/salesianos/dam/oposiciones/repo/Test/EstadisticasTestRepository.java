package com.salesianos.dam.oposiciones.repo.Test;

import com.salesianos.dam.oposiciones.dto.test.TestsPorSemanaDto;
import com.salesianos.dam.oposiciones.dto.etiqueta.EtiquetaNotaMediaDto;
import com.salesianos.dam.oposiciones.model.Estado;
import com.salesianos.dam.oposiciones.model.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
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

    @Query(value = """
        SELECT
            CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT) AS anio,
            CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT) AS semana,
            COUNT(r.id) AS totalTests,
            CAST(AVG((CAST(r.puntuacion_obtenida AS DOUBLE PRECISION) / CAST(r.puntuacion_maxima AS DOUBLE PRECISION)) * 10.0) AS DOUBLE PRECISION) AS notaMedia
        FROM realizacion r
        WHERE r.usuario_id = :usuarioId
          AND r.estado = :estado
          AND r.fecha_envio >= :desde
          AND r.puntuacion_maxima > 0
          AND r.puntuacion_obtenida IS NOT NULL
        GROUP BY CAST(EXTRACT(YEAR FROM r.fecha_envio) AS INT), CAST(EXTRACT(WEEK FROM r.fecha_envio) AS INT)
        ORDER BY anio ASC, semana ASC
        """, nativeQuery = true)
    List<TestsPorSemanaDto> obtenerTestsPorSemana(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") String estado,
            @Param("desde") Instant desde
    );
}