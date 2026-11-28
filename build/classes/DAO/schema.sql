CREATE TABLE IF NOT EXISTS pessoa (
    cpf VARCHAR(14) PRIMARY KEY,
    nome VARCHAR(150) NOT NULL
);

ALTER TABLE pessoa DROP COLUMN IF EXISTS idade;

CREATE TABLE IF NOT EXISTS dispositivos (
    id_dispositivo INTEGER PRIMARY KEY,
    tipo_dispositivo VARCHAR(100) NOT NULL,
    ligado BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS historico (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    data DATE NOT NULL,
    local VARCHAR(200) NOT NULL,
    ocorrencia TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS presencial (
    cpf_pessoa VARCHAR(14) PRIMARY KEY,
    posto VARCHAR(150) NOT NULL,
    CONSTRAINT fk_presencial_pessoa
        FOREIGN KEY (cpf_pessoa)
        REFERENCES pessoa(cpf)
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS vigilancia_historico (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_historico BIGINT NOT NULL UNIQUE,
    id_dispositivo INTEGER,
    cpf_pessoa VARCHAR(14),
    CONSTRAINT fk_vh_historico
        FOREIGN KEY (id_historico)
        REFERENCES historico(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_vh_dispositivo
        FOREIGN KEY (id_dispositivo)
        REFERENCES dispositivos(id_dispositivo),
    CONSTRAINT fk_vh_presencial
        FOREIGN KEY (cpf_pessoa)
        REFERENCES presencial(cpf_pessoa),
    CONSTRAINT chk_origem_historico
        CHECK (
            (id_dispositivo IS NOT NULL AND cpf_pessoa IS NULL)
            OR
            (id_dispositivo IS NULL AND cpf_pessoa IS NOT NULL)
        )
);