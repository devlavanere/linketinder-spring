package com.linketinder.competencias.repository;

import com.linketinder.competencias.model.Competencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompetenciaRepository extends JpaRepository<Competencia, Long> {
    Optional<Competencia> findByNomeIgnoreCase(String nome);
    List<Competencia> findAllByOrderByNomeAsc();
}