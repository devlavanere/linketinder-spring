
package com.linketinder.competencias.dto;

import com.linketinder.competencias.model.Competencia;

public record CompetenciaResponse(
        Long id,
        String nome
) {
    public static CompetenciaResponse fromEntity(Competencia competencia) {
        return new CompetenciaResponse(
                competencia.getId(),
                competencia.getNome()
        );
    }
}
