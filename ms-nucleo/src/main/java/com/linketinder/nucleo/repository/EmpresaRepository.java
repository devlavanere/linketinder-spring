package com.linketinder.nucleo.repository;

import com.linketinder.nucleo.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    Optional<Empresa> findByEmailAndSenha(String email, String senha);
    boolean existsByEmail(String email);
    boolean existsByCnpj(String cnpj);
}