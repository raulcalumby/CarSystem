CREATE TABLE servico (
    id                     BIGSERIAL      PRIMARY KEY,
    nome                   VARCHAR(100)   NOT NULL UNIQUE,
    descricao              VARCHAR(255),
    preco                  NUMERIC(10, 2) NOT NULL,
    tempo_estimado_minutos INTEGER        NOT NULL,
    ativo                  BOOLEAN        NOT NULL DEFAULT TRUE,
    criado_em              TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);
