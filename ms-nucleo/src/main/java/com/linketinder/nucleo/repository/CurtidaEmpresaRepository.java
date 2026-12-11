package com.linketinder.nucleo.repository;

import com.linketinder.nucleo.model.CurtidaEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurtidaEmpresaRepository extends JpaRepository<CurtidaEmpresa, Long> {
    boolean existsByIdEmpresaAndIdCandidato(Long idEmpresa, Long idCandidato);
}