package com.salesianos.dam.oposiciones;

import com.salesianos.dam.oposiciones.model.*;
import com.salesianos.dam.oposiciones.repo.*;
import com.salesianos.dam.oposiciones.repo.Test.PreguntaTestRepository;
import com.salesianos.dam.oposiciones.repo.Test.TestRepository;
import com.salesianos.dam.oposiciones.repo.etiqueta.EtiquetaRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.salesianos.dam.oposiciones.repo.Test.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
    private final RealizacionRepository realizacionRepository;

    @Override
    public void run(String... args) {
        System.out.println(">>> PERFIL ACTIVO: " + String.join(", ", environment.getActiveProfiles()));
        cargarUsuarios();
        cargarEtiquetas();
        cargarPreguntas();
        cargarRespuestas();
        cargarTests();
        cargarRealizaciones();
    }

    private void cargarUsuarios() {
        if (usuarioRepository.count() == 0) {
            List<Usuario> usuarios = List.of(
                    Usuario.builder()
                            .nombre("Administrador")
                            .email("admin@admin.com")
                            .password(passwordEncoder.encode("Admin123!"))
                            .rol(Rol.ADMIN)
                            .activo(true)
                            .build(),
                    Usuario.builder()
                            .nombre("Usuario")
                            .email("user@user.com")
                            .password(passwordEncoder.encode("User123"))
                            .rol(Rol.USER)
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

            Usuario admin = usuarioRepository.findByEmailIgnoreCase("admin@admin.com")
                    .orElseThrow(() -> new IllegalStateException("No existe el usuario administrador"));

            Usuario carlos = usuarioRepository.findByEmailIgnoreCase("carlos.perez@email.com")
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

        Usuario creador = usuarioRepository.findByEmailIgnoreCase("admin@admin.com").orElse(null);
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
        informatica.setActivo(false);
        informatica.addPregunta(lineaTest(preguntas.get(0), "1.00", 1));
        informatica.addPregunta(lineaTest(preguntas.get(2), "1.00", 2));

        testRepository.saveAll(List.of(constitucion, administrativo, informatica));
    }

    private void cargarRealizaciones() {
        if (!environment.acceptsProfiles(Profiles.of("dev"))) {
            return;
        }
        if (realizacionRepository.count() > 0) {
            return;
        }

        Usuario admin = usuarioRepository.findByEmailIgnoreCase("admin@admin.com").orElse(null);
        Usuario carlos = usuarioRepository.findByEmailIgnoreCase("carlos.perez@email.com").orElse(null);
        List<Test> tests = testRepository.findAll();
        List<Pregunta> preguntas = preguntaRepository.findAll();
        List<Respuesta> respuestas = respuestaRepository.findAll();

        if (admin == null || carlos == null || tests.size() < 3 || preguntas.size() < 3) {
            log.warn("DataSeed: faltan datos para cargar realizaciones. No se cargan.");
            return;
        }

        Test constitucion = testPorNombre(tests, "Test Constitución - básico");
        Test administrativo = testPorNombre(tests, "Test Derecho Administrativo");
        Test informatica = testPorNombre(tests, "Test Informática Básica");

        Pregunta p1 = preguntas.get(0);
        Pregunta p2 = preguntas.get(1);

        Respuesta idCorrecta = opcionPorTexto(respuestas, "@Id");
        Respuesta orphanCorrecta = opcionPorTexto(respuestas, "Elimina los hijos que se quitan de la colección del padre");
        Respuesta orphanIncorrecta = opcionPorTexto(respuestas, "Carga los hijos de forma perezosa");

        Realizacion r1 = nuevaRealizacion(admin, constitucion, Estado.ENVIADA, "1.00", "4.00");
        responder(r1, p1, idCorrecta, true, "1.00");
        responder(r1, p2, orphanIncorrecta, false, "0.00");

        Realizacion r2 = nuevaRealizacion(admin, administrativo, Estado.ENVIADA, "1.50", "1.50");
        responder(r2, p2, orphanCorrecta, true, "1.50");

        Realizacion r3 = nuevaRealizacion(admin, informatica, Estado.EN_CURSO, null, "1.00");
        responder(r3, p1, idCorrecta, null, null);

        Realizacion r4 = nuevaRealizacion(carlos, constitucion, Estado.ENVIADA, "2.00", "4.00");
        responder(r4, p1, idCorrecta, true, "1.00");
        responder(r4, p2, orphanCorrecta, true, "1.00");

        Realizacion r5 = nuevaRealizacion(admin, constitucion, Estado.ENVIADA, "3.00", "4.00");
        r5.setFechaEnvio(Instant.now().minus(1, ChronoUnit.DAYS));
        responder(r5, p1, idCorrecta, true, "1.00");
        responder(r5, p2, orphanCorrecta, true, "2.00");

        realizacionRepository.saveAll(List.of(r1, r2, r3, r4, r5));
    }

    private Realizacion nuevaRealizacion(Usuario usuario, Test test, Estado estado,
                                         String obtenida, String maxima) {
        Realizacion realizacion = Realizacion.builder()
                .usuario(usuario)
                .test(test)
                .estado(estado)
                .puntuacionMaxima(new BigDecimal(maxima))
                .build();
        if (estado == Estado.ENVIADA) {
            realizacion.setFechaEnvio(Instant.now());
            realizacion.setPuntuacionObtenida(new BigDecimal(obtenida));
        }
        return realizacion;
    }

    private void responder(Realizacion realizacion, Pregunta pregunta, Respuesta opcion,
                           Boolean acertada, String puntos) {
        RespuestaUsuario respuestaUsuario = RespuestaUsuario.builder()
                .pregunta(pregunta)
                .acertada(acertada)
                .puntos(puntos == null ? null : new BigDecimal(puntos))
                .build();
        respuestaUsuario.getOpciones().add(opcion);
        realizacion.addRespuestaUsuario(respuestaUsuario);
    }

    private Test testPorNombre(List<Test> tests, String nombre) {
        return tests.stream()
                .filter(t -> t.getNombre().equals(nombre))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No existe el test " + nombre));
    }

    private Respuesta opcionPorTexto(List<Respuesta> respuestas, String texto) {
        return respuestas.stream()
                .filter(r -> r.getTexto().equals(texto))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No existe la respuesta " + texto));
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