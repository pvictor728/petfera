CREATE TABLE animal (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    classe             VARCHAR(10)  NOT NULL,
    nome               VARCHAR(80)  NOT NULL,
    especie            VARCHAR(80)  NOT NULL,
    nome_cientifico    VARCHAR(80)  NOT NULL,
    sexo               VARCHAR(12)  NOT NULL CHECK (sexo IN ('FEMEA', 'MACHO', 'INDEFINIDO')),
    nutricao           VARCHAR(12)  NOT NULL
        CHECK (nutricao IN ('CARNIVORO', 'HERBIVORO', 'INSETIVORO', 'ONIVORO')),
    risco_extincao     VARCHAR(2)   NOT NULL
        CHECK (risco_extincao IN ('NE', 'DD', 'LC', 'NT', 'VU', 'EN', 'CR', 'EW')),
    perigoso           BOOLEAN      NOT NULL,
    veterinario_id     BIGINT       NOT NULL REFERENCES veterinario (id),
    tratador_id        BIGINT       NOT NULL REFERENCES tratador (id),

    origem             VARCHAR(10)  NOT NULL,
    pedigree           BOOLEAN,
    regiao             VARCHAR(80),
    permissao_ibama    BOOLEAN,
    licenca_transporte BOOLEAN,

    temperatura        VARCHAR(60),
    umidade            VARCHAR(60),
    muda               VARCHAR(60),
    respiracao         VARCHAR(60),
    voa                BOOLEAN,
    cor                VARCHAR(60),
    tipo               VARCHAR(60),
    pelagem            VARCHAR(60),
    deslocamento       VARCHAR(60),
    locomocao          VARCHAR(60),
    periodo_muda       VARCHAR(60),

    -- Cada origem e cada classe preenche só os próprios campos.
    CONSTRAINT origem_completa CHECK (CASE origem
        WHEN 'DOMESTICO' THEN num_nulls(pedigree) = 0
            AND num_nonnulls(regiao, permissao_ibama, licenca_transporte) = 0
        WHEN 'EXOTICO' THEN num_nulls(regiao) = 0
            AND num_nonnulls(pedigree, permissao_ibama, licenca_transporte) = 0
        WHEN 'NATIVO' THEN permissao_ibama IS TRUE AND num_nulls(licenca_transporte) = 0
            AND num_nonnulls(pedigree, regiao) = 0
        ELSE FALSE
    END),
    CONSTRAINT classe_completa CHECK (CASE classe
        WHEN 'ANFIBIO' THEN num_nulls(temperatura, umidade, muda, respiracao) = 0
            AND num_nonnulls(voa, cor, tipo, pelagem, deslocamento, locomocao, periodo_muda) = 0
        WHEN 'AVE' THEN num_nulls(voa, cor, tipo) = 0
            AND num_nonnulls(temperatura, umidade, muda, respiracao, pelagem, deslocamento,
                locomocao, periodo_muda) = 0
        WHEN 'MAMIFERO' THEN num_nulls(pelagem, deslocamento) = 0
            AND num_nonnulls(temperatura, umidade, muda, respiracao, voa, cor, tipo,
                locomocao, periodo_muda) = 0
        WHEN 'REPTIL' THEN num_nulls(locomocao, periodo_muda) = 0
            AND num_nonnulls(temperatura, umidade, muda, respiracao, voa, cor, tipo,
                pelagem, deslocamento) = 0
        ELSE FALSE
    END)
);

CREATE INDEX idx_animal_veterinario ON animal (veterinario_id);
CREATE INDEX idx_animal_tratador ON animal (tratador_id);
