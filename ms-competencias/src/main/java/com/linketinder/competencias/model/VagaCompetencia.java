package com.linketinder.competencias.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "vaga_competencia",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_vaga", "id_competencia"})
)
public class VagaCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_vaga", nullable = false)
    private Long idVaga;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia", nullable = false)
    private Competencia competencia;

    public VagaCompetencia() {}

    public VagaCompetencia(Long idVaga, Competencia competencia) {
        this.idVaga = idVaga;
        this.competencia = competencia;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdVaga() { return idVaga; }
    public void setIdVaga(Long idVaga) { this.idVaga = idVaga; }

    public Competencia getCompetencia() { return competencia; }
    public void setCompetencia(Competencia competencia) { this.competencia = competencia; }
}