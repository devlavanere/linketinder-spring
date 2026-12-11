package com.linketinder.nucleo.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "curtidas_candidatos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_candidato", "id_vaga"})
)
public class CurtidaCandidato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_candidato", nullable = false)
    private Long idCandidato;

    @Column(name = "id_vaga", nullable = false)
    private Long idVaga;

    public CurtidaCandidato() {}

    public CurtidaCandidato(Long idCandidato, Long idVaga) {
        this.idCandidato = idCandidato;
        this.idVaga = idVaga;
    }

    public Long getId() { return id; }
    public Long getIdCandidato() { return idCandidato; }
    public Long getIdVaga() { return idVaga; }
}