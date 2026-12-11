<p align="center">
  <img src="docs/banner-linketinder.jpeg" alt="Linketinder — Spring Boot Microservices" width="100%" />
</p>

<h1 align="center">Linketinder — Arquitetura de Microsserviços</h1>

<p align="center">
  Plataforma de recrutamento orientada a <strong>match</strong> entre candidatos e empresas, com <strong>anonimato garantido até o interesse mútuo</strong>, estruturada em dois microsserviços Spring Boot independentes, bancos PostgreSQL isolados e frontend SPA em TypeScript.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.0.10-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Spring_Data_JPA-Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white" alt="JPA / Hibernate" />
  <img src="https://img.shields.io/badge/Gradle-Build-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/Groovy-4.0.22-4298B8?style=for-the-badge&logo=apachegroovy&logoColor=white" alt="Groovy" />
  <img src="https://img.shields.io/badge/Spock-BDD_Tests-2E7D32?style=for-the-badge&logo=spock&logoColor=white" alt="Spock Framework" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database_per_Service-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/TypeScript-Strict-3178C6?style=for-the-badge&logo=typescript&logoColor=white" alt="TypeScript" />
  <img src="https://img.shields.io/badge/Vite-Frontend-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite" />
  <img src="https://img.shields.io/badge/Chart.js-Dashboard-FF6384?style=for-the-badge&logo=chartdotjs&logoColor=white" alt="Chart.js" />
</p>

---

## Arquitetura do Projeto

O sistema segue o padrão **Database per Service**: cada microsserviço é dono exclusivo de seu banco de dados e de suas regras de domínio. O `ms-nucleo` se comunica com o `ms-competencias` via HTTP síncrono (`RestClient`) para enriquecer candidatos e vagas e manter a consistência nos vínculos.

<p align="center">
  <img src="docs/arquitetura.svg" alt="Arquitetura de Microsserviços do Linketinder" width="100%" />
</p>

---

## Fluxo Completo do Sistema

O diagrama abaixo descreve a jornada completa ponta a ponta: cadastro de candidato em duas etapas com níveis de proficiência, publicação de vaga com sincronização de competências, visualização anônima no dashboard e revelação de identidade após o **Match mútuo**.

<p align="center">
  <img src="docs/fluxo.svg" alt="Fluxo Completo do Linketinder" width="100%" />
</p>
---

## Estrutura do Monorepo

```text
linketinder-spring/
├── docs/
│   └── banner-linketinder.jpg      # Banner de capa do repositório
├── database/
│   ├── nucleo_init.sql             # Schema e carga inicial do ms-nucleo
│   └── competencias_init.sql       # Schema e carga inicial do ms-competencias
├── ms-nucleo/                      # Microsserviço Core (porta 8081)
├── ms-competencias/                # Microsserviço de Competências e Níveis (porta 8082)
├── frontend/                       # SPA TypeScript + Vite + Chart.js (porta 5173)
├── .sdkmanrc                       # Versão padrão de Java/Groovy do projeto
├── .gitignore
└── README.md
```

---

## Regras de Negócio e Diferenciais

* **Princípio do Anonimato:** DTOs imutáveis com Java `record` impedem vazamento de dados pessoais (nome, sobrenome, CPF, e-mail, CNPJ ou senha) antes do match mútuo.
* **Isolamento e Resiliência:** Cada serviço gerencia seu próprio banco PostgreSQL; o `ms-nucleo` enriquece listagens via `RestClient` com tratamento de falha gracioso caso o `ms-competencias` esteja indisponível.
* **Níveis de Proficiência:** Vínculos de candidatos a competências armazenam e exibem o nível (`BASICO`, `MEDIO`, `AVANCADO`), mantendo compatibilidade com o gráfico consolidado de competências no dashboard da empresa.
* **Frontend Modular (SOLID / MVC):** Serviços HTTP desacoplados por interfaces (`ICrudService`, `IAuthService`), validação com regex e algoritmos de CPF/CNPJ e configuração centralizada de endpoints em `src/config/api.ts`.

---

## Endpoints REST

