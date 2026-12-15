----------- Gemini --------------

Conversación con Gemini

Comportate como un programador experto en spring boot y crea las siguientes entidades:


Pregunta (carril B)

Atributo

Tipo

Restricciones

id

Long

PK

enunciado

String(1000)

Obligatorio

explicacion

String(2000)

Opcional, se muestra al revisar

activa

boolean

true por defecto

fechaCreacion

Instant

Automática

creador_id

Usuario

FK, obligatorio


Respuesta (carril B)

Atributo

Tipo

Restricciones

id

Long

PK

texto

String(500)

Obligatorio

correcta

boolean

Obligatorio

activa

boolean

true por defecto

pregunta_id

Pregunta

FK, obligatorio

Aquí tienes la implementación de las entidades Pregunta y Respuesta siguiendo exactamente el estilo, convenciones, paquete (com.salesianos.dam.oposiciones.model), validaciones de Jakarta y anotaciones de Lombok/Hibernate de tu proyecto
:
1. Entidad Pregunta
Java

package com.salesianos.dam.oposiciones.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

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
    @ToString.Exclude
    private List<Respuesta> respuestas = new ArrayList<>();

    // Helpers bidireccionales para mantener sincronizada la relación en memoria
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

2. Entidad Respuesta
Java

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

Decisiones técnicas clave aplicadas

    Consistencia con Usuario: Se mantiene el patrón de equals y hashCode seguro para proxies de Hibernate, @Builder.Default para los booleanos inicializados a true, y @CreationTimestamp con updatable = false para fechaCreacion
    .

    Rendimiento y seguridad con Lombok: Todas las relaciones (creador, pregunta y respuestas) llevan FetchType.LAZY para evitar consultas innecesarias (problema N+1) y @ToString.Exclude para prevenir bucles infinitos (StackOverflowError) o excepciones LazyInitializationException al imprimir objetos.

    Relación bidireccional con helpers: Aunque la clave foránea pregunta_id reside en Respuesta, incluir la lista respuestas en Pregunta con CascadeType.ALL, orphanRemoval = true y los métodos addRespuesta / removeRespuesta te permitirá guardar una pregunta junto con todas sus opciones en una sola llamada a preguntaRepository.save(pregunta).
