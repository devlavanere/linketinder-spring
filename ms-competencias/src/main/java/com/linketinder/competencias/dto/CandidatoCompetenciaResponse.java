package com.linketinder.competencias.dto;

import com.linketinder.competencias.model.CandidatoCompetencia;

public record CandidatoCompetenciaResponse(
        Long idCompetencia,
        String nome,
        String nivel
) {
    public static CandidatoCompetenciaResponse fromEntity(CandidatoCompetencia cc) {
        return new CandidatoCompetenciaResponse(
                cc.getCompetencia().getId(),
                cc.getCompetencia().getNome(),
                cc.getNivel().name()
        );
    }
}