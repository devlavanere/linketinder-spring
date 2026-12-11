import type {ICandidato, ICompetenciaNivel} from '../models';
import type { ICrudService } from './interfaces/ICrudService';
import {NUCLEO_API_URL} from "../config/api.ts";

export class CandidatoApiService implements ICrudService<ICandidato> {
    private readonly API_URL = `${NUCLEO_API_URL}/candidatos`;

    async listar(): Promise<ICandidato[]> {
        try {
            const resposta = await fetch(this.API_URL, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (!resposta.ok) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao listar candidatos.');
            }

            const dados = await resposta.json();
            return dados.map((c: {
                id: number;
                pais?: string;
                descricao?: string;
                competencias?: ICompetenciaNivel[];
            }) => {
                const detalhadas = Array.isArray(c.competencias) ? c.competencias : [];
                return {
                    id: String(c.id),
                    nome: 'Candidato Anônimo',
                    email: '',
                    cpf: '',
                    estado: c.pais ?? '',
                    cep: '',
                    descricao: c.descricao ?? '',
                    competencias: detalhadas.map(comp => comp.nome),
                    competenciasDetalhadas: detalhadas
                };
            });
        } catch (erro) {
            console.error('Falha de comunicação ao listar candidatos:', erro);
            throw erro;
        }
    }

    async adicionar(candidato: ICandidato): Promise<number | void> {
        const cpfLimpo = candidato.cpf.replace(/\D/g, '');
        const cepLimpo = candidato.cep.replace(/\D/g, '');

        const nomeCompleto = candidato.nome.trim();
        const espacoIdx = nomeCompleto.indexOf(' ');
        const primeiroNome = candidato.sobrenome
            ? nomeCompleto
            : (espacoIdx > 0 ? nomeCompleto.substring(0, espacoIdx) : nomeCompleto);
        const sobrenome = candidato.sobrenome?.trim()
            || (espacoIdx > 0 ? nomeCompleto.substring(espacoIdx + 1).trim() : 'Candidato');

        const payload = {
            nome: primeiroNome,
            sobrenome,
            email: candidato.email.trim(),
            cpf: cpfLimpo,
            senha: candidato.senha || 'Senha@123',
            pais: candidato.pais?.trim() || candidato.estado.trim(),
            cep: cepLimpo,
            descricao: candidato.descricao.trim(),
            dataNascimento: candidato.dataNascimento
        };

        try {
            const resposta = await fetch(this.API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (resposta.status === 201) {
                const dados = await resposta.json();
                return dados.id as number;
            }

            const erro = await resposta.json();
            throw new Error(erro.erro || 'Erro desconhecido no servidor.');
        } catch (erro) {
            console.error('Falha de comunicação com o MS-Núcleo (porta 8081):', erro);
            throw erro;
        }
    }

    async deletar(id: string): Promise<void> {
        try {
            const resposta = await fetch(`${this.API_URL}?id=${encodeURIComponent(id)}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (!resposta.ok && resposta.status !== 204) {
                const erro = await resposta.json();
                throw new Error(erro.erro || 'Erro ao deletar candidato.');
            }
        } catch (erro) {
            console.error('Falha de comunicação ao deletar candidato:', erro);
            throw erro;
        }
    }
}