### `ms-nucleo` (`http://localhost:8081`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/login` | Autentica candidato ou empresa |
| `GET` / `POST` | `/api/candidatos` | Lista candidatos anônimos enriquecidos / Cadastra candidato |
| `PUT` / `DELETE` | `/api/candidatos/{id}` | Atualiza ou remove candidato (remove vínculos no `ms-competencias`) |
| `GET` / `POST` | `/api/empresas` | Lista empresas confidenciais / Cadastra empresa |
| `PUT` / `DELETE` | `/api/empresas/{id}` | Atualiza ou remove empresa |
| `GET` / `POST` | `/api/vagas` | Lista vagas com competências / Publica vaga integrando `ms-competencias` |
| `GET` / `PUT` / `DELETE` | `/api/vagas/{id}` | Consulta, atualiza ou remove vaga |
| `GET` / `POST` / `DELETE` | `/api/recrutadores` | Gerencia recrutadores vinculados à empresa (`?idEmpresa=`) |
| `POST` | `/api/curtidas` | Registra curtida (candidato → vaga ou empresa/recrutador → candidato) e verifica match |
| `GET` | `/api/matches?tipo=&id=` | Lista matches confirmados revelando identidade e contato |

### `ms-competencias` (`http://localhost:8082`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` / `POST` | `/api/competencias` | Lista catálogo ordenado / Cadastra nova competência |
| `GET` / `PUT` / `DELETE` | `/api/competencias/{id}` | Consulta, atualiza ou remove competência |
| `POST` / `GET` / `DELETE` | `/api/competencias/candidatos/{id}` | Vincula (com nível), lista ou remove competências do candidato |
| `GET` | `/api/competencias/candidatos` | Mapa agrupado por candidato (consumido pelo `ms-nucleo`) |
| `POST` / `GET` / `DELETE` | `/api/competencias/vagas/{id}` | Vincula, lista ou remove competências exigidas pela vaga |
| `GET` | `/api/competencias/vagas` | Mapa agrupado por vaga (consumido pelo `ms-nucleo`) |

---

## Como Executar Localmente

### Pré-requisitos

* **Java 17** (gerenciável via `.sdkmanrc` com `sdk env`)
* **PostgreSQL** em execução na porta `5432`
* **Node.js 20+** (testado com Node 24; veja `frontend/.nvmrc`)

### 1. Criar e popular os bancos PostgreSQL

```bash
psql -h localhost -U postgres -c "CREATE DATABASE linketinder_competencias;"
psql -h localhost -U postgres -c "CREATE DATABASE linketinder_nucleo;"

psql -h localhost -U postgres -d linketinder_competencias -f database/competencias_init.sql
psql -h localhost -U postgres -d linketinder_nucleo -f database/nucleo_init.sql
```

### 2. Subir o `ms-competencias` (Terminal 1 — porta `8082`)

```bash
cd ms-competencias
DB_USER=postgres DB_PASSWORD=sua_senha ./gradlew bootRun
```

### 3. Subir o `ms-nucleo` (Terminal 2 — porta `8081`)

```bash
cd ms-nucleo
DB_USER=postgres DB_PASSWORD=sua_senha ./gradlew bootRun
```

### 4. Subir o Frontend (Terminal 3 — porta `5173`)

```bash
cd frontend
nvm use
npm install
npm run dev
```

Acesse `http://localhost:5173` no navegador.

---

## Testes Automatizados (Spock BDD)

```bash
# Testes unitários do MS-Competências
cd ms-competencias && ./gradlew test

# Testes unitários do MS-Núcleo
cd ms-nucleo && ./gradlew test
```

## Credenciais de Teste (Carga Inicial)

| Perfil | E-mail | Senha |
| :--- | :--- | :--- |
| **Empresa (Pastelsoft)** | `recrutamento@pastelsoft.com` | `senha123` |
| **Candidato (Sandubinha)** | `sandubinha@email.com` | `senha123` |

---

## Autor

**Michel Lavanere Sampaio**  
[![GitHub](https://img.shields.io/badge/GitHub-devlavanere-181717?style=flat-square&logo=github)](https://github.com/devlavanere)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Michel_Sampaio-0A66C2?style=flat-square&logo=linkedin)](https://www.linkedin.com/in/michel-sampaio/)