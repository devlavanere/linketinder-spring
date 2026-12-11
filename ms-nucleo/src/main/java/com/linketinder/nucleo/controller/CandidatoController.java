package com.linketinder.nucleo.controller;

import com.linketinder.nucleo.dto.NucleoDtos.*;
import com.linketinder.nucleo.model.Candidato;
import com.linketinder.nucleo.service.CandidatoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidatos")
public class CandidatoController {

    private final CandidatoService candidatoService;

    public CandidatoController(CandidatoService candidatoService) {
        this.candidatoService = candidatoService;
    }

    @GetMapping
    public ResponseEntity<List<CandidatoAnonimoResponse>> listar() {
        return ResponseEntity.ok(candidatoService.listarAnonimos());
    }

    @PostMapping
    public ResponseEntity<CriacaoResponse> cadastrar(@Valid @RequestBody CandidatoRequest request) {
        Candidato salvo = candidatoService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CriacaoResponse(salvo.getId(), "Candidato cadastrado com sucesso!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CandidatoAnonimoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CandidatoRequest request
    ) {
        return ResponseEntity.ok(candidatoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPorPath(@PathVariable Long id) {
        candidatoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(params = "id")
    public ResponseEntity<Void> deletarPorQuery(@RequestParam Long id) {
        candidatoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}