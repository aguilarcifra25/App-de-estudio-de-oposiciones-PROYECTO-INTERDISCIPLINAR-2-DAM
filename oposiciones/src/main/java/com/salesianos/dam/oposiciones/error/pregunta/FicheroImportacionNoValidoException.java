package com.salesianos.dam.oposiciones.error.pregunta;

import com.salesianos.dam.oposiciones.error.ReglaNegocioException;

public class FicheroImportacionNoValidoException extends ReglaNegocioException {

    public FicheroImportacionNoValidoException(String mensaje) {
        super(mensaje);
    }

    public static FicheroImportacionNoValidoException vacio() {
        return new FicheroImportacionNoValidoException("El fichero está vacío");
    }

    public static FicheroImportacionNoValidoException formatoNoSoportado() {
        return new FicheroImportacionNoValidoException("Solo se admiten ficheros .csv o .json");
    }

    public static FicheroImportacionNoValidoException noLegible() {
        return new FicheroImportacionNoValidoException("No se ha podido leer el fichero");
    }

    public static FicheroImportacionNoValidoException cabeceraCsv(String cabeceraEsperada) {
        return new FicheroImportacionNoValidoException(
                "La primera fila del CSV debe ser: " + cabeceraEsperada);
    }

    public static FicheroImportacionNoValidoException jsonNoValido() {
        return new FicheroImportacionNoValidoException("El JSON no tiene un formato válido");
    }

    public static FicheroImportacionNoValidoException jsonNoEsLista() {
        return new FicheroImportacionNoValidoException("El JSON debe ser una lista de preguntas");
    }

    public static FicheroImportacionNoValidoException sinPreguntas() {
        return new FicheroImportacionNoValidoException("El fichero no contiene ninguna pregunta");
    }

    public static FicheroImportacionNoValidoException demasiadasPreguntas(int maximo) {
        return new FicheroImportacionNoValidoException(
                "El fichero no puede tener más de " + maximo + " preguntas");
    }
}