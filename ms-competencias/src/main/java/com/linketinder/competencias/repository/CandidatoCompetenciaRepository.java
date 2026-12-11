package com.linketinder.competencias.repository;

import com.linketinder.competencias.model.CandidatoCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidatoCompetenciaRepository extends JpaRepository<CandidatoCompetencia, Long> {

    @Query("SELECT cc FROM CandidatoCompetencia cc JOIN FETCH cc.competencia WHERE cc.idCandidato = :idCandidato")
    List<CandidatoCompetencia> findAllByIdCandidatoWithCompetencia(@Param("idCandidato") Long idCandidato);

    @Query("SELECT cc FROM CandidatoCompetencia cc JOIN FETCH cc.competencia")
    List<CandidatoCompetencia> findAllWithCompetencia();

    Optional<CandidatoCompetencia> findByIdCandidatoAndCompetenciaId(Long idCandidato, Long idCompetencia);

    void deleteByIdCandidato(Long idCandidato);
}