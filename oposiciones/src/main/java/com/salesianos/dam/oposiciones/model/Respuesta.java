package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Respuesta {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El texto de la respuesta es obligatorio")
    @Size(max = 500, message = "El texto de la respuesta no puede superar los 500 caracteres")
    @Column(nullable = false, length = 500)
    private String texto;

    @Column(nullable = false)
    private boolean correcta;

    @Builder.Default
    @Column(nullable = false)
    private boolean activa = true;

    @NotNull(message = "La pregunta asociada es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id", nullable = false)
    @ToString.Exclude
    private Pregunta pregunta;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Respuesta other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Respuesta.class.hashCode();
    }
}