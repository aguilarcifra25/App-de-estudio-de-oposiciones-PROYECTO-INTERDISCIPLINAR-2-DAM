package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Usuario {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "{usuario.nombre.obligatorio}")
    @Size(max = 100, message = "{usuario.nombre.tamano}")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "{usuario.email.obligatorio}")
    @Email(message = "{usuario.email.formato}")
    @Size(max = 150, message = "{usuario.email.tamano}")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @ToString.Exclude
    @NotBlank(message = "{usuario.password.obligatorio}")
    @Column(nullable = false, length = 100)
    private String password;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Rol rol = Rol.USER;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaAlta;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Usuario.class.hashCode();
    }
}