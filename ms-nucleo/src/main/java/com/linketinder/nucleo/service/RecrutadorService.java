package com.linketinder.nucleo.service;

import com.linketinder.nucleo.dto.NucleoDtos.RecrutadorRequest;
import com.linketinder.nucleo.dto.NucleoDtos.RecrutadorResponse;
import com.linketinder.nucleo.model.Recrutador;
import com.linketinder.nucleo.repository.CandidatoRepository;
import com.linketinder.nucleo.repository.EmpresaRepository;
import com.linketinder.nucleo.repository.RecrutadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class RecrutadorService {

    private final RecrutadorRepository recrutadorRepository;
    private final CandidatoRepository candidatoRepository;
    private final EmpresaRepository empresaRepository;

    public RecrutadorService(
            RecrutadorRepository recrutadorRepository,
            CandidatoRepository candidatoRepository,
            EmpresaRepository empresaRepository
    ) {
        this.recrutadorRepository = recrutadorRepository;
        this.candidatoRepository = candidatoRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional
    public RecrutadorResponse cadastrar(RecrutadorRequest req) {
        String cpfLimpo = req.cpf().replaceAll("\\D", "");
        String emailLimpo = req.email().trim();

        if (cpfLimpo.length() != 11) {
            throw new IllegalArgumentException("CPF inválido. Deve conter exatamente 11 dígitos.");
        }
        if (req.dataNascimento().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser futura.");
        }
        if (req.senha().length() < 8) {
            throw new IllegalArgumentException("Senha do recrutador deve ter pelo menos 8 caracteres.");
        }
        if (candidatoRepository.existsByEmail(emailLimpo)
                || empresaRepository.existsByEmail(emailLimpo)
                || recrutadorRepository.existsByEmail(emailLimpo)) {
            throw new IllegalArgumentException("E-mail já está em uso no sistema.");
        }
        if (candidatoRepository.existsByCpf(cpfLimpo) || recrutadorRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("CPF já está em uso no sistema.");
        }

        Recrutador r = new Recrutador();
        r.setNome(req.nome().trim());
        r.setEmail(emailLimpo);
        r.setCpf(cpfLimpo);
        r.setSenha(req.senha());
        r.setDataNascimento(req.dataNascimento());
        r.setAreaRecrutamento(req.areaRecrutamento());
        r.setDescricao(req.descricao());
        r.setIdEmpresa(req.idEmpresa());

        if (r.getIdade() < 18) {
            throw new IllegalArgumentException("O recrutador deve ter pelo menos 18 anos.");
        }

        Recrutador salvo = recrutadorRepository.save(r);
        return toResponse(salvo);
    }

    public List<RecrutadorResponse> listarPorEmpresa(Long idEmpresa) {
        if (idEmpresa == null || idEmpresa <= 0) {
            throw new IllegalArgumentException("ID da empresa inválido.");
        }
        return recrutadorRepository.findAllByIdEmpresa(idEmpresa).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deletar(Long id) {
        if (!recrutadorRepository.existsById(id)) {
            throw new NoSuchElementException("Recrutador não encontrado com ID: " + id);
        }
        recrutadorRepository.deleteById(id);
    }

    private RecrutadorResponse toResponse(Recrutador r) {
        return new RecrutadorResponse(r.getId(), r.getNome(), r.getAreaRecrutamento(), r.getDescricao(), r.getIdEmpresa());
    }
}