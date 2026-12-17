package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Formula;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Pregunta {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El enunciado es obligatorio")
    @Size(max = 1000, message = "El enunciado no puede superar los 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String enunciado;

    @Size(max = 2000, message = "La explicación no puede superar los 2000 caracteres")
    @Column(length = 2000)
    private String explicacion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activa = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaCreacion;

    @NotNull(message = "El creador de la pregunta es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creador_id", nullable = false)
    @ToString.Exclude
    private Usuario creador;

    @Builder.Default
    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    @ToString.Exclude
    private List<Respuesta> respuestas = new ArrayList<>();

    @Formula("(select count(*) from respuesta r where r.pregunta_id = id)")
    @Setter(AccessLevel.NONE)
    private int numRespuestas;

    public void addRespuesta(Respuesta respuesta) {
        respuestas.add(respuesta);
        respuesta.setPregunta(this);
    }

    public void removeRespuesta(Respuesta respuesta) {
        respuestas.remove(respuesta);
        respuesta.setPregunta(null);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pregunta other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Pregunta.class.hashCode();
    }
}