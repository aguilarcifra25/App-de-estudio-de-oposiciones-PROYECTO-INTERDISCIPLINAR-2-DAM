package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"realizacion_id", "pregunta_id"}))
public class RespuestaUsuario {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull(message = "La realización es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "realizacion_id", nullable = false)
    @ToString.Exclude
    private Realizacion realizacion;

    @NotNull(message = "La pregunta es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id", nullable = false)
    @ToString.Exclude
    private Pregunta pregunta;

    private Boolean acertada;

    @Column(precision = 5, scale = 2)
    private BigDecimal puntos;

    @Builder.Default
    @ManyToMany
    @JoinTable(name = "respuesta_usuario_opcion",
            joinColumns = @JoinColumn(name = "respuesta_usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "respuesta_id"))
    @ToString.Exclude
    private Set<Respuesta> opciones = new HashSet<>();

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RespuestaUsuario other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return RespuestaUsuario.class.hashCode();
    }
}