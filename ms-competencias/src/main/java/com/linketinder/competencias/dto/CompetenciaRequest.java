package com.linketinder.competencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompetenciaRequest(
        @NotBlank(message = "O nome da competência é obrigatório.")
        @Size(max = 50, message = "O nome da competência deve ter no máximo 50 caracteres.")
        String nome
) {}