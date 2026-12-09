
-- MS-COMPETENCIAS: Banco isolado de competencias

CREATE TABLE IF NOT EXISTS competencias (
        id BIGSERIAL PRIMARY KEY,
        nome VARCHAR(50) UNIQUE NOT NULL
    );

-- Sem FK fisica para candidatos (banco isolado no MS-Nucleo)
CREATE TABLE IF NOT EXISTS candidato_competencia (
        id BIGSERIAL PRIMARY KEY,
        id_candidato BIGINT NOT NULL,
        id_competencia BIGINT NOT NULL REFERENCES competencias(id) ON DELETE CASCADE,
        nivel VARCHAR(20) NOT NULL DEFAULT 'MEDIO'
        CHECK (nivel IN ('BASICO', 'MEDIO', 'AVANCADO')),
        UNIQUE (id_candidato, id_competencia)
    );

-- Sem FK fisica para vagas (banco isolado no MS-Nucleo)
CREATE TABLE IF NOT EXISTS vaga_competencia (
        id BIGSERIAL PRIMARY KEY,
        id_vaga BIGINT NOT NULL,
        id_competencia BIGINT NOT NULL REFERENCES competencias(id) ON DELETE CASCADE,
        UNIQUE (id_vaga, id_competencia)
    );

-- Dados iniciais (alinhados aos IDs do linketinder_nucleo)
INSERT INTO competencias (nome) VALUES
        ('Python'), ('Java'), ('Groovy'), ('Angular'), ('Vue.js'), ('TypeScript')
    ON CONFLICT (nome) DO NOTHING;

INSERT INTO candidato_competencia (id_candidato, id_competencia, nivel) VALUES
        (1, 2, 'AVANCADO'), (1, 3, 'MEDIO'),
        (2, 4, 'AVANCADO'), (2, 5, 'MEDIO'), (2, 6, 'AVANCADO'),
        (3, 1, 'MEDIO'),    (3, 2, 'AVANCADO'), (3, 3, 'AVANCADO'),
        (4, 3, 'BASICO'),   (4, 6, 'MEDIO'),
        (5, 1, 'AVANCADO')
    ON CONFLICT (id_candidato, id_competencia) DO NOTHING;

INSERT INTO vaga_competencia (id_vaga, id_competencia) VALUES
       (1, 2),
       (2, 4), (2, 6),
       (3, 3),
       (4, 1),
       (5, 2), (5, 5)
    ON CONFLICT (id_vaga, id_competencia) DO NOTHING;