package com.linketinder.nucleo.service

import com.linketinder.nucleo.model.Match
import com.linketinder.nucleo.model.Vaga
import com.linketinder.nucleo.repository.*
import spock.lang.Specification

class MatchServiceSpec extends Specification {

    CurtidaCandidatoRepository curtidaCandRepo = Mock()
    CurtidaEmpresaRepository curtidaEmpRepo = Mock()
    MatchRepository matchRepo = Mock()
    VagaRepository vagaRepo = Mock()
    RecrutadorRepository recrutadorRepo = Mock()

    MatchService service = new MatchService(
            curtidaCandRepo, curtidaEmpRepo, matchRepo, vagaRepo, recrutadorRepo
    )

    def "Deve gerar Match quando candidato curte vaga de empresa que ja o curtiu"() {
        given:
        def vaga = new Vaga(id: 10L, idEmpresa: 2L, nome: "Dev Spring")
        vagaRepo.findById(10L) >> Optional.of(vaga)
        curtidaCandRepo.existsByIdCandidatoAndIdVaga(5L, 10L) >> false
        curtidaEmpRepo.existsByIdEmpresaAndIdCandidato(2L, 5L) >> true
        matchRepo.existsByIdCandidatoAndIdVaga(5L, 10L) >> false

        when:
        boolean resultado = service.candidatoCurteVaga(5L, 10L)

        then:
        1 * curtidaCandRepo.save(_)
        1 * matchRepo.save({ Match m -> m.idCandidato == 5L && m.idVaga == 10L })
        resultado == true
    }

    def "Deve gerar Match em multiplas vagas quando empresa curte candidato"() {
        given:
        curtidaEmpRepo.existsByIdEmpresaAndIdCandidato(1L, 7L) >> false
        curtidaCandRepo.findVagasCurtidasPeloCandidatoNaEmpresa(1L, 7L) >> [10L, 11L]
        matchRepo.existsByIdCandidatoAndIdVaga(7L, _) >> false

        when:
        boolean resultado = service.empresaCurteCandidato(1L, 7L, null)

        then:
        1 * curtidaEmpRepo.save(_)
        2 * matchRepo.save(_)
        resultado == true
    }

    def "Deve bloquear curtida com IDs invalidos"() {
        when:
        service.candidatoCurteVaga(0L, -1L)

        then:
        thrown(IllegalArgumentException)
        0 * matchRepo.save(_)
    }
}