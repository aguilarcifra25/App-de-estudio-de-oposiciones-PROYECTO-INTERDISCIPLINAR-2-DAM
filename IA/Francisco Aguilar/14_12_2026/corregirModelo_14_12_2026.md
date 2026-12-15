-------- Claude -------------------------------------------

Compórtate como un experto en modelo de datos. Dime si es correcto este modelo de usuario según las especificaciones del proyectopackage com.salesianos.dam.oposiciones.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Usuario {

    @Id @GeneratedValue
    private Long id;

    private String nombre;
    private String email;
    private String password;
    private boolean activo;
    private Instant fechaAlta;

    private Rol rol;

}

Todavía no es correcto. Los atributos y sus tipos coinciden con el modelo, pero faltan casi todas las restricciones y hay tres fallos que causarían problemas.

Fallos importantes

Problema	Consecuencia	Solución
rol sin @Enumerated(EnumType.STRING)	Se guarda como número (0, 1), y reordenar el enum cambiaría los roles	Añadir la anotación
rol y activo sin valor por defecto	El usuario nace con rol = null y activo = false	@Builder.Default con USER y true
@ToString incluye password	El hash puede acabar en los logs	@ToString.Exclude

Restricciones que faltan

Atributo	Según el modelo	Falta
nombre	Obligatorio, 100	nullable = false, length = 100
email	Obligatorio, único, 150	nullable = false, unique = true, length = 150
password	Obligatorio, 100	nullable = false, length = 100
rol	Obligatorio	nullable = false
fechaAlta	Automática	@CreationTimestamp, updatable = false

Entidad corregida

java
package com.salesianos.dam.oposiciones.usuarios.model;

import jakarta.persistence.*;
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

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @ToString.Exclude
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