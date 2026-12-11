package com.linketinder.competencias.service

import com.linketinder.competencias.dto.CandidatoCompetenciaItemRequest
import com.linketinder.competencias.model.CandidatoCompetencia
import com.linketinder.competencias.model.Competencia
import com.linketinder.competencias.model.NivelCompetencia
import com.linketinder.competencias.repository.CandidatoCompetenciaRepository
import com.linketinder.competencias.repository.CompetenciaRepository
import com.linketinder.competencias.repository.VagaCompetenciaRepository
import spock.lang.Specification

class CompetenciaServiceSpec extends Specification {

    CompetenciaRepository competenciaRepo = Mock()
    CandidatoCompetenciaRepository candidatoCompRepo = Mock()
    VagaCompetenciaRepository vagaCompRepo = Mock()
    CompetenciaService service = new CompetenciaService(competenciaRepo, candidatoCompRepo, vagaCompRepo)

    def "Deve criar competencia inedita e vincular ao candidato com nivel normalizado"() {
        given: "Uma competencia ainda nao persistida no banco"
        def itens = [new CandidatoCompetenciaItemRequest("Kotlin", "avançado")]
        def novaComp = new Competencia(id: 10L, nome: "Kotlin")

        competenciaRepo.findByNomeIgnoreCase("Kotlin") >> Optional.empty()
        competenciaRepo.save(_ as Competencia) >> novaComp
        candidatoCompRepo.findByIdCandidatoAndCompetenciaId(1L, 10L) >> Optional.empty()
        candidatoCompRepo.findAllByIdCandidatoWithCompetencia(1L) >> [
        new CandidatoCompetencia(1L, novaComp, NivelCompetencia.AVANCADO)
        ]

        when: "Vincula a competencia ao candidato"
        def resultado = service.vincularAoCandidato(1L, itens)

        then: "A competencia e criada e vinculada com nivel AVANCADO"
        1 * candidatoCompRepo.save({ CandidatoCompetencia cc ->
                cc.idCandidato == 1L &&
                        cc.competencia.nome == "Kotlin" &&
                        cc.nivel == NivelCompetencia.AVANCADO
        })
        resultado.size() == 1
        resultado[0].nome() == "Kotlin"
        resultado[0].nivel() == "AVANCADO"
    }

    def "Deve rejeitar nivel invalido ao vincular competencia"() {
        given:
        def itens = [new CandidatoCompetenciaItemRequest("Java", "expert")]

        when:
        service.vincularAoCandidato(1L, itens)

        then:
        thrown(IllegalArgumentException)
        0 * candidatoCompRepo.save(_)
    }

    def "Deve rejeitar id de candidato invalido"() {
        when:
        service.vincularAoCandidato(0L, [new CandidatoCompetenciaItemRequest("Java", "BASICO")])

        then:
        def erro = thrown(IllegalArgumentException)
        erro.message == "ID do candidato inválido."
    }
}