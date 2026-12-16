package com.salesianos.dam.oposiciones;

import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeed implements CommandLineRunner {
    private final PreguntaTestRepository preguntaTestRepository;
    private final TestRepository testRepository;
    private final Environment environment;
    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PasswordEncoder passwordEncoder;
    private final PreguntaRepository preguntaRepository;
    private final RespuestaRepository respuestaRepository;

    @Override
    public void run(String... args) {
        System.out.println(">>> PERFIL ACTIVO: " + String.join(", ", environment.getActiveProfiles()));
        cargarUsuarios();
        cargarEtiquetas();
        cargarPreguntas();
        cargarRespuestas();
        cargarTests();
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


    private void cargarTests() {
        if (!environment.acceptsProfiles(Profiles.of("dev"))) {
            return;
        }
        if (testRepository.count() > 0) {
            return;
        }

        Usuario creador = usuarioRepository.findByEmail("admin@salesianos.edu").orElse(null);
        List<Pregunta> preguntas = preguntaRepository.findAll();

        if (creador == null || preguntas.size() < 3) {
            log.warn("DataSeed: faltan usuarios o preguntas (se necesitan 3). No se cargan tests.");
            return;
        }

        List<Etiqueta> etiquetas = etiquetaRepository.findAll();

        Test constitucion = nuevoTest(
                "Test Constitución - básico",
                "Preguntas de repaso sobre la Constitución.",
                creador,
                etiquetasPorNombre(etiquetas, "Constitución"));
        constitucion.addPregunta(lineaTest(preguntas.get(0), "1.00", 1));
        constitucion.addPregunta(lineaTest(preguntas.get(1), "1.00", 2));
        constitucion.addPregunta(lineaTest(preguntas.get(2), "2.00", 3));

        Test administrativo = nuevoTest(
                "Test Derecho Administrativo",
                "Repaso rápido de derecho administrativo.",
                creador,
                etiquetasPorNombre(etiquetas, "Derecho Administrativo", "Constitución"));
        administrativo.addPregunta(lineaTest(preguntas.get(1), "1.50", 1));
        administrativo.addPregunta(lineaTest(preguntas.get(2), "1.50", 2));

        Test informatica = nuevoTest(
                "Test Informática Básica",
                null,
                creador,
                etiquetasPorNombre(etiquetas, "Informática Básica"));
        informatica.addPregunta(lineaTest(preguntas.get(0), "1.00", 1));
        informatica.addPregunta(lineaTest(preguntas.get(2), "1.00", 2));

        testRepository.saveAll(List.of(constitucion, administrativo, informatica));
    }

    private Test nuevoTest(String nombre, String descripcion, Usuario creador, Set<Etiqueta> etiquetas) {
        return Test.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .creador(creador)
                .etiquetas(etiquetas)
                .build();
    }

    private PreguntaTest lineaTest(Pregunta pregunta, String puntuacion, int orden) {
        return PreguntaTest.builder()
                .pregunta(pregunta)
                .puntuacion(new BigDecimal(puntuacion))
                .orden(orden)
                .build();
    }

    private Set<Etiqueta> etiquetasPorNombre(List<Etiqueta> todas, String... nombres) {
        Set<String> buscados = Set.of(nombres);
        Set<Etiqueta> resultado = new HashSet<>();
        for (Etiqueta e : todas) {
            if (buscados.contains(e.getNombre())) {
                resultado.add(e);
            }
        }
        return resultado;
    }
}