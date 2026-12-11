package com.linketinder.competencias.dto;

import jakarta.validation.constraints.NotBlank;

public record CandidatoCompetenciaItemRequest(
        @NotBlank(message = "O nome da competência é obrigatório.")
        String nome,
        String nivel
) {}