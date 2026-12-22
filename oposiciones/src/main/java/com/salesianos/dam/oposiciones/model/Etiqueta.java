package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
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

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "{etiqueta.nombre.obligatorio}")
    @Size(max = 40, message = "{etiqueta.nombre.tamano}")
    @Column(nullable = false, length = 40, unique = true)
    private String nombre;

    @Column(length = 20)
    @Pattern(
            regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" +
                    "\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$",
            message = "{etiqueta.color.formato}"
    )
    private String color;
}