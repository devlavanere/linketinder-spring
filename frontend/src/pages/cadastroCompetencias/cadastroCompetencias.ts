import '../cadastroCandidato/cadastro-candidato.css';

import { CompetenciaApiService } from '../../services/CompetenciaApiService';
import { AuthApiService } from '../../services/AuthApiService';
import { CadastroCompetenciasController } from '../../controllers/CadastroCompetenciasController';

const competenciaApi = new CompetenciaApiService();
const authService = new AuthApiService();

const controller = new CadastroCompetenciasController(competenciaApi, authService);
controller.iniciar();
