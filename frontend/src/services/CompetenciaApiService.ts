import type {ICompetencia, ICompetenciaNivel} from '../models';
import {COMPETENCIAS_API_URL} from "../config/api.ts";

export class CompetenciaApiService {
    private readonly API_URL = `${COMPETENCIAS_API_URL}/competencias`;

    async listar(): Promise<ICompetencia[]> {
        try {
            const resposta = await fetch(this.API_URL, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao listar competências.');
            }

            return (await resposta.json()) as ICompetencia[];
        } catch (erro) {
            console.error('Falha de comunicação com o MS-Competências (porta 8082):', erro);
            throw erro;
        }
    }

    async listarDoCandidato(idCandidato: number): Promise<ICompetenciaNivel[]> {
        const resposta = await fetch(`${this.API_URL}/candidatos/${idCandidato}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' }
        });

        if (!resposta.ok) {
            const erro = await resposta.json();
            throw new Error(erro.erro || 'Erro ao buscar competências do candidato.');
        }

        return (await resposta.json()) as ICompetenciaNivel[];
    }

    async vincularAoCandidato(
        idCandidato: number,
        competencias: ICompetenciaNivel[]
    ): Promise<ICompetenciaNivel[]> {
        try {
            const resposta = await fetch(`${this.API_URL}/candidatos/${idCandidato}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ competencias })
            });

            if (resposta.status === 201) {
                return (await resposta.json()) as ICompetenciaNivel[];
            }

            const erro = await resposta.json();
            throw new Error(erro.erro || 'Erro ao vincular competências.');
        } catch (erro) {
            console.error('Falha de comunicação ao vincular competências:', erro);
            throw erro;
        }
    }
}