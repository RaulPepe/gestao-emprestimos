CREATE TABLE papel (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE usuario_papel (
    usuario_id BIGINT NOT NULL,
    papel_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, papel_id),
    CONSTRAINT fk_usuario_papel_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_usuario_papel_papel FOREIGN KEY (papel_id) REFERENCES papel(id)
);

INSERT INTO papel (nome) VALUES ('ROLE_ADMIN'), ('ROLE_FUNCIONARIO'), ('ROLE_ALUNO');

-- Administrador padrão (senha: 123456)
INSERT INTO usuario (nome, email, senha, ativo) VALUES ('Administrador Geral', 'admin@email.com', '{noop}123456', true);
INSERT INTO usuario_papel (usuario_id, papel_id) VALUES (1, 1);
