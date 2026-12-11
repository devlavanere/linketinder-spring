package com.linketinder.nucleo.service;

import com.linketinder.nucleo.client.CompetenciasClient;
import com.linketinder.nucleo.dto.NucleoDtos.VagaRequest;
import com.linketinder.nucleo.dto.NucleoDtos.VagaResponse;
import com.linketinder.nucleo.model.Vaga;
import com.linketinder.nucleo.repository.EmpresaRepository;
import com.linketinder.nucleo.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class VagaService {

    private final VagaRepository vagaRepository;
    private final EmpresaRepository empresaRepository;
    private final CompetenciasClient competenciasClient;

    public VagaService(
            VagaRepository vagaRepository,
            EmpresaRepository empresaRepository,
            CompetenciasClient competenciasClient
    ) {
        this.vagaRepository = vagaRepository;
        this.empresaRepository = empresaRepository;
        this.competenciasClient = competenciasClient;
    }

    @Transactional
    public Vaga cadastrar(VagaRequest req) {
        String titulo = req.tituloResolvido();
        if (titulo.length() < 5) {
            throw new IllegalArgumentException("O título da vaga deve ter no mínimo 5 caracteres.");
        }
        if (!empresaRepository.existsById(req.idEmpresa())) {
            throw new NoSuchElementException("Empresa não encontrada com ID: " + req.idEmpresa());
        }

        Vaga vaga = new Vaga();
        vaga.setIdEmpresa(req.idEmpresa());
        vaga.setNome(titulo);
        vaga.setDescricao(req.descricao().trim());
        vaga.setLocal(req.local().trim());

        Vaga salva = vagaRepository.save(vaga);

        if (req.competencias() != null && !req.competencias().isEmpty()) {
            competenciasClient.vincularCompetenciasAVaga(salva.getId(), req.competencias());
        }

        return salva;
    }

    public List<VagaResponse> listar() {
        List<Vaga> vagas = vagaRepository.findAll();
        Map<Long, List<String>> mapaCompetencias = competenciasClient.listarCompetenciasDeVagas();

        return vagas.stream()
                .map(v -> new VagaResponse(
                        v.getId(),
                        v.getIdEmpresa(),
                        v.getNome(),
                        v.getDescricao(),
                        v.getLocal(),
                        mapaCompetencias.getOrDefault(v.getId(), Collections.emptyList())
                ))
                .toList();
    }

    public VagaResponse buscarPorId(Long id) {
        Vaga v = vagaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Vaga não encontrada com ID: " + id));
        List<String> competencias = competenciasClient.listarCompetenciasDeVagas()
                .getOrDefault(v.getId(), Collections.emptyList());

        return new VagaResponse(v.getId(), v.getIdEmpresa(), v.getNome(), v.getDescricao(), v.getLocal(), competencias);
    }

    @Transactional
    public VagaResponse atualizar(Long id, VagaRequest req) {
        Vaga existente = vagaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Vaga não encontrada com ID: " + id));

        String titulo = req.tituloResolvido();
        if (titulo.length() < 5) {
            throw new IllegalArgumentException("O título da vaga deve ter no mínimo 5 caracteres.");
        }

        existente.setNome(titulo);
        existente.setDescricao(req.descricao().trim());
        existente.setLocal(req.local().trim());
        Vaga salva = vagaRepository.save(existente);

        if (req.competencias() != null && !req.competencias().isEmpty()) {
            competenciasClient.removerCompetenciasDeVaga(salva.getId());
            competenciasClient.vincularCompetenciasAVaga(salva.getId(), req.competencias());
        }

        List<String> competencias = req.competencias() != null ? req.competencias() : Collections.emptyList();
        return new VagaResponse(salva.getId(), salva.getIdEmpresa(), salva.getNome(), salva.getDescricao(), salva.getLocal(), competencias);
    }

    @Transactional
    public void deletar(Long id) {
        if (!vagaRepository.existsById(id)) {
            throw new NoSuchElementException("Vaga não encontrada com ID: " + id);
        }
        vagaRepository.deleteById(id);
        competenciasClient.removerCompetenciasDeVaga(id);
    }
}