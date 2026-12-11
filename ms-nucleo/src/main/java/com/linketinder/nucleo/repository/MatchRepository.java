package com.linketinder.nucleo.repository;

import com.linketinder.nucleo.dto.NucleoDtos.MatchCandidatoResponse;
import com.linketinder.nucleo.dto.NucleoDtos.MatchEmpresaResponse;
import com.linketinder.nucleo.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    boolean existsByIdCandidatoAndIdVaga(Long idCandidato, Long idVaga);

    @Query("""
        SELECT new com.linketinder.nucleo.dto.NucleoDtos$MatchCandidatoResponse(
            m.id, v.id, v.nome, e.id, e.nome, e.email, e.descricao
        )
        FROM Match m
        JOIN Vaga v ON m.idVaga = v.id
        JOIN Empresa e ON v.idEmpresa = e.id
        WHERE m.idCandidato = :idCandidato
    """)
    List<MatchCandidatoResponse> listarMatchesCandidato(@Param("idCandidato") Long idCandidato);

    @Query("""
        SELECT new com.linketinder.nucleo.dto.NucleoDtos$MatchEmpresaResponse(
            m.id, v.id, v.nome, c.id, CONCAT(c.nome, ' ', c.sobrenome), c.email, c.descricao
        )
        FROM Match m
        JOIN Vaga v ON m.idVaga = v.id
        JOIN Candidato c ON m.idCandidato = c.id
        WHERE v.idEmpresa = :idEmpresa
    """)
    List<MatchEmpresaResponse> listarMatchesEmpresa(@Param("idEmpresa") Long idEmpresa);
}