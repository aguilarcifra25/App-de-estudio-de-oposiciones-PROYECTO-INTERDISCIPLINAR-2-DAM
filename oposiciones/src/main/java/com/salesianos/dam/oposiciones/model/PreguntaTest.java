package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "pregunta_test",
        uniqueConstraints = @UniqueConstraint(columnNames = {"test_id", "pregunta_id"})
)
public class PreguntaTest {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull(message = "El test es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id", nullable = false)
    @ToString.Exclude
    private Test test;

    @NotNull(message = "La pregunta es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id", nullable = false)
    @ToString.Exclude
    private Pregunta pregunta;

    @NotNull(message = "La puntuación es obligatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "La puntuación debe ser mayor que 0")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal puntuacion;

    @NotNull(message = "El orden es obligatorio")
    @Min(value = 1, message = "El orden debe ser 1 o más")
    @Column(nullable = false)
    private Integer orden;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PreguntaTest other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return PreguntaTest.class.hashCode();
    }
}