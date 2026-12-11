import type { ICandidato } from '../models';
import { RegexValidator } from '../validators/RegexValidator';
import { DocumentValidator } from '../validators/DocumentValidator';
import type { ICrudService } from '../services/interfaces/ICrudService';
import { AuthApiService } from '../services/AuthApiService';

export class CadastroCandidatoController {
    private candidatoService: ICrudService<ICandidato>;
    private authService: AuthApiService;

    constructor(service: ICrudService<ICandidato>, authService: AuthApiService) {
        this.candidatoService = service;
        this.authService = authService;
    }

    iniciar() {
        const form = document.getElementById('formCandidato') as HTMLFormElement;
        if (!form) return;

        form.addEventListener('submit', async (event) => {
            event.preventDefault();

            const nome = (document.getElementById('nome') as HTMLInputElement).value.trim();
            const sobrenome = (document.getElementById('sobrenome') as HTMLInputElement).value.trim();
            const email = (document.getElementById('email') as HTMLInputElement).value.trim();
            const senha = (document.getElementById('senha') as HTMLInputElement).value;
            const cpf = (document.getElementById('cpf') as HTMLInputElement).value;
            const dataNascimento = (document.getElementById('dataNascimento') as HTMLInputElement).value;
            const pais = (document.getElementById('pais') as HTMLInputElement).value.trim();
            const estado = (document.getElementById('estado') as HTMLInputElement).value.trim();
            const cep = (document.getElementById('cep') as HTMLInputElement).value.trim();
            const descricao = (document.getElementById('descricao') as HTMLTextAreaElement).value.trim();

            if (!RegexValidator.nome(`${nome} ${sobrenome}`)) {
                return alert('Erro: Informe nome e sobrenome válidos (apenas letras).');
            }
            if (!RegexValidator.email(email)) return alert('Erro: E-mail com formato inválido.');
            if (senha.length < 6) return alert('Erro: A senha deve ter pelo menos 6 caracteres.');
            if (!DocumentValidator.cpf(cpf)) return alert('Erro: CPF inválido.');
            if (!dataNascimento) return alert('Erro: Informe a data de nascimento.');
            if (!RegexValidator.cep(cep)) return alert('Erro: O CEP deve estar no formato 00000-000.');
            if (!this.validarMaiorIdade(dataNascimento)) {
                return alert('Erro: O candidato deve ter pelo menos 18 anos.');
            }

            const novoCandidato: ICandidato = {
                id: '',
                nome,
                sobrenome,
                email,
                senha,
                cpf,
                dataNascimento,
                pais,
                estado,
                cep,
                descricao,
                competencias: []
            };

            try {
                const idGerado = await this.candidatoService.adicionar(novoCandidato);
                if (typeof idGerado !== 'number') {
                    throw new Error('Não foi possível obter o ID do candidato cadastrado.');
                }

                this.authService.salvarSessao({
                    id: String(idGerado),
                    tipo: 'candidato',
                    nome
                });

                alert('Dados salvos! Agora adicione suas competências e níveis.');
                window.location.href = `/cadastro-competencias.html?idCandidato=${idGerado}`;
            } catch (erro) {
                const mensagem = erro instanceof Error ? erro.message : 'Erro ao cadastrar candidato.';
                alert(`Erro: ${mensagem}`);
            }
        });
    }

    private validarMaiorIdade(dataNascimento: string): boolean {
        const nascimento = new Date(dataNascimento);
        const hoje = new Date();
        let idade = hoje.getFullYear() - nascimento.getFullYear();
        const mesDif = hoje.getMonth() - nascimento.getMonth();
        if (mesDif < 0 || (mesDif === 0 && hoje.getDate() < nascimento.getDate())) {
            idade--;
        }
        return idade >= 18;
    }
}