
package com.linketinder.competencias.controller;

import com.linketinder.competencias.dto.*;
import com.linketinder.competencias.service.CompetenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/competencias")
public class CompetenciaController {

    private final CompetenciaService competenciaService;

    public CompetenciaController(CompetenciaService competenciaService) {
        this.competenciaService = competenciaService;
    }

    // --- CRUD de Competências ---

    @GetMapping
    public ResponseEntity<List<CompetenciaResponse>> listarTodas() {
        return ResponseEntity.ok(competenciaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompetenciaResponse> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(competenciaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CompetenciaResponse> criar(
            @Valid @RequestBody CompetenciaRequest request) {

        CompetenciaResponse criada = competenciaService.criar(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompetenciaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CompetenciaRequest request) {

        return ResponseEntity.ok(
                competenciaService.atualizar(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        competenciaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    // --- Vínculos de Candidato ---

    @PostMapping("/candidatos/{idCandidato}")
    public ResponseEntity<List<CandidatoCompetenciaResponse>> vincularAoCandidato(
            @PathVariable Long idCandidato,
            @Valid @RequestBody VincularCandidatoRequest request) {

        List<CandidatoCompetenciaResponse> resultado =
                competenciaService.vincularAoCandidato(
                        idCandidato,
                        request.competencias()
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @GetMapping("/candidatos/{idCandidato}")
    public ResponseEntity<List<CandidatoCompetenciaResponse>> listarPorCandidato(
            @PathVariable Long idCandidato) {

        return ResponseEntity.ok(
                competenciaService.listarPorCandidato(idCandidato)
        );
    }

    @GetMapping("/candidatos")
    public ResponseEntity<Map<Long, List<CandidatoCompetenciaResponse>>> listarTodasDeCandidatos() {

        return ResponseEntity.ok(
                competenciaService.listarAgrupadasPorCandidatos()
        );
    }

    @DeleteMapping("/candidatos/{idCandidato}")
    public ResponseEntity<Void> removerPorCandidato(
            @PathVariable Long idCandidato) {

        competenciaService.removerPorCandidato(idCandidato);
        return ResponseEntity.noContent().build();
    }

    // --- Vínculos de Vaga ---

    @PostMapping("/vagas/{idVaga}")
    public ResponseEntity<List<String>> vincularAVaga(
            @PathVariable Long idVaga,
            @Valid @RequestBody VincularVagaRequest request) {

        List<String> resultado =
                competenciaService.vincularAVaga(
                        idVaga,
                        request.competencias()
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @GetMapping("/vagas/{idVaga}")
    public ResponseEntity<List<String>> listarPorVaga(
            @PathVariable Long idVaga) {

        return ResponseEntity.ok(
                competenciaService.listarPorVaga(idVaga)
        );
    }

    @GetMapping("/vagas")
    public ResponseEntity<Map<Long, List<String>>> listarTodasDeVagas() {

        return ResponseEntity.ok(
                competenciaService.listarAgrupadasPorVagas()
        );
    }

    @DeleteMapping("/vagas/{idVaga}")
    public ResponseEntity<Void> removerPorVaga(@PathVariable Long idVaga) {

        competenciaService.removerPorVaga(idVaga);
        return ResponseEntity.noContent().build();
    }
}
