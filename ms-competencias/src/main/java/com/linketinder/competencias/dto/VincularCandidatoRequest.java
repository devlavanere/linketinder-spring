package com.linketinder.competencias.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record VincularCandidatoRequest(
        @NotEmpty(message = "Informe pelo menos uma competência.")
        @Valid
        List<CandidatoCompetenciaItemRequest> competencias
) {}