package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Test {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nombre;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    @Column(length = 1000)
    private String descripcion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    // true = simulacro personal: solo lo ve y lo puede realizar su creador
    @Builder.Default
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean simulacro = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaCreacion;

    @NotNull(message = "El creador del test es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creador_id", nullable = false)
    @ToString.Exclude
    private Usuario creador;

    // Lado propietario de la relación N:M: tabla intermedia test_etiqueta
    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "test_etiqueta",
            joinColumns = @JoinColumn(name = "test_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id")
    )
    @ToString.Exclude
    private Set<Etiqueta> etiquetas = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private Set<PreguntaTest> preguntas = new HashSet<>();

    // Helpers bidireccionales para mantener sincronizada la relación en memoria
    public void addPregunta(PreguntaTest preguntaTest) {
        preguntas.add(preguntaTest);
        preguntaTest.setTest(this);
    }

    public void removePregunta(PreguntaTest preguntaTest) {
        preguntas.remove(preguntaTest);
        preguntaTest.setTest(null);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Test other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Test.class.hashCode();
    }
}