import type { ICompetenciaNivel, NivelCompetencia } from '../models';
import { CompetenciaApiService } from '../services/CompetenciaApiService';
import { AuthApiService } from '../services/AuthApiService';

export class CadastroCompetenciasController {
    private competenciaService: CompetenciaApiService;
    private authService: AuthApiService;
    private selecionadas: ICompetenciaNivel[] = [];
    private idCandidato = 0;

    constructor(competenciaService: CompetenciaApiService, authService: AuthApiService) {
        this.competenciaService = competenciaService;
        this.authService = authService;
    }

    async iniciar() {
        const params = new URLSearchParams(window.location.search);
        const paramId = Number(params.get('idCandidato'));
        const sessao = this.authService.getCurrentUser();

        this.idCandidato = paramId > 0 ? paramId : (sessao?.tipo === 'candidato' ? Number(sessao.id) : 0);

        if (!this.idCandidato || Number.isNaN(this.idCandidato)) {
            alert('Identificação do candidato não encontrada. Faça cadastro ou login.');
            window.location.href = '/cadastro-candidato.html';
            return;
        }

        await Promise.all([
            this.carregarSugestoes(),
            this.carregarCompetenciasAtuais()
        ]);
        this.configurarEventos();
    }

    private async carregarCompetenciasAtuais() {
        try {
            const atuais = await this.competenciaService.listarDoCandidato(this.idCandidato);
            if (atuais.length > 0) {
                this.selecionadas = [...atuais];
                this.renderizarLista();
            }
        } catch (erro) {
            console.error('Erro ao carregar competências atuais do candidato:', erro);
        }
    }

    private async carregarSugestoes() {
        const container = document.getElementById('competencias-sugeridas');
        const datalist = document.getElementById('datalistCompetencias');
        if (!container) return;

        try {
            const existentes = await this.competenciaService.listar();
            if (datalist) {
                datalist.innerHTML = existentes.map(c => `<option value="${c.nome}"></option>`).join('');
            }

            if (existentes.length === 0) {
                container.innerHTML = '<span style="color: #666; font-size: 13px;">Nenhuma competência cadastrada ainda. Digite abaixo.</span>';
                return;
            }

            container.innerHTML = existentes.map(comp => `
                <button type="button" class="tag-sugestao" data-nome="${comp.nome}"
                    style="background: #e9ecef; border: 1px solid #ccc; padding: 4px 10px; border-radius: 12px; cursor: pointer;">
                    + ${comp.nome}
                </button>
            `).join('');

            container.querySelectorAll<HTMLButtonElement>('.tag-sugestao').forEach(btn => {
                btn.addEventListener('click', () => {
                    const inputNome = document.getElementById('nomeCompetencia') as HTMLInputElement;
                    inputNome.value = btn.dataset.nome || '';
                    inputNome.focus();
                });
            });
        } catch (erro) {
            console.error('Erro ao carregar competências:', erro);
            container.innerHTML = '<span style="color: #dc3545; font-size: 13px;">Não foi possível conectar ao MS-Competências (porta 8082).</span>';
        }
    }

    private configurarEventos() {
        const form = document.getElementById('formAdicionarCompetencia') as HTMLFormElement;
        const btnSalvar = document.getElementById('btnSalvarCompetencias') as HTMLButtonElement;

        form?.addEventListener('submit', (event) => {
            event.preventDefault();
            const inputNome = document.getElementById('nomeCompetencia') as HTMLInputElement;
            const selectNivel = document.getElementById('nivelCompetencia') as HTMLSelectElement;

            const nome = inputNome.value.trim();
            const nivel = selectNivel.value as NivelCompetencia;

            if (!nome) return;

            const idxExistente = this.selecionadas.findIndex(
                c => c.nome.toLowerCase() === nome.toLowerCase()
            );

            if (idxExistente >= 0) {
                this.selecionadas[idxExistente] = { nome, nivel };
            } else {
                this.selecionadas.push({ nome, nivel });
            }

            inputNome.value = '';
            inputNome.focus();
            this.renderizarLista();
        });

        btnSalvar?.addEventListener('click', async () => {
            if (this.selecionadas.length === 0) {
                return alert('Adicione pelo menos uma competência antes de salvar.');
            }

            try {
                await this.competenciaService.vincularAoCandidato(this.idCandidato, this.selecionadas);
                alert('Competências salvas com sucesso!');
                window.location.href = '/vagas.html';
            } catch (erro) {
                const mensagem = erro instanceof Error ? erro.message : 'Erro ao salvar competências.';
                alert(`Erro: ${mensagem}`);
            }
        });
    }

    private renderizarLista() {
        const ul = document.getElementById('listaCompetenciasSelecionadas');
        if (!ul) return;

        if (this.selecionadas.length === 0) {
            ul.innerHTML = '<li style="color: #666; font-size: 14px;">Nenhuma competência adicionada ainda.</li>';
            return;
        }

        const rotuloNivel: Record<NivelCompetencia, string> = {
            BASICO: 'Básico',
            MEDIO: 'Médio',
            AVANCADO: 'Avançado'
        };

        ul.innerHTML = this.selecionadas.map((item, idx) => `
            <li style="display: flex; justify-content: space-between; align-items: center; background: #f8f9fa; padding: 8px 12px; margin-bottom: 6px; border-radius: 6px;">
                <span><strong>${item.nome}</strong> — ${rotuloNivel[item.nivel]}</span>
                <button type="button" class="btn-delete btn-remover-comp" data-idx="${idx}">Remover</button>
            </li>
        `).join('');

        ul.querySelectorAll<HTMLButtonElement>('.btn-remover-comp').forEach(btn => {
            btn.addEventListener('click', () => {
                const idx = Number(btn.dataset.idx);
                this.selecionadas.splice(idx, 1);
                this.renderizarLista();
            });
        });
    }
}