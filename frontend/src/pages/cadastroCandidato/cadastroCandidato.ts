import './cadastro-candidato.css';

import { CandidatoApiService } from '../../services/CandidatoApiService';
import { AuthApiService } from '../../services/AuthApiService';
import { CadastroCandidatoController } from '../../controllers/CadastroCandidatoController';

const servicoApi = new CandidatoApiService();
const authService = new AuthApiService();

const controller = new CadastroCandidatoController(servicoApi, authService);
controller.iniciar();