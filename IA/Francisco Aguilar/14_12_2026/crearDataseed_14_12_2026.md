-------- Gemini -------------------------------------------

User prompt: Comportate como un programador experto de SpringBoot. Sabiendo que tenemos dos entidades Usuario y Etiqueta con repositorios que extienden a JpaRepository, genera una clase dataseed con algunos datos de ejemplo. Estas son las clases:

Response: Parece que olvidaste pegar el código de las clases Usuario y Etiqueta al final de tu mensaje ("Estas son las clases:").
Para generar la clase DataSeed exacta (respetando sus atributos, constructores o @Builder, relaciones entre ambas y el uso de PasswordEncoder si tienes Spring Security configurado), pégamelas en tu siguiente respuesta y la creo al momento.

User prompt: package com.salesianos.dam.oposiciones.model; import jakarta.persistence.*; import jakarta.validation.constraints.Email; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size; import lombok.*; import org.hibernate.annotations.CreationTimestamp; import java.time.Instant; @Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor @Builder @Entity public class Usuario { @Id @GeneratedValue private Long id; @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede superar los 100 caracteres") @Column(nullable = false, length = 100) private String nombre; @NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") @Size(max = 150, message = "El email no puede superar los 150 caracteres") @Column(nullable = false, unique = true, length = 150) private String email; @ToString.Exclude @NotBlank(message = "La contraseña es obligatoria") @Column(nullable = false, length = 100) private String password; @Builder.Default @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private Rol rol = Rol.USER; @Builder.Default @Column(nullable = false) private boolean activo = true; @CreationTimestamp @Column(nullable = false, updatable = false) private Instant fechaAlta; @Override public final boolean equals(Object o) { if (this == o) return true; if (!(o instanceof Usuario other)) return false; return id != null && id.equals(other.getId()); } @Override public final int hashCode() { return Usuario.class.hashCode(); } }

Response: Ya tenemos la clase Usuario, pero falta pegar el código de la clase Etiqueta para conocer sus atributos exactos (por ejemplo, si el campo del color que comentabas antes se llama colorRgb, si tiene nombre, descripción o relación @ManyToOne / @ManyToMany con Usuario).
Pégamela aquí y te devuelvo directamente la clase DataSeed completa con @Component y CommandLineRunner (o @PostConstruct), inyectando PasswordEncoder para cifrar las contraseñas de Usuario.

User prompt: package com.salesianos.dam.oposiciones.model; import jakarta.persistence.Column; import jakarta.persistence.Entity; import jakarta.persistence.GeneratedValue; import jakarta.persistence.Id; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Pattern; import jakarta.validation.constraints.Size; import lombok.*; @Getter @Setter @ToString @NoArgsConstructor @AllArgsConstructor @Builder @Entity public class Etiqueta { @Id @GeneratedValue private Long id; @NotBlank(message = "El nombre es obligatorio") @Size(max = 40, message = "El nombre no puede superar los 40 caracteres") @Column(nullable = false, length = 40, unique = true) private String nombre; @Column(length = 7) @Pattern( regexp = "^rgb\\(\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])" + "\\s*,\\s*(?:1?[0-9]{1,2}|2[0-4][0-9]|25[0-5])\\s*\\)$", message = "El formato debe ser rgb(R, G, B) con valores entre 0 y 255" ) private String color; }

Response: Aquí tienes la clase DataSeed lista para tu proyecto en com.salesianos.dam.oposiciones, utilizando CommandLineRunner e inyectando tus repositorios y PasswordEncoder (ya que tienes spring-boot-starter-security en el proyecto):
package com.salesianos.dam.oposiciones.config;

import com.salesianos.dam.oposiciones.model.Etiqueta;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repository.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeed implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        cargarUsuarios();
        cargarEtiquetas();
    }

    private void cargarUsuarios() {
        if (usuarioRepository.count() == 0) {
            List<Usuario> usuarios = List.of(
                    Usuario.builder()
                            .nombre("Administrador")
                            .email("admin@salesianos.edu")
                            .password(passwordEncoder.encode("Admin1234!"))
                            .rol(Rol.ADMIN)
                            .activo(true)
                            .build(),
                    Usuario.builder()
                            .nombre("Carlos Pérez")
                            .email("carlos.perez@email.com")
                            .password(passwordEncoder.encode("User1234!"))
                            .rol(Rol.USER)
                            .activo(true)
                            .build(),
                    Usuario.builder()
                            .nombre("Laura Gómez")
                            .email("laura.gomez@email.com")
                            .password(passwordEncoder.encode("User1234!"))
                            .rol(Rol.USER)
                            .activo(false)
                            .build()
            );

            usuarioRepository.saveAll(usuarios);
        }
    }

    private void cargarEtiquetas() {
        if (etiquetaRepository.count() == 0) {
            List<Etiqueta> etiquetas = List.of(
                    Etiqueta.builder()
                            .nombre("Constitución")
                            .color("rgb(220, 53, 69)")
                            .build(),
                    Etiqueta.builder()
                            .nombre("Derecho Administrativo")
                            .color("rgb(13, 110, 253)")
                            .build(),
                    Etiqueta.builder()
                            .nombre("Informática Básica")
                            .color("rgb(25, 135, 84)")
                            .build(),
                    Etiqueta.builder()
                            .nombre("Psicotécnicos")
                            .color("rgb(255, 193, 7)")
                            .build()
            );

            etiquetaRepository.saveAll(etiquetas);
        }
    }
}


⚠️ Detalle importante detectado en tu entidad Etiqueta
Fíjate en la definición de color en Etiqueta:
@Column(length = 7)
@Pattern(regexp = "^rgb\\(...")
private String color;


Un valor válido como "rgb(220, 53, 69)" o "rgb(255, 255, 255)" ocupa entre 12 y 18 caracteres, por lo que length = 7 lanzará un error de truncado (Data truncation: Data too long for column 'color') en H2/PostgreSQL al guardar el DataSeed.
Cámbialo a @Column(length = 18) (o length = 20 para mayor margen) antes de arrancar la aplicación para que las inserciones funcionen sin problemas.
(Nota: Si aún no has configurado un @Bean de PasswordEncoder en tu clase de seguridad, avísame o elimina temporalmente passwordEncoder.encode(...) dejando el texto plano hasta que configures Spring Security).