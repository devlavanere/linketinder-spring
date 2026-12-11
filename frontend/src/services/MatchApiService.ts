import type { ICurtidaResposta, IMatchCandidato, IMatchEmpresa } from '../models';
import {NUCLEO_API_URL} from "../config/api.ts";

export class MatchApiService {
    private readonly CURTIDAS_URL = `${NUCLEO_API_URL}/curtidas`;
    private readonly MATCHES_URL = `${NUCLEO_API_URL}/matches`;

    async candidatoCurteVaga(idCandidato: number, idVaga: number): Promise<ICurtidaResposta> {
        try {
            const resposta = await fetch(this.CURTIDAS_URL, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    tipo: 'candidato',
                    idCandidato,
                    idVaga
                })
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao registrar interesse na vaga.');
            }

            return (await resposta.json()) as ICurtidaResposta;
        } catch (erro) {
            console.error('Falha de comunicação ao curtir vaga:', erro);
            throw erro;
        }
    }

    async empresaCurteCandidato(
        idEmpresa: number,
        idCandidato: number,
        idRecrutador?: number
    ): Promise<ICurtidaResposta> {
        try {
            const resposta = await fetch(this.CURTIDAS_URL, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    tipo: 'empresa',
                    idEmpresa,
                    idCandidato,
                    idRecrutador
                })
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao curtir candidato.');
            }

            return (await resposta.json()) as ICurtidaResposta;
        } catch (erro) {
            console.error('Falha de comunicação ao curtir candidato:', erro);
            throw erro;
        }
    }

    async listarMatchesCandidato(idCandidato: number): Promise<IMatchCandidato[]> {
        try {
            const resposta = await fetch(`${this.MATCHES_URL}?tipo=candidato&id=${idCandidato}`, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao listar matches do candidato.');
            }

            return (await resposta.json()) as IMatchCandidato[];
        } catch (erro) {
            console.error('Falha de comunicação ao listar matches do candidato:', erro);
            throw erro;
        }
    }

    async listarMatchesEmpresa(idEmpresa: number): Promise<IMatchEmpresa[]> {
        try {
            const resposta = await fetch(`${this.MATCHES_URL}?tipo=empresa&id=${idEmpresa}`, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao listar matches da empresa.');
            }

            return (await resposta.json()) as IMatchEmpresa[];
        } catch (erro) {
            console.error('Falha de comunicação ao listar matches da empresa:', erro);
            throw erro;
        }
    }
}