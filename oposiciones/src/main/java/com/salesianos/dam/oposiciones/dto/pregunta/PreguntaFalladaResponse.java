package com.salesianos.dam.oposiciones.dto.pregunta;

public record PreguntaFalladaResponse(
        Long preguntaId,
        String enunciado,
        long intentos,
        long fallos,
        double porcentajeFallo
) {

    public PreguntaFalladaResponse(Long preguntaId, String enunciado, Long intentos, Long fallos) {
        this(preguntaId, enunciado, intentos, fallos, calcularPorcentaje(intentos, fallos));
    }

    private static double calcularPorcentaje(long intentos, long fallos) {
        if (intentos == 0) {
            return 0.0;
        }
        return Math.round(fallos * 1000.0 / intentos) / 10.0;
    }
}