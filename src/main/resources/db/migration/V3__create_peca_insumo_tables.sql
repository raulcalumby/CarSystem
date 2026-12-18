CREATE TABLE peca_insumo (
    id                 BIGSERIAL      PRIMARY KEY,
    codigo             VARCHAR(50)    NOT NULL UNIQUE,
    nome               VARCHAR(100)   NOT NULL,
    tipo               VARCHAR(20)    NOT NULL,
    preco_unitario     NUMERIC(10, 2) NOT NULL,
    quantidade_estoque INTEGER        NOT NULL DEFAULT 0 CHECK (quantidade_estoque >= 0),
    estoque_minimo     INTEGER        NOT NULL DEFAULT 0 CHECK (estoque_minimo >= 0),
    ativo              BOOLEAN        NOT NULL DEFAULT TRUE,
    versao             BIGINT         NOT NULL DEFAULT 0,
    criado_em          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE movimentacao_estoque (
    id             BIGSERIAL    PRIMARY KEY,
    peca_insumo_id BIGINT       NOT NULL REFERENCES peca_insumo (id),
    tipo           VARCHAR(20)  NOT NULL,
    quantidade     INTEGER      NOT NULL CHECK (quantidade > 0),
    motivo         VARCHAR(255),
    criado_em      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_movimentacao_estoque_peca_insumo ON movimentacao_estoque (peca_insumo_id);
