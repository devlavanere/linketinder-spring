package com.linketinder.nucleo.service;

import com.linketinder.nucleo.dto.NucleoDtos.EmpresaConfidencialResponse;
import com.linketinder.nucleo.dto.NucleoDtos.EmpresaRequest;
import com.linketinder.nucleo.model.Empresa;
import com.linketinder.nucleo.repository.EmpresaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;

    public EmpresaService(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Transactional
    public Empresa cadastrar(EmpresaRequest req) {
        String cnpjLimpo = req.cnpj().replaceAll("\\D", "");
        String cepLimpo = req.cep().replaceAll("\\D", "");

        if (cnpjLimpo.length() != 14) {
            throw new IllegalArgumentException("CNPJ inválido. Deve conter exatamente 14 dígitos.");
        }
        if (empresaRepository.existsByEmail(req.email().trim())) {
            throw new IllegalArgumentException("Já existe uma empresa cadastrada com este e-mail.");
        }
        if (empresaRepository.existsByCnpj(cnpjLimpo)) {
            throw new IllegalArgumentException("Já existe uma empresa cadastrada com este CNPJ.");
        }

        Empresa empresa = new Empresa();
        empresa.setNome(req.nome().trim());
        empresa.setCnpj(cnpjLimpo);
        empresa.setEmail(req.email().trim());
        empresa.setSenha(req.senha());
        empresa.setPais(req.pais().trim());
        empresa.setCep(cepLimpo);
        empresa.setDescricao(req.descricao() != null ? req.descricao().trim() : "");

        return empresaRepository.save(empresa);
    }

    public List<EmpresaConfidencialResponse> listarConfidenciais() {
        return empresaRepository.findAll().stream()
                .map(e -> new EmpresaConfidencialResponse(e.getId(), e.getDescricao()))
                .toList();
    }

    @Transactional
    public EmpresaConfidencialResponse atualizar(Long id, EmpresaRequest req) {
        Empresa existente = empresaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Empresa não encontrada com ID: " + id));

        existente.setNome(req.nome().trim());
        existente.setPais(req.pais().trim());
        existente.setCep(req.cep().replaceAll("\\D", ""));
        existente.setDescricao(req.descricao() != null ? req.descricao().trim() : "");

        Empresa salva = empresaRepository.save(existente);
        return new EmpresaConfidencialResponse(salva.getId(), salva.getDescricao());
    }

    @Transactional
    public void deletar(Long id) {
        if (!empresaRepository.existsById(id)) {
            throw new NoSuchElementException("Empresa não encontrada com ID: " + id);
        }
        empresaRepository.deleteById(id);
    }
}