CREATE TABLE emprestimo (
    id BIGSERIAL PRIMARY KEY,
    data_solicitacao TIMESTAMP NOT NULL,
    data_retirada TIMESTAMP,
    data_devolucao_prevista TIMESTAMP NOT NULL,
    data_devolucao_real TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    observacoes TEXT
);

CREATE TABLE item_emprestimo (
    id BIGSERIAL PRIMARY KEY,
    emprestimo_id BIGINT NOT NULL,
    equipamento_id BIGINT NOT NULL,
    estado_conservacao VARCHAR(100),
    CONSTRAINT fk_item_emprestimo FOREIGN KEY (emprestimo_id) REFERENCES emprestimo(id),
    CONSTRAINT fk_item_equipamento FOREIGN KEY (equipamento_id) REFERENCES equipamento(id)
);
