package com.linketinder.nucleo.service;

import com.linketinder.nucleo.client.CompetenciasClient;
import com.linketinder.nucleo.dto.NucleoDtos.*;
import com.linketinder.nucleo.model.Candidato;
import com.linketinder.nucleo.repository.CandidatoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class CandidatoService {

    private final CandidatoRepository candidatoRepository;
    private final CompetenciasClient competenciasClient;

    public CandidatoService(CandidatoRepository candidatoRepository, CompetenciasClient competenciasClient) {
        this.candidatoRepository = candidatoRepository;
        this.competenciasClient = competenciasClient;
    }

    @Transactional
    public Candidato cadastrar(CandidatoRequest req) {
        String cpfLimpo = req.cpf().replaceAll("\\D", "");
        String cepLimpo = req.cep().replaceAll("\\D", "");

        if (cpfLimpo.length() != 11) {
            throw new IllegalArgumentException("CPF inválido. Deve conter exatamente 11 dígitos.");
        }
        if (candidatoRepository.existsByEmail(req.email().trim())) {
            throw new IllegalArgumentException("Já existe um candidato cadastrado com este e-mail.");
        }
        if (candidatoRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("Já existe um candidato cadastrado com este CPF.");
        }

        Candidato candidato = new Candidato();
        candidato.setNome(req.nome().trim());
        candidato.setSobrenome(req.sobrenome().trim());
        candidato.setEmail(req.email().trim());
        candidato.setCpf(cpfLimpo);
        candidato.setSenha(req.senha());
        candidato.setDataNascimento(req.dataNascimento());
        candidato.setPais(req.pais().trim());
        candidato.setCep(cepLimpo);
        candidato.setDescricao(req.descricao() != null ? req.descricao().trim() : "");

        if (candidato.getIdade() < 18) {
            throw new IllegalArgumentException("O candidato deve ter pelo menos 18 anos para se cadastrar.");
        }

        return candidatoRepository.save(candidato);
    }

    public List<CandidatoAnonimoResponse> listarAnonimos() {
        List<Candidato> candidatos = candidatoRepository.findAll();
        Map<Long, List<CompetenciaNivelResponse>> mapaCompetencias =
                competenciasClient.listarCompetenciasDeCandidatos();

        return candidatos.stream()
                .map(c -> new CandidatoAnonimoResponse(
                        c.getId(),
                        c.getPais(),
                        c.getDescricao(),
                        mapaCompetencias.getOrDefault(c.getId(), Collections.emptyList())
                ))
                .toList();
    }

    @Transactional
    public CandidatoAnonimoResponse atualizar(Long id, CandidatoRequest req) {
        Candidato existente = candidatoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Candidato não encontrado com ID: " + id));

        existente.setNome(req.nome().trim());
        existente.setSobrenome(req.sobrenome().trim());
        existente.setPais(req.pais().trim());
        existente.setCep(req.cep().replaceAll("\\D", ""));
        existente.setDescricao(req.descricao() != null ? req.descricao().trim() : "");
        existente.setDataNascimento(req.dataNascimento());

        if (existente.getIdade() < 18) {
            throw new IllegalArgumentException("O candidato deve ter pelo menos 18 anos.");
        }

        Candidato salvo = candidatoRepository.save(existente);
        List<CompetenciaNivelResponse> competencias = competenciasClient.listarCompetenciasDeCandidatos()
                .getOrDefault(salvo.getId(), Collections.emptyList());

        return new CandidatoAnonimoResponse(salvo.getId(), salvo.getPais(), salvo.getDescricao(), competencias);
    }

    @Transactional
    public void deletar(Long id) {
        if (!candidatoRepository.existsById(id)) {
            throw new NoSuchElementException("Candidato não encontrado com ID: " + id);
        }
        candidatoRepository.deleteById(id);
        competenciasClient.removerCompetenciasDeCandidato(id);
    }
}