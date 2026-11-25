CREATE TABLE equipamento (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    patrimonio VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'DISPONIVEL',
    categoria_id BIGINT NOT NULL,
    CONSTRAINT fk_equipamento_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);
