package com.linketinder.nucleo.repository;

import com.linketinder.nucleo.model.CurtidaCandidato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CurtidaCandidatoRepository extends JpaRepository<CurtidaCandidato, Long> {

    boolean existsByIdCandidatoAndIdVaga(Long idCandidato, Long idVaga);

    @Query("""
        SELECT v.id FROM Vaga v
        JOIN CurtidaCandidato cc ON cc.idVaga = v.id
        WHERE v.idEmpresa = :idEmpresa AND cc.idCandidato = :idCandidato
    """)
    List<Long> findVagasCurtidasPeloCandidatoNaEmpresa(
            @Param("idEmpresa") Long idEmpresa,
            @Param("idCandidato") Long idCandidato
    );
}