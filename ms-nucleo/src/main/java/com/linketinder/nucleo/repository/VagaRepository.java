package com.linketinder.nucleo.repository;

import com.linketinder.nucleo.model.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {
    List<Vaga> findAllByIdEmpresa(Long idEmpresa);
}