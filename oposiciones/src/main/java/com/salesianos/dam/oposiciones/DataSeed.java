package com.salesianos.dam.oposiciones;

import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RespuestaRepository;
import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import jakarta.annotation.PostConstruct;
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
    private final PreguntaRepository preguntaRepository;
    private final RespuestaRepository respuestaRepository;

    @Override
    public void run(String... args) {
        cargarUsuarios();
        cargarEtiquetas();
        cargarPreguntas();
        cargarRespuestas();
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

    private void cargarPreguntas() {
        if (preguntaRepository.count() == 0) {

            Usuario admin = usuarioRepository.findByEmail("admin@salesianos.edu")
                    .orElseThrow(() -> new IllegalStateException("No existe el usuario administrador"));

            Usuario carlos = usuarioRepository.findByEmail("carlos.perez@email.com")
                    .orElseThrow(() -> new IllegalStateException("No existe el usuario Carlos"));

            List<Pregunta> preguntas = List.of(
                    Pregunta.builder()
                            .enunciado("¿Qué anotación de JPA se usa para marcar la clave primaria de una entidad?")
                            .explicacion("@Id indica qué atributo es la clave primaria de la entidad.")
                            .creador(admin)
                            .build(),
                    Pregunta.builder()
                            .enunciado("¿Qué hace la opción orphanRemoval = true en una relación @OneToMany?")
                            .explicacion("Elimina de la base de datos los hijos que se quitan de la colección del padre.")
                            .creador(admin)
                            .build(),
                    Pregunta.builder()
                            .enunciado("¿Cuál es la diferencia entre FetchType.LAZY y FetchType.EAGER?")
                            .explicacion("LAZY carga la relación solo cuando se accede a ella; EAGER la carga junto con la entidad.")
                            .activa(false)
                            .creador(carlos)
                            .build()
            );

            preguntaRepository.saveAll(preguntas);
        }
    }

    private void cargarRespuestas() {
        if (respuestaRepository.count() == 0) {

            Pregunta p1 = preguntaRepository.findByEnunciado("¿Qué anotación de JPA se usa para marcar la clave primaria de una entidad?")
                    .orElseThrow(() -> new IllegalStateException("No existe la pregunta 1"));

            Pregunta p2 = preguntaRepository.findByEnunciado("¿Qué hace la opción orphanRemoval = true en una relación @OneToMany?")
                    .orElseThrow(() -> new IllegalStateException("No existe la pregunta 2"));

            Pregunta p3 = preguntaRepository.findByEnunciado("¿Cuál es la diferencia entre FetchType.LAZY y FetchType.EAGER?")
                    .orElseThrow(() -> new IllegalStateException("No existe la pregunta 3"));

            List<Respuesta> respuestas = List.of(
                    Respuesta.builder()
                            .texto("@Id")
                            .correcta(true)
                            .pregunta(p1)
                            .build(),
                    Respuesta.builder()
                            .texto("@PrimaryKey")
                            .correcta(false)
                            .pregunta(p1)
                            .build(),
                    Respuesta.builder()
                            .texto("@Key")
                            .correcta(false)
                            .pregunta(p1)
                            .build(),
                    Respuesta.builder()
                            .texto("@Column(primary = true)")
                            .correcta(false)
                            .activa(false)
                            .pregunta(p1)
                            .build(),

                    Respuesta.builder()
                            .texto("Elimina los hijos que se quitan de la colección del padre")
                            .correcta(true)
                            .pregunta(p2)
                            .build(),
                    Respuesta.builder()
                            .texto("Impide que un hijo exista sin padre al crearlo")
                            .correcta(false)
                            .pregunta(p2)
                            .build(),
                    Respuesta.builder()
                            .texto("Carga los hijos de forma perezosa")
                            .correcta(false)
                            .pregunta(p2)
                            .build(),

                    Respuesta.builder()
                            .texto("LAZY carga la relación al acceder a ella; EAGER, junto con la entidad")
                            .correcta(true)
                            .pregunta(p3)
                            .build(),
                    Respuesta.builder()
                            .texto("LAZY carga la relación junto con la entidad; EAGER, al acceder a ella")
                            .correcta(false)
                            .pregunta(p3)
                            .build(),
                    Respuesta.builder()
                            .texto("No hay diferencia, son sinónimos")
                            .correcta(false)
                            .pregunta(p3)
                            .build()
            );

            respuestaRepository.saveAll(respuestas);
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