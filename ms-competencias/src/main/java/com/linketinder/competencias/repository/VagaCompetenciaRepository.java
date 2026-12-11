
package com.linketinder.competencias.repository;

import com.linketinder.competencias.model.VagaCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VagaCompetenciaRepository
        extends JpaRepository<VagaCompetencia, Long> {

    @Query("""
            SELECT vc
            FROM VagaCompetencia vc
            JOIN FETCH vc.competencia
            WHERE vc.idVaga = :idVaga
            """)
    List<VagaCompetencia> findAllByIdVagaWithCompetencia(
            @Param("idVaga") Long idVaga
    );

    @Query("""
            SELECT vc
            FROM VagaCompetencia vc
            JOIN FETCH vc.competencia
            """)
    List<VagaCompetencia> findAllWithCompetencia();

    boolean existsByIdVagaAndCompetenciaId(
            Long idVaga,
            Long idCompetencia
    );

    void deleteByIdVaga(Long idVaga);
}
