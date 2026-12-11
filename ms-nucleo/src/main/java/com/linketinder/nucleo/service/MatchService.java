package com.linketinder.nucleo.service;

import com.linketinder.nucleo.dto.NucleoDtos.MatchCandidatoResponse;
import com.linketinder.nucleo.dto.NucleoDtos.MatchEmpresaResponse;
import com.linketinder.nucleo.model.*;
import com.linketinder.nucleo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MatchService {

    private final CurtidaCandidatoRepository curtidaCandidatoRepository;
    private final CurtidaEmpresaRepository curtidaEmpresaRepository;
    private final MatchRepository matchRepository;
    private final VagaRepository vagaRepository;
    private final RecrutadorRepository recrutadorRepository;

    public MatchService(
            CurtidaCandidatoRepository curtidaCandidatoRepository,
            CurtidaEmpresaRepository curtidaEmpresaRepository,
            MatchRepository matchRepository,
            VagaRepository vagaRepository,
            RecrutadorRepository recrutadorRepository
    ) {
        this.curtidaCandidatoRepository = curtidaCandidatoRepository;
        this.curtidaEmpresaRepository = curtidaEmpresaRepository;
        this.matchRepository = matchRepository;
        this.vagaRepository = vagaRepository;
        this.recrutadorRepository = recrutadorRepository;
    }

    @Transactional
    public boolean candidatoCurteVaga(Long idCandidato, Long idVaga) {
        if (idCandidato == null || idCandidato <= 0 || idVaga == null || idVaga <= 0) {
            throw new IllegalArgumentException("IDs inválidos para realizar a curtida.");
        }

        Vaga vaga = vagaRepository.findById(idVaga)
                .orElseThrow(() -> new NoSuchElementException("Vaga não encontrada com ID: " + idVaga));

        if (!curtidaCandidatoRepository.existsByIdCandidatoAndIdVaga(idCandidato, idVaga)) {
            curtidaCandidatoRepository.save(new CurtidaCandidato(idCandidato, idVaga));
        }

        boolean empresaJaCurtiu = curtidaEmpresaRepository
                .existsByIdEmpresaAndIdCandidato(vaga.getIdEmpresa(), idCandidato);

        if (empresaJaCurtiu) {
            registrarMatchSeInexistente(idCandidato, idVaga);
            return true;
        }
        return false;
    }

    @Transactional
    public boolean empresaCurteCandidato(Long idEmpresa, Long idCandidato, Long idRecrutador) {
        if (idEmpresa == null || idEmpresa <= 0 || idCandidato == null || idCandidato <= 0) {
            throw new IllegalArgumentException("IDs inválidos para realizar a avaliação.");
        }

        if (!curtidaEmpresaRepository.existsByIdEmpresaAndIdCandidato(idEmpresa, idCandidato)) {
            curtidaEmpresaRepository.save(new CurtidaEmpresa(idEmpresa, idCandidato, idRecrutador));
        }

        List<Long> vagasComInteresseMutuo = curtidaCandidatoRepository
                .findVagasCurtidasPeloCandidatoNaEmpresa(idEmpresa, idCandidato);

        if (!vagasComInteresseMutuo.isEmpty()) {
            for (Long idVaga : vagasComInteresseMutuo) {
                registrarMatchSeInexistente(idCandidato, idVaga);
            }
            return true;
        }
        return false;
    }

    @Transactional
    public boolean recrutadorCurteCandidato(Long idRecrutador, Long idCandidato) {
        if (idRecrutador == null || idRecrutador <= 0 || idCandidato == null || idCandidato <= 0) {
            throw new IllegalArgumentException("IDs inválidos para realizar a avaliação.");
        }
        Recrutador recrutador = recrutadorRepository.findById(idRecrutador)
                .orElseThrow(() -> new NoSuchElementException("Recrutador não encontrado com ID: " + idRecrutador));

        return empresaCurteCandidato(recrutador.getIdEmpresa(), idCandidato, idRecrutador);
    }

    public List<MatchCandidatoResponse> listarMatchesCandidato(Long idCandidato) {
        return matchRepository.listarMatchesCandidato(idCandidato);
    }

    public List<MatchEmpresaResponse> listarMatchesEmpresa(Long idEmpresa) {
        return matchRepository.listarMatchesEmpresa(idEmpresa);
    }

    private void registrarMatchSeInexistente(Long idCandidato, Long idVaga) {
        if (!matchRepository.existsByIdCandidatoAndIdVaga(idCandidato, idVaga)) {
            matchRepository.save(new Match(idCandidato, idVaga));
        }
    }
}