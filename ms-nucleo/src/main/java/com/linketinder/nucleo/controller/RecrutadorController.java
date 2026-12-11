package com.linketinder.nucleo.controller;

import com.linketinder.nucleo.dto.NucleoDtos.*;
import com.linketinder.nucleo.service.RecrutadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recrutadores")
public class RecrutadorController {

    private final RecrutadorService recrutadorService;

    public RecrutadorController(RecrutadorService recrutadorService) {
        this.recrutadorService = recrutadorService;
    }

    @GetMapping
    public ResponseEntity<List<RecrutadorResponse>> listarPorEmpresa(@RequestParam Long idEmpresa) {
        return ResponseEntity.ok(recrutadorService.listarPorEmpresa(idEmpresa));
    }

    @PostMapping
    public ResponseEntity<CriacaoResponse> cadastrar(@Valid @RequestBody RecrutadorRequest request) {
        RecrutadorResponse salvo = recrutadorService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CriacaoResponse(salvo.id(), "Recrutador cadastrado com sucesso!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPorPath(@PathVariable Long id) {
        recrutadorService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(params = "id")
    public ResponseEntity<Void> deletarPorQuery(@RequestParam Long id) {
        recrutadorService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}