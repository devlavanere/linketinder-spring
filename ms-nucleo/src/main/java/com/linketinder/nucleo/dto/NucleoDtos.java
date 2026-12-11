package com.linketinder.nucleo.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public final class NucleoDtos {

    private NucleoDtos() {}

    // --- Auth ---
    public record LoginRequest(
            @NotBlank(message = "E-mail é obrigatório.") String email,
            @NotBlank(message = "Senha é obrigatória.") String senha
    ) {}

    public record LoginResponse(Long id, String tipo, String nome) {}

    // --- Competência retornada pelo MS-Competencias ---
    public record CompetenciaNivelResponse(Long idCompetencia, String nome, String nivel) {}

    // --- Candidato ---
    public record CandidatoRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            @NotBlank(message = "Sobrenome é obrigatório.") String sobrenome,
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "CPF é obrigatório.") String cpf,
            @NotBlank(message = "Senha é obrigatória.") @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres.") String senha,
            @NotNull(message = "Data de nascimento é obrigatória.") LocalDate dataNascimento,
            @NotBlank(message = "País é obrigatório.") String pais,
            @NotBlank(message = "CEP é obrigatório.") String cep,
            String descricao
    ) {}

    // Princípio do Anonimato: nunca expõe nome, sobrenome, email, cpf, senha ou dataNascimento
    public record CandidatoAnonimoResponse(
            Long id,
            String pais,
            String descricao,
            List<CompetenciaNivelResponse> competencias
    ) {}

    // --- Empresa ---
    public record EmpresaRequest(
            @NotBlank(message = "Nome da empresa é obrigatório.") String nome,
            @NotBlank(message = "CNPJ é obrigatório.") String cnpj,
            @NotBlank(message = "E-mail corporativo é obrigatório.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "Senha é obrigatória.") @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres.") String senha,
            @NotBlank(message = "País é obrigatório.") String pais,
            @NotBlank(message = "CEP é obrigatório.") String cep,
            String descricao
    ) {}

    // Princípio do Anonimato: não expõe nome, cnpj, email ou localização pré-match
    public record EmpresaConfidencialResponse(Long id, String descricao) {}

    // --- Vaga ---
    // Aceita tanto "titulo" (frontend atual) quanto "nome" (Caso 2 do enunciado)
    public record VagaRequest(
            @NotNull(message = "ID da empresa é obrigatório.") Long idEmpresa,
            String titulo,
            String nome,
            @NotBlank(message = "Descrição da vaga é obrigatória.") String descricao,
            @NotBlank(message = "Local da vaga é obrigatório.") String local,
            List<String> competencias
    ) {
        public String tituloResolvido() {
            if (titulo != null && !titulo.isBlank()) return titulo.trim();
            if (nome != null && !nome.isBlank()) return nome.trim();
            return "";
        }
    }

    public record VagaResponse(
            Long id,
            Long idEmpresa,
            String titulo,
            String descricao,
            String local,
            List<String> competencias
    ) {}

    // --- Recrutador ---
    public record RecrutadorRequest(
            @NotBlank(message = "Nome é obrigatório.") String nome,
            @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "CPF é obrigatório.") String cpf,
            @NotBlank(message = "Senha é obrigatória.") String senha,
            @NotNull(message = "Data de nascimento é obrigatória.") LocalDate dataNascimento,
            String areaRecrutamento,
            String descricao,
            @NotNull(message = "ID da empresa é obrigatório.") Long idEmpresa
    ) {}

    // Princípio do Anonimato: sem cpf, email, senha ou dataNascimento
    public record RecrutadorResponse(
            Long id,
            String nome,
            String areaRecrutamento,
            String descricao,
            Long idEmpresa
    ) {}

    // --- Curtidas e Matches ---
    public record CurtidaRequest(
            @NotBlank(message = "Tipo é obrigatório ('candidato' ou 'empresa').") String tipo,
            Long idCandidato,
            Long idVaga,
            Long idEmpresa,
            Long idRecrutador
    ) {}

    public record CurtidaResponse(boolean match, String mensagem) {}

    public record MatchCandidatoResponse(
            Long idMatch,
            Long idVaga,
            String tituloVaga,
            Long idEmpresa,
            String nomeEmpresa,
            String emailEmpresa,
            String descricaoEmpresa
    ) {}

    public record MatchEmpresaResponse(
            Long idMatch,
            Long idVaga,
            String tituloVaga,
            Long idCandidato,
            String nomeCandidato,
            String emailCandidato,
            String descricaoCandidato
    ) {}

    public record CriacaoResponse(Long id, String mensagem) {}
}