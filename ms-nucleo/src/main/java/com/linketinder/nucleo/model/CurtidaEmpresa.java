package com.linketinder.nucleo.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "curtidas_empresas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_empresa", "id_candidato"})
)
public class CurtidaEmpresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_empresa", nullable = false)
    private Long idEmpresa;

    @Column(name = "id_candidato", nullable = false)
    private Long idCandidato;

    @Column(name = "id_recrutador")
    private Long idRecrutador;

    public CurtidaEmpresa() {}

    public CurtidaEmpresa(Long idEmpresa, Long idCandidato, Long idRecrutador) {
        this.idEmpresa = idEmpresa;
        this.idCandidato = idCandidato;
        this.idRecrutador = idRecrutador;
    }

    public Long getId() { return id; }
    public Long getIdEmpresa() { return idEmpresa; }
    public Long getIdCandidato() { return idCandidato; }
    public Long getIdRecrutador() { return idRecrutador; }
}