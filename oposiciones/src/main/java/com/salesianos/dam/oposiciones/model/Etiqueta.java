package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Etiqueta {

    @Id @GeneratedValue
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40, message = "El nombre no puede superar los 40 caracteres")
    @Column(nullable = false, length = 40, unique = true)
    private String nombre;

    @Column(length = 20)
    @Pattern(
            regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" +
                    "\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$",
            message = "El formato debe ser rgb(R, G, B) con valores entre 0 y 255"
    )
    private String color;
}
