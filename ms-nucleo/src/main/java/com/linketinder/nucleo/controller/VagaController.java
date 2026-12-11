package com.linketinder.nucleo.controller;

import com.linketinder.nucleo.dto.NucleoDtos.*;
import com.linketinder.nucleo.model.Vaga;
import com.linketinder.nucleo.service.VagaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vagas")
public class VagaController {

    private final VagaService vagaService;

    public VagaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    @GetMapping
    public ResponseEntity<List<VagaResponse>> listar() {
        return ResponseEntity.ok(vagaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VagaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vagaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CriacaoResponse> cadastrar(@Valid @RequestBody VagaRequest request) {
        Vaga salva = vagaService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CriacaoResponse(salva.getId(), "Vaga cadastrada com sucesso!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VagaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody VagaRequest request
    ) {
        return ResponseEntity.ok(vagaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPorPath(@PathVariable Long id) {
        vagaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(params = "id")
    public ResponseEntity<Void> deletarPorQuery(@RequestParam Long id) {
        vagaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}