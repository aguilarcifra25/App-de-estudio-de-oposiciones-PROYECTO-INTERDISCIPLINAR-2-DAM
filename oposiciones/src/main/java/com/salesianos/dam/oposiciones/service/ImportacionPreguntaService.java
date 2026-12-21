package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.pregunta.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.pregunta.CrearRespuestaRequest;
import com.salesianos.dam.oposiciones.dto.importar.RechazoImportacion;
import com.salesianos.dam.oposiciones.dto.importar.ResultadoImportacionResponse;
import com.salesianos.dam.oposiciones.error.pregunta.FicheroImportacionNoValidoException;
import com.salesianos.dam.oposiciones.error.ReglaNegocioException;
import com.salesianos.dam.oposiciones.error.realizacion.RespuestasNoValidasException;
import com.salesianos.dam.oposiciones.error.usuario.UsuarioNoEncontradoException;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ImportacionPreguntaService {

    static final String CABECERA_CSV = "enunciado;explicacion;opciones;correctas";
    static final int MAXIMO_PREGUNTAS = 500;

    private final PreguntaService preguntaService;
    private final PreguntaRepository preguntaRepository;
    private final UsuarioRepository usuarioRepository;
    private final Validator validator;
    private final ObjectMapper objectMapper;

    public ResultadoImportacionResponse importar(MultipartFile fichero, String emailCreador) {
        if (fichero == null || fichero.isEmpty()) {
            throw FicheroImportacionNoValidoException.vacio();
        }

        usuarioRepository.findByEmailIgnoreCase(emailCreador)
                .orElseThrow(() -> new UsuarioNoEncontradoException(emailCreador));

        String contenido = leerContenido(fichero);

        List<FilaImportacion> filas = switch (extension(fichero.getOriginalFilename())) {
            case "csv" -> leerCsv(contenido);
            case "json" -> leerJson(contenido);
            default -> throw FicheroImportacionNoValidoException.formatoNoSoportado();
        };

        if (filas.isEmpty()) {
            throw FicheroImportacionNoValidoException.sinPreguntas();
        }
        if (filas.size() > MAXIMO_PREGUNTAS) {
            throw FicheroImportacionNoValidoException.demasiadasPreguntas(MAXIMO_PREGUNTAS);
        }

        List<RechazoImportacion> rechazos = new ArrayList<>();
        Set<String> enunciadosDelFichero = new HashSet<>();
        int importadas = 0;

        for (FilaImportacion fila : filas) {
            String motivo = fila.error() != null
                    ? fila.error()
                    : importarPregunta(fila.pregunta(), emailCreador, enunciadosDelFichero);

            if (motivo == null) {
                importadas++;
            } else {
                rechazos.add(new RechazoImportacion(fila.numero(), fila.enunciado(), motivo));
            }
        }

        return new ResultadoImportacionResponse(filas.size(), importadas, rechazos.size(), rechazos);
    }

    private String importarPregunta(CrearPreguntaRequest pregunta, String emailCreador,
                                    Set<String> enunciadosDelFichero) {

        Optional<String> errorValidacion = validator.validate(pregunta).stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .findFirst();
        if (errorValidacion.isPresent()) {
            return errorValidacion.get();
        }

        if (pregunta.respuestas().stream().anyMatch(Objects::isNull)) {
            return "Las respuestas no pueden estar vacías";
        }

        if (pregunta.respuestas().stream().noneMatch(CrearRespuestaRequest::correcta)) {
            return RespuestasNoValidasException.sinCorrecta().getMessage();
        }

        String enunciado = pregunta.enunciado().trim();
        if (!enunciadosDelFichero.add(enunciado.toLowerCase(Locale.ROOT))) {
            return "La pregunta está repetida en el fichero";
        }
        if (preguntaRepository.existsByEnunciadoIgnoreCase(enunciado)) {
            return "Ya existe una pregunta con este enunciado";
        }

        try {
            preguntaService.crear(pregunta, emailCreador);
            return null;
        } catch (ReglaNegocioException ex) {
            return ex.getMessage();
        }
    }

    private List<FilaImportacion> leerCsv(String contenido) {
        String[] lineas = contenido.split("\\R", -1);

        int inicio = 0;
        while (inicio < lineas.length && lineas[inicio].isBlank()) {
            inicio++;
        }
        if (inicio == lineas.length) {
            throw FicheroImportacionNoValidoException.sinPreguntas();
        }

        String cabecera = lineas[inicio].replace(" ", "").toLowerCase(Locale.ROOT);
        if (!cabecera.equals(CABECERA_CSV)) {
            throw FicheroImportacionNoValidoException.cabeceraCsv(CABECERA_CSV);
        }

        List<FilaImportacion> filas = new ArrayList<>();
        for (int i = inicio + 1; i < lineas.length; i++) {
            if (!lineas[i].isBlank()) {
                filas.add(leerFilaCsv(i + 1, lineas[i]));
            }
        }
        return filas;
    }

    private FilaImportacion leerFilaCsv(int numero, String linea) {
        String[] columnas = linea.split(";", -1);
        String enunciado = vacioANull(columnas[0]);

        if (columnas.length != 4) {
            return FilaImportacion.conError(numero, enunciado,
                    "La fila debe tener 4 columnas separadas por ';' y tiene " + columnas.length);
        }

        List<String> opciones = columnas[2].isBlank()
                ? List.of()
                : Arrays.stream(columnas[2].split("\\|", -1)).map(String::trim).toList();

        Set<Integer> correctas = new HashSet<>();
        if (!columnas[3].isBlank()) {
            for (String valor : columnas[3].split("\\|")) {
                int posicion;
                try {
                    posicion = Integer.parseInt(valor.trim());
                } catch (NumberFormatException ex) {
                    return FilaImportacion.conError(numero, enunciado,
                            "La columna correctas solo admite números de opción separados por '|'");
                }
                if (posicion < 1 || posicion > opciones.size()) {
                    return FilaImportacion.conError(numero, enunciado,
                            "La opción correcta " + posicion + " no existe (hay " + opciones.size() + " opciones)");
                }
                correctas.add(posicion);
            }
        }

        List<CrearRespuestaRequest> respuestas = IntStream.range(0, opciones.size())
                .mapToObj(i -> new CrearRespuestaRequest(opciones.get(i), correctas.contains(i + 1)))
                .toList();

        CrearPreguntaRequest pregunta = new CrearPreguntaRequest(enunciado, vacioANull(columnas[1]), respuestas);
        return FilaImportacion.valida(numero, enunciado, pregunta);
    }

    private List<FilaImportacion> leerJson(String contenido) {
        JsonNode raiz;
        try {
            raiz = objectMapper.readTree(contenido);
        } catch (JacksonException ex) {
            throw FicheroImportacionNoValidoException.jsonNoValido();
        }

        if (raiz == null || !raiz.isArray()) {
            throw FicheroImportacionNoValidoException.jsonNoEsLista();
        }

        List<FilaImportacion> filas = new ArrayList<>();
        for (int i = 0; i < raiz.size(); i++) {
            JsonNode nodo = raiz.get(i);
            int numero = i + 1;
            String enunciado = leerEnunciado(nodo);
            try {
                CrearPreguntaRequest pregunta = objectMapper.treeToValue(nodo, CrearPreguntaRequest.class);
                filas.add(pregunta == null
                        ? FilaImportacion.conError(numero, enunciado, "La pregunta no tiene un formato válido")
                        : FilaImportacion.valida(numero, enunciado, pregunta));
            } catch (JacksonException ex) {
                filas.add(FilaImportacion.conError(numero, enunciado, "La pregunta no tiene un formato válido"));
            }
        }
        return filas;
    }

    private String leerEnunciado(JsonNode nodo) {
        try {
            JsonNode enunciado = nodo.get("enunciado");
            return enunciado == null ? null : vacioANull(objectMapper.treeToValue(enunciado, String.class));
        } catch (JacksonException ex) {
            return null;
        }
    }

    private String leerContenido(MultipartFile fichero) {
        try {
            String contenido = new String(fichero.getBytes(), StandardCharsets.UTF_8);
            return contenido.startsWith("\uFEFF") ? contenido.substring(1) : contenido;
        } catch (IOException ex) {
            throw FicheroImportacionNoValidoException.noLegible();
        }
    }

    private String extension(String nombre) {
        if (nombre == null || !nombre.contains(".")) {
            return "";
        }
        return nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private record FilaImportacion(int numero, String enunciado, CrearPreguntaRequest pregunta, String error) {

        static FilaImportacion valida(int numero, String enunciado, CrearPreguntaRequest pregunta) {
            return new FilaImportacion(numero, enunciado, pregunta, null);
        }

        static FilaImportacion conError(int numero, String enunciado, String error) {
            return new FilaImportacion(numero, enunciado, null, error);
        }
    }
}