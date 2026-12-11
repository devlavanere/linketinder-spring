package com.linketinder.competencias.service;

import com.linketinder.competencias.dto.*;
import com.linketinder.competencias.model.*;
import com.linketinder.competencias.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CompetenciaService {

    private final CompetenciaRepository competenciaRepository;
    private final CandidatoCompetenciaRepository candidatoCompetenciaRepository;
    private final VagaCompetenciaRepository vagaCompetenciaRepository;

    public CompetenciaService(
            CompetenciaRepository competenciaRepository,
            CandidatoCompetenciaRepository candidatoCompetenciaRepository,
            VagaCompetenciaRepository vagaCompetenciaRepository
    ) {
        this.competenciaRepository = competenciaRepository;
        this.candidatoCompetenciaRepository = candidatoCompetenciaRepository;
        this.vagaCompetenciaRepository = vagaCompetenciaRepository;
    }

    // --- CRUD de Competências ---

    public List<CompetenciaResponse> listarTodas() {
        return competenciaRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(CompetenciaResponse::fromEntity)
                .toList();
    }

    public CompetenciaResponse buscarPorId(Long id) {
        Competencia competencia = competenciaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Competência não encontrada com ID: " + id));
        return CompetenciaResponse.fromEntity(competencia);
    }

    @Transactional
    public CompetenciaResponse criar(CompetenciaRequest request) {
        String nomeLimpo = validarNome(request.nome());
        competenciaRepository.findByNomeIgnoreCase(nomeLimpo).ifPresent(c -> {
            throw new IllegalArgumentException("Competência '" + nomeLimpo + "' já está cadastrada.");
        });
        Competencia salva = competenciaRepository.save(new Competencia(nomeLimpo));
        return CompetenciaResponse.fromEntity(salva);
    }

    @Transactional
    public CompetenciaResponse atualizar(Long id, CompetenciaRequest request) {
        Competencia existente = competenciaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Competência não encontrada com ID: " + id));

        String nomeLimpo = validarNome(request.nome());
        competenciaRepository.findByNomeIgnoreCase(nomeLimpo).ifPresent(outra -> {
            if (!outra.getId().equals(id)) {
                throw new IllegalArgumentException("Já existe outra competência com o nome '" + nomeLimpo + "'.");
            }
        });

        existente.setNome(nomeLimpo);
        return CompetenciaResponse.fromEntity(competenciaRepository.save(existente));
    }

    @Transactional
    public void deletar(Long id) {
        if (!competenciaRepository.existsById(id)) {
            throw new NoSuchElementException("Competência não encontrada com ID: " + id);
        }
        competenciaRepository.deleteById(id);
    }

    // --- Vínculo Candidato <-> Competência (com Nível) ---

    @Transactional
    public List<CandidatoCompetenciaResponse> vincularAoCandidato(
            Long idCandidato,
            List<CandidatoCompetenciaItemRequest> itens
    ) {
        if (idCandidato == null || idCandidato <= 0) {
            throw new IllegalArgumentException("ID do candidato inválido.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos uma competência.");
        }

        for (CandidatoCompetenciaItemRequest item : itens) {
            String nomeLimpo = validarNome(item.nome());
            NivelCompetencia nivel = NivelCompetencia.fromString(item.nivel());
            Competencia competencia = buscarOuCriarCompetencia(nomeLimpo);

            Optional<CandidatoCompetencia> vinculoExistente =
                    candidatoCompetenciaRepository.findByIdCandidatoAndCompetenciaId(idCandidato, competencia.getId());

            if (vinculoExistente.isPresent()) {
                CandidatoCompetencia atual = vinculoExistente.get();
                atual.setNivel(nivel);
                candidatoCompetenciaRepository.save(atual);
            } else {
                candidatoCompetenciaRepository.save(new CandidatoCompetencia(idCandidato, competencia, nivel));
            }
        }

        return listarPorCandidato(idCandidato);
    }

    public List<CandidatoCompetenciaResponse> listarPorCandidato(Long idCandidato) {
        return candidatoCompetenciaRepository.findAllByIdCandidatoWithCompetencia(idCandidato)
                .stream()
                .map(CandidatoCompetenciaResponse::fromEntity)
                .toList();
    }

    public Map<Long, List<CandidatoCompetenciaResponse>> listarAgrupadasPorCandidatos() {
        Map<Long, List<CandidatoCompetenciaResponse>> mapa = new HashMap<>();
        for (CandidatoCompetencia cc : candidatoCompetenciaRepository.findAllWithCompetencia()) {
            mapa.computeIfAbsent(cc.getIdCandidato(), k -> new ArrayList<>())
                    .add(CandidatoCompetenciaResponse.fromEntity(cc));
        }
        return mapa;
    }

    @Transactional
    public void removerPorCandidato(Long idCandidato) {
        candidatoCompetenciaRepository.deleteByIdCandidato(idCandidato);
    }

    // --- Vínculo Vaga <-> Competência ---

    @Transactional
    public List<String> vincularAVaga(Long idVaga, List<String> nomesCompetencias) {
        if (idVaga == null || idVaga <= 0) {
            throw new IllegalArgumentException("ID da vaga inválido.");
        }
        if (nomesCompetencias == null || nomesCompetencias.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos uma competência para a vaga.");
        }

        for (String rawNome : nomesCompetencias) {
            if (rawNome == null || rawNome.isBlank()) continue;
            Competencia competencia = buscarOuCriarCompetencia(rawNome.trim());

            if (!vagaCompetenciaRepository.existsByIdVagaAndCompetenciaId(idVaga, competencia.getId())) {
                vagaCompetenciaRepository.save(new VagaCompetencia(idVaga, competencia));
            }
        }

        return listarPorVaga(idVaga);
    }

    public List<String> listarPorVaga(Long idVaga) {
        return vagaCompetenciaRepository.findAllByIdVagaWithCompetencia(idVaga)
                .stream()
                .map(vc -> vc.getCompetencia().getNome())
                .toList();
    }

    public Map<Long, List<String>> listarAgrupadasPorVagas() {
        Map<Long, List<String>> mapa = new HashMap<>();
        for (VagaCompetencia vc : vagaCompetenciaRepository.findAllWithCompetencia()) {
            mapa.computeIfAbsent(vc.getIdVaga(), k -> new ArrayList<>())
                    .add(vc.getCompetencia().getNome());
        }
        return mapa;
    }

    @Transactional
    public void removerPorVaga(Long idVaga) {
        vagaCompetenciaRepository.deleteByIdVaga(idVaga);
    }

    // --- Auxiliares ---

    private Competencia buscarOuCriarCompetencia(String nomeLimpo) {
        return competenciaRepository.findByNomeIgnoreCase(nomeLimpo)
                .orElseGet(() -> competenciaRepository.save(new Competencia(nomeLimpo)));
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da competência não pode ser vazio.");
        }
        return nome.trim();
    }
}