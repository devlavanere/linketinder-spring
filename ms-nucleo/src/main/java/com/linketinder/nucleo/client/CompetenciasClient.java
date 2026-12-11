package com.linketinder.nucleo.client;

import com.linketinder.nucleo.dto.NucleoDtos.CompetenciaNivelResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class CompetenciasClient {

    private static final Logger log = LoggerFactory.getLogger(CompetenciasClient.class);
    private final RestClient restClient;

    public CompetenciasClient(RestClient competenciasRestClient) {
        this.restClient = competenciasRestClient;
    }

    public Map<Long, List<CompetenciaNivelResponse>> listarCompetenciasDeCandidatos() {
        try {
            Map<Long, List<CompetenciaNivelResponse>> resposta = restClient.get()
                    .uri("/api/competencias/candidatos")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return resposta != null ? resposta : Collections.emptyMap();
        } catch (Exception e) {
            log.warn("MS-Competencias indisponível ao listar competências de candidatos: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    public void removerCompetenciasDeCandidato(Long idCandidato) {
        try {
            restClient.delete()
                    .uri("/api/competencias/candidatos/{id}", idCandidato)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Falha ao limpar competências do candidato {}: {}", idCandidato, e.getMessage());
        }
    }

    public void vincularCompetenciasAVaga(Long idVaga, List<String> competencias) {
        if (competencias == null || competencias.isEmpty()) return;
        restClient.post()
                .uri("/api/competencias/vagas/{id}", idVaga)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("competencias", competencias))
                .retrieve()
                .toBodilessEntity();
    }

    public Map<Long, List<String>> listarCompetenciasDeVagas() {
        try {
            Map<Long, List<String>> resposta = restClient.get()
                    .uri("/api/competencias/vagas")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return resposta != null ? resposta : Collections.emptyMap();
        } catch (Exception e) {
            log.warn("MS-Competencias indisponível ao listar competências de vagas: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    public void removerCompetenciasDeVaga(Long idVaga) {
        try {
            restClient.delete()
                    .uri("/api/competencias/vagas/{id}", idVaga)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Falha ao limpar competências da vaga {}: {}", idVaga, e.getMessage());
        }
    }
}