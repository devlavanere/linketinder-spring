package com.linketinder.nucleo.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "matches",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_candidato", "id_vaga"})
)
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_candidato", nullable = false)
    private Long idCandidato;

    @Column(name = "id_vaga", nullable = false)
    private Long idVaga;

    public Match() {}

    public Match(Long idCandidato, Long idVaga) {
        this.idCandidato = idCandidato;
        this.idVaga = idVaga;
    }

    public Long getId() { return id; }
    public Long getIdCandidato() { return idCandidato; }
    public Long getIdVaga() { return idVaga; }
}