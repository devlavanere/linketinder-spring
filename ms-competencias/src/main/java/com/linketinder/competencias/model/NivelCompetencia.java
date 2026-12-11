package com.linketinder.competencias.model;

import java.text.Normalizer;

public enum NivelCompetencia {
    BASICO,
    MEDIO,
    AVANCADO;

    public static NivelCompetencia fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            return MEDIO;
        }
        String normalizado = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase();
        try {
            return NivelCompetencia.valueOf(normalizado);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Nível inválido: '" + valor + "'. Valores aceitos: BASICO, MEDIO ou AVANCADO."
            );
        }
    }
}