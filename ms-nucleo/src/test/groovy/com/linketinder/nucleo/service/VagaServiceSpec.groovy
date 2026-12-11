package com.linketinder.nucleo.service

import com.linketinder.nucleo.client.CompetenciasClient
import com.linketinder.nucleo.dto.NucleoDtos.VagaRequest
import com.linketinder.nucleo.model.Vaga
import com.linketinder.nucleo.repository.EmpresaRepository
import com.linketinder.nucleo.repository.VagaRepository
import spock.lang.Specification

class VagaServiceSpec extends Specification {

    VagaRepository vagaRepo = Mock()
    EmpresaRepository empresaRepo = Mock()
    CompetenciasClient competenciasClient = Mock()
    VagaService service = new VagaService(vagaRepo, empresaRepo, competenciasClient)

    def "Deve criar vaga e enviar competencias para o MS-Competencias"() {
        given:
        def req = new VagaRequest(1L, "Dev Java Spring", null, "Backend microsservicos", "Remoto", ["Java", "Spring"])
        empresaRepo.existsById(1L) >> true
        vagaRepo.save(_ as Vaga) >> { Vaga v -> v.id = 99L; return v }

        when:
        def salva = service.cadastrar(req)

        then:
        salva.id == 99L
        1 * competenciasClient.vincularCompetenciasAVaga(99L, ["Java", "Spring"])
    }

    def "Deve bloquear vaga com titulo menor que 5 caracteres"() {
        given:
        def req = new VagaRequest(1L, "Dev", null, "Curto", "Remoto", ["Java"])

        when:
        service.cadastrar(req)

        then:
        thrown(IllegalArgumentException)
        0 * vagaRepo.save(_)
        0 * competenciasClient.vincularCompetenciasAVaga(_, _)
    }
}