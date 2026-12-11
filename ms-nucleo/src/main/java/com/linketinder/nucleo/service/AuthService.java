package com.linketinder.nucleo.service;

import com.linketinder.nucleo.dto.NucleoDtos.LoginResponse;
import com.linketinder.nucleo.repository.CandidatoRepository;
import com.linketinder.nucleo.repository.EmpresaRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final CandidatoRepository candidatoRepository;
    private final EmpresaRepository empresaRepository;

    public AuthService(CandidatoRepository candidatoRepository, EmpresaRepository empresaRepository) {
        this.candidatoRepository = candidatoRepository;
        this.empresaRepository = empresaRepository;
    }

    public Optional<LoginResponse> autenticar(String email, String senha) {
        String emailLimpo = email.trim();
        return candidatoRepository.findByEmailAndSenha(emailLimpo, senha)
                .map(c -> new LoginResponse(c.getId(), "candidato", c.getNome()))
                .or(() -> empresaRepository.findByEmailAndSenha(emailLimpo, senha)
                        .map(e -> new LoginResponse(e.getId(), "empresa", e.getNome())));
    }
}