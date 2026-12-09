-- MS-NUCLEO: Candidatos, Empresas, Vagas, Recrutadores e Match

CREATE TABLE IF NOT EXISTS candidatos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    sobrenome VARCHAR(50) NOT NULL,
    data_nascimento DATE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    pais VARCHAR(50) NOT NULL,
    cep VARCHAR(20) NOT NULL,
    descricao TEXT,
    senha VARCHAR(255) NOT NULL CHECK (LENGTH(senha) >= 6)
);

CREATE TABLE IF NOT EXISTS empresas (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cnpj VARCHAR(18) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    descricao TEXT,
    pais VARCHAR(50) NOT NULL,
    cep VARCHAR(20) NOT NULL,
    senha VARCHAR(255) NOT NULL CHECK (LENGTH(senha) >= 6)
);

CREATE TABLE IF NOT EXISTS vagas (
    id BIGSERIAL PRIMARY KEY,
    id_empresa BIGINT NOT NULL REFERENCES empresas(id) ON DELETE CASCADE,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    local VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS recrutadores (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL CHECK (LENGTH(senha) >= 8),
    data_nascimento DATE NOT NULL,
    area_recrutamento VARCHAR(100),
    descricao TEXT,
    id_empresa BIGINT NOT NULL REFERENCES empresas(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS curtidas_candidatos (
    id BIGSERIAL PRIMARY KEY,
    id_candidato BIGINT NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_vaga BIGINT NOT NULL REFERENCES vagas(id) ON DELETE CASCADE,
    UNIQUE (id_candidato, id_vaga)
);

CREATE TABLE IF NOT EXISTS curtidas_empresas (
    id BIGSERIAL PRIMARY KEY,
    id_empresa BIGINT NOT NULL REFERENCES empresas(id) ON DELETE CASCADE,
    id_candidato BIGINT NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_recrutador BIGINT REFERENCES recrutadores(id) ON DELETE SET NULL,
    UNIQUE (id_empresa, id_candidato)
);

CREATE TABLE IF NOT EXISTS matches (
    id BIGSERIAL PRIMARY KEY,
    id_candidato BIGINT NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_vaga BIGINT NOT NULL REFERENCES vagas(id) ON DELETE CASCADE,
    UNIQUE (id_candidato, id_vaga)
);

-- Dados mockados iniciais
INSERT INTO candidatos (nome, sobrenome, data_nascimento, email, cpf, pais, cep, descricao, senha) VALUES
   ('Sandubinha', 'Silva', '1995-05-10', 'sandubinha@email.com', '11111111111', 'Brasil', '58000000', 'Desenvolvedor backend em busca de desafios.', 'senha123'),
   ('Maria', 'Souza', '1998-08-22', 'maria@email.com', '22222222222', 'Brasil', '58000001', 'Especialista em frontend apaixonada por design.', 'senha123'),
   ('Carlos', 'Ferreira', '1990-12-05', 'carlos@email.com', '33333333333', 'Portugal', '4000000', 'Arquiteto de software com 10 anos de experiencia.', 'senha123'),
   ('Ana', 'Beatriz', '2001-03-15', 'ana@email.com', '44444444444', 'Brasil', '58000002', 'Dev fullstack aprendendo Spring.', 'senha123'),
   ('Joao', 'Pedro', '1997-11-30', 'joao@email.com', '55555555555', 'Brasil', '58000003', 'Engenheiro de dados louco por Python.', 'senha123')
ON CONFLICT (email) DO NOTHING;

INSERT INTO empresas (nome, cnpj, email, descricao, pais, cep, senha) VALUES
  ('Pastelsoft', '11111111000111', 'recrutamento@pastelsoft.com', 'Especializada em ERPs para restaurantes.', 'Brasil', '01000000', 'senha123'),
  ('ZGHero Tech', '22222222000222', 'vagas@zghero.com', 'Empresa de inovacao tecnologica.', 'Brasil', '02000000', 'senha123'),
  ('Tech Brasil', '33333333000333', 'rh@techbr.com', 'Consultoria de TI.', 'Brasil', '03000000', 'senha123'),
  ('DevParaiba', '44444444000444', 'contato@devpb.com', 'Fabrica de software nordestina.', 'Brasil', '58000000', 'senha123'),
  ('Global Systems', '55555555000555', 'hr@globalsystems.com', 'Multinacional de desenvolvimento.', 'Estados Unidos', '10001', 'senha123')
ON CONFLICT (email) DO NOTHING;

INSERT INTO vagas (id_empresa, nome, descricao, local) VALUES
    (1, 'Desenvolvedor Backend Pleno', 'Atuar com Spring e Java.', 'Sao Paulo, SP'),
    (1, 'Desenvolvedor Frontend Junior', 'Criar telas com Angular.', 'Remoto'),
    (2, 'Engenheiro de Software', 'Atuar com Java e Spring no backend.', 'Joao Pessoa, PB'),
    (3, 'Cientista de Dados', 'Criar modelos em Python.', 'Rio de Janeiro, RJ'),
    (4, 'Dev Fullstack', 'Vaga para Vue.js e Java.', 'Remoto');

INSERT INTO recrutadores (nome, email, cpf, senha, data_nascimento, area_recrutamento, descricao, id_empresa) VALUES
    ('Ana Recruta', 'ana.recruta@mock.com', '99999999999', 'Senha@1234', '1990-06-15', 'TI', 'Especialista em recrutamento de desenvolvedores backend.', 1),
    ('Pedro Talent', 'pedro.talent@mock.com', '88888888888', 'Senha@1234', '1985-03-20', 'TI', 'Focado em talentos frontend e fullstack.', 2)
ON CONFLICT (email) DO NOTHING;

-- Exemplo inicial de curtidas e match (Sandubinha <-> Pastelsoft Vaga 1)
INSERT INTO curtidas_candidatos (id_candidato, id_vaga) VALUES (1, 1), (2, 2)
ON CONFLICT (id_candidato, id_vaga) DO NOTHING;

INSERT INTO curtidas_empresas (id_empresa, id_candidato, id_recrutador) VALUES
    (1, 1, NULL),
    (2, 2, NULL)
ON CONFLICT (id_empresa, id_candidato) DO NOTHING;

INSERT INTO matches (id_candidato, id_vaga) VALUES (1, 1)
ON CONFLICT (id_candidato, id_vaga) DO NOTHING;

