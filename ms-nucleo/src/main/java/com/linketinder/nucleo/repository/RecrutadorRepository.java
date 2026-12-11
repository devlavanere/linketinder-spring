package com.linketinder.nucleo.repository;

import com.linketinder.nucleo.model.Recrutador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecrutadorRepository extends JpaRepository<Recrutador, Long> {
    List<Recrutador> findAllByIdEmpresa(Long idEmpresa);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
}