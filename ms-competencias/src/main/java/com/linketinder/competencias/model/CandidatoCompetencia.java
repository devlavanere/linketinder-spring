package com.linketinder.competencias.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "candidato_competencia",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_candidato", "id_competencia"})
)
public class CandidatoCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_candidato", nullable = false)
    private Long idCandidato;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia", nullable = false)
    private Competencia competencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NivelCompetencia nivel = NivelCompetencia.MEDIO;

    public CandidatoCompetencia() {}

    public CandidatoCompetencia(Long idCandidato, Competencia competencia, NivelCompetencia nivel) {
        this.idCandidato = idCandidato;
        this.competencia = competencia;
        this.nivel = nivel;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdCandidato() {
        return idCandidato;
    }

    public void setIdCandidato(Long idCandidato) {
        this.idCandidato = idCandidato;
    }

    public Competencia getCompetencia() {
        return competencia;
    }

    public void setCompetencia(Competencia competencia) {
        this.competencia = competencia;
    }

    public NivelCompetencia getNivel() {
        return nivel;
    }

    public void setNivel(NivelCompetencia nivel) {
        this.nivel = nivel;
    }
}