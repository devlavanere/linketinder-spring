package com.linketinder.nucleo.controller;

import com.linketinder.nucleo.dto.NucleoDtos.*;
import com.linketinder.nucleo.model.Empresa;
import com.linketinder.nucleo.service.EmpresaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping
    public ResponseEntity<List<EmpresaConfidencialResponse>> listar() {
        return ResponseEntity.ok(empresaService.listarConfidenciais());
    }

    @PostMapping
    public ResponseEntity<CriacaoResponse> cadastrar(@Valid @RequestBody EmpresaRequest request) {
        Empresa salva = empresaService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CriacaoResponse(salva.getId(), "Empresa cadastrada com sucesso!"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpresaConfidencialResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EmpresaRequest request
    ) {
        return ResponseEntity.ok(empresaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPorPath(@PathVariable Long id) {
        empresaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(params = "id")
    public ResponseEntity<Void> deletarPorQuery(@RequestParam Long id) {
        empresaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}