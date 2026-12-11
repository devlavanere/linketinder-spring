package com.linketinder.nucleo.controller;

import com.linketinder.nucleo.dto.NucleoDtos.CurtidaRequest;
import com.linketinder.nucleo.dto.NucleoDtos.CurtidaResponse;
import com.linketinder.nucleo.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/curtidas")
    public ResponseEntity<CurtidaResponse> curtir(@Valid @RequestBody CurtidaRequest req) {
        boolean isMatch;

        if ("candidato".equalsIgnoreCase(req.tipo())) {
            isMatch = matchService.candidatoCurteVaga(req.idCandidato(), req.idVaga());
        } else if ("empresa".equalsIgnoreCase(req.tipo())) {
            if (req.idRecrutador() != null) {
                isMatch = matchService.recrutadorCurteCandidato(req.idRecrutador(), req.idCandidato());
            } else {
                isMatch = matchService.empresaCurteCandidato(req.idEmpresa(), req.idCandidato(), null);
            }
        } else {
            throw new IllegalArgumentException("Campo 'tipo' deve ser 'candidato' ou 'empresa'.");
        }

        String mensagem = isMatch
                ? "IT'S A MATCH! Interesse mútuo confirmado."
                : "Curtida registrada com sucesso!";

        return ResponseEntity.status(HttpStatus.CREATED).body(new CurtidaResponse(isMatch, mensagem));
    }

    @GetMapping("/matches")
    public ResponseEntity<?> listarMatches(@RequestParam String tipo, @RequestParam Long id) {
        if ("candidato".equalsIgnoreCase(tipo)) {
            return ResponseEntity.ok(matchService.listarMatchesCandidato(id));
        }
        if ("empresa".equalsIgnoreCase(tipo)) {
            return ResponseEntity.ok(matchService.listarMatchesEmpresa(id));
        }
        throw new IllegalArgumentException("Parâmetro 'tipo' deve ser 'candidato' ou 'empresa'.");
    }
}