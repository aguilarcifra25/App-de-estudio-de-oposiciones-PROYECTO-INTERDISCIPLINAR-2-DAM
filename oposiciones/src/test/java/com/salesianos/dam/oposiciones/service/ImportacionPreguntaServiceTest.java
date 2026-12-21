package com.salesianos.dam.oposiciones.service;

import com.salesianos.dam.oposiciones.dto.pregunta.CrearPreguntaRequest;
import com.salesianos.dam.oposiciones.dto.importar.ResultadoImportacionResponse;
import com.salesianos.dam.oposiciones.error.pregunta.FicheroImportacionNoValidoException;
import com.salesianos.dam.oposiciones.model.Rol;
import com.salesianos.dam.oposiciones.model.Usuario;
import com.salesianos.dam.oposiciones.repo.PreguntaRepository;
import com.salesianos.dam.oposiciones.repo.RealizacionRepository;
import com.salesianos.dam.oposiciones.repo.usuario.UsuarioRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImportacionPreguntaServiceTest {

    private static final String EMAIL = "admin@admin.com";
    private static final String CABECERA = "enunciado;explicacion;opciones;correctas\n";

    private static Validator validator;

    @Mock
    private PreguntaService preguntaService;

    @Mock
    private PreguntaRepository preguntaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private ImportacionPreguntaService importacionService;

    @BeforeAll
    static void crearValidador() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @BeforeEach
    void setUp() {
        importacionService = new ImportacionPreguntaService(
                preguntaService, preguntaRepository, usuarioRepository, validator, JsonMapper.builder().build());

        Usuario admin = Usuario.builder().id(1L).nombre("Administrador").email(EMAIL).password("x").rol(Rol.ADMIN).build();
        lenient().when(usuarioRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(admin));
    }

    private MockMultipartFile fichero(String nombre, String contenido) {
        return new MockMultipartFile("fichero", nombre, "text/plain", contenido.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void csvValidoImportaTodasLasPreguntas() {
        String csv = "\uFEFF" + CABECERA
                + "¿Qué anotación marca la clave primaria?;@Id indica la clave;@Id|@Key|@PrimaryKey;1\n"
                + "¿Qué tipos de carga hay en JPA?;;LAZY|EAGER|FAST;1|2\n";

        ResultadoImportacionResponse resultado = importacionService.importar(fichero("preguntas.csv", csv), EMAIL);

        assertThat(resultado.total()).isEqualTo(2);
        assertThat(resultado.importadas()).isEqualTo(2);
        assertThat(resultado.rechazadas()).isZero();
        assertThat(resultado.rechazos()).isEmpty();

        ArgumentCaptor<CrearPreguntaRequest> captor = ArgumentCaptor.forClass(CrearPreguntaRequest.class);
        verify(preguntaService, times(2)).crear(captor.capture(), eq(EMAIL));

        CrearPreguntaRequest primera = captor.getAllValues().getFirst();
        assertThat(primera.respuestas()).hasSize(3);
        assertThat(primera.respuestas().getFirst().correcta()).isTrue();
        assertThat(primera.respuestas().get(1).correcta()).isFalse();

        CrearPreguntaRequest segunda = captor.getAllValues().get(1);
        assertThat(segunda.explicacion()).isNull();
        assertThat(segunda.respuestas()).filteredOn(r -> r.correcta()).hasSize(2);
    }

    @Test
    void csvConFilasMalasInformaDeCadaRechazo() {
        String csv = CABECERA
                + "Pregunta buena;;A|B;1\n"
                + "Pregunta sin correcta;;A|B;\n"
                + "Pregunta con una opción;;A;1\n"
                + "Pregunta con correcta inexistente;;A|B;3\n"
                + "Pregunta con columnas de menos;A|B;1\n"
                + "Pregunta con correcta no numérica;;A|B;primera\n"
                + ";;A|B;1\n";

        ResultadoImportacionResponse resultado = importacionService.importar(fichero("preguntas.csv", csv), EMAIL);

        assertThat(resultado.total()).isEqualTo(7);
        assertThat(resultado.importadas()).isEqualTo(1);
        assertThat(resultado.rechazadas()).isEqualTo(6);
        assertThat(resultado.rechazos())
                .extracting(r -> r.fila() + " " + r.motivo())
                .containsExactly(
                        "3 Una pregunta debe tener al menos 1 respuesta correcta",
                        "4 Una pregunta debe tener al menos 2 respuestas",
                        "5 La opción correcta 3 no existe (hay 2 opciones)",
                        "6 La fila debe tener 4 columnas separadas por ';' y tiene 3",
                        "7 La columna correctas solo admite números de opción separados por '|'",
                        "8 El enunciado es obligatorio");
        assertThat(resultado.rechazos().getFirst().enunciado()).isEqualTo("Pregunta sin correcta");

        verify(preguntaService, times(1)).crear(any(), eq(EMAIL));
    }

    @Test
    void preguntaRepetidaEnElFicheroOEnElBancoSeRechaza() {
        when(preguntaRepository.existsByEnunciadoIgnoreCase(anyString()))
                .thenAnswer(inv -> "Ya existe".equals(inv.getArgument(0)));
        String csv = CABECERA
                + "Nueva;;A|B;1\n"
                + "nueva;;A|B;2\n"
                + "Ya existe;;A|B;1\n";

        ResultadoImportacionResponse resultado = importacionService.importar(fichero("preguntas.csv", csv), EMAIL);

        assertThat(resultado.importadas()).isEqualTo(1);
        assertThat(resultado.rechazos())
                .extracting(r -> r.motivo())
                .containsExactly("La pregunta está repetida en el fichero", "Ya existe una pregunta con este enunciado");
    }

    @Test
    void csvSinCabeceraCorrectaLanzaExcepcion() {
        String csv = "pregunta,respuesta\n¿Algo?,Sí\n";

        assertThatThrownBy(() -> importacionService.importar(fichero("preguntas.csv", csv), EMAIL))
                .isInstanceOf(FicheroImportacionNoValidoException.class)
                .hasMessage("La primera fila del CSV debe ser: enunciado;explicacion;opciones;correctas");

        verifyNoInteractions(preguntaService);
    }

    @Test
    void csvSoloConCabeceraLanzaExcepcion() {
        assertThatThrownBy(() -> importacionService.importar(fichero("preguntas.csv", CABECERA), EMAIL))
                .isInstanceOf(FicheroImportacionNoValidoException.class)
                .hasMessage("El fichero no contiene ninguna pregunta");
    }

    @Test
    void otroFormatoLanzaExcepcion() {
        assertThatThrownBy(() -> importacionService.importar(fichero("preguntas.txt", "hola"), EMAIL))
                .isInstanceOf(FicheroImportacionNoValidoException.class)
                .hasMessage("Solo se admiten ficheros .csv o .json");
    }

    @Test
    void ficheroVacioLanzaExcepcion() {
        assertThatThrownBy(() -> importacionService.importar(fichero("preguntas.csv", ""), EMAIL))
                .isInstanceOf(FicheroImportacionNoValidoException.class)
                .hasMessage("El fichero está vacío");
    }

    @Test
    void jsonValidoImportaYRechazaLasMalas() {
        String json = """
                [
                  {
                    "enunciado": "¿Qué anotación marca la clave primaria?",
                    "explicacion": "@Id",
                    "respuestas": [
                      { "texto": "@Id", "correcta": true },
                      { "texto": "@Key", "correcta": false }
                    ]
                  },
                  {
                    "enunciado": "Pregunta con una sola respuesta",
                    "respuestas": [ { "texto": "A", "correcta": true } ]
                  },
                  "esto no es una pregunta"
                ]
                """;

        ResultadoImportacionResponse resultado = importacionService.importar(fichero("preguntas.json", json), EMAIL);

        assertThat(resultado.total()).isEqualTo(3);
        assertThat(resultado.importadas()).isEqualTo(1);
        assertThat(resultado.rechazos())
                .extracting(r -> r.fila() + " " + r.motivo())
                .containsExactly(
                        "2 Una pregunta debe tener al menos 2 respuestas",
                        "3 La pregunta no tiene un formato válido");
        assertThat(resultado.rechazos().getFirst().enunciado()).isEqualTo("Pregunta con una sola respuesta");
    }

    @Test
    void jsonQueNoEsUnaListaLanzaExcepcion() {
        String json = "{ \"enunciado\": \"Sola\" }";

        assertThatThrownBy(() -> importacionService.importar(fichero("preguntas.json", json), EMAIL))
                .isInstanceOf(FicheroImportacionNoValidoException.class)
                .hasMessage("El JSON debe ser una lista de preguntas");
    }

    @Test
    void jsonMalFormadoLanzaExcepcion() {
        assertThatThrownBy(() -> importacionService.importar(fichero("preguntas.json", "[ { roto"), EMAIL))
                .isInstanceOf(FicheroImportacionNoValidoException.class)
                .hasMessage("El JSON no tiene un formato válido");
    }
}