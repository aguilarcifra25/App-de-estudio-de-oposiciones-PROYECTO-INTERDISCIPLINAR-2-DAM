package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder

@NamedEntityGraph(
        name = "Realizacion.conRespuestasYOpciones",
        attributeNodes = {
                @NamedAttributeNode("test"),
                @NamedAttributeNode(
                        value = "respuestas",
                        subgraph = "respuestas-subgraph"
                )
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "respuestas-subgraph",
                        type = RespuestaUsuario.class,
                        attributeNodes = {
                                @NamedAttributeNode("pregunta"),
                                @NamedAttributeNode("opciones")
                        }
                )
        }
)

@Entity
public class Realizacion {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull(message = "El usuario de la realización es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @ToString.Exclude
    private Usuario usuario;

    @NotNull(message = "El test de la realización es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id", nullable = false)
    @ToString.Exclude
    private Test test;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.EN_CURSO;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaInicio;

    private Instant fechaEnvio;

    @Column(precision = 7, scale = 2)
    private BigDecimal puntuacionObtenida;

    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal puntuacionMaxima;

    @Builder.Default
    @OneToMany(mappedBy = "realizacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private Set<RespuestaUsuario> respuestas = new HashSet<>();

    public void addRespuestaUsuario(RespuestaUsuario respuestaUsuario) {
        respuestas.add(respuestaUsuario);
        respuestaUsuario.setRealizacion(this);
    }

    public void removeRespuestaUsuario(RespuestaUsuario respuestaUsuario) {
        respuestas.remove(respuestaUsuario);
        respuestaUsuario.setRealizacion(null);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Realizacion other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Realizacion.class.hashCode();
    }
}