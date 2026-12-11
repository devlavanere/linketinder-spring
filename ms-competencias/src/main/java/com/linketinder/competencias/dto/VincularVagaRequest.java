
package com.linketinder.competencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record VincularVagaRequest(
        @NotEmpty(message = "Informe pelo menos uma competência para a vaga.")
        List<@NotBlank(message = "O nome da competência não pode ser vazio.") String> competencias
) {
}
