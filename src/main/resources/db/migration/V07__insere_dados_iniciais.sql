-- =====================================================================
-- V07 - Dados iniciais do laboratorio (IFTM - Campus Avancado Uberaba
-- Parque Tecnologico): usuarios da equipe, categorias, equipamentos e
-- emprestimos de exemplo com varios itens (usados no relatorio PDF).
-- Senha de todos os usuarios abaixo: 123456 (hash Argon2).
-- =====================================================================

-- ---------------------------------------------------------------------
-- USUARIOS DA EQUIPE
-- ---------------------------------------------------------------------
UPDATE usuario
   SET senha = '{argon2}$argon2id$v=19$m=16384,t=2,p=1$S3sAb+GCd2yfw1Y8jzj3SA$gD3jluYygay5sW2g+CEdzxOZsMgrU2/AxL4rr5r/wFs'
 WHERE email = 'admin@email.com'
   AND senha = '{noop}123456';

INSERT INTO usuario (nome, email, senha, ativo)
VALUES ('Mariana Alves Pereira', 'funcionario@email.com',
        '{argon2}$argon2id$v=19$m=16384,t=2,p=1$L2TG+6YcMU27T64tuxKORw$rclPEeZGHqH5nyjOyg9c5td5ELiVneyZJxdeGrYt1zA',
        true)
ON CONFLICT (email) DO NOTHING;

INSERT INTO usuario_papel (usuario_id, papel_id)
SELECT u.id, p.id
  FROM usuario u, papel p
 WHERE u.email = 'funcionario@email.com'
   AND p.nome = 'ROLE_FUNCIONARIO'
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- CATEGORIAS
-- ---------------------------------------------------------------------
INSERT INTO categoria (nome, descricao) VALUES
    ('Informática', 'Notebooks e tablets para aulas práticas e projetos'),
    ('Audiovisual', 'Projetores, câmeras e equipamentos de som para apresentações'),
    ('Eletrônica e Robótica', 'Placas microcontroladoras, kits de robótica e componentes'),
    ('Redes e Telecomunicações', 'Switches, roteadores e ferramentas de cabeamento estruturado'),
    ('Instrumentos de Medição', 'Multímetros, osciloscópios e fontes de bancada')
ON CONFLICT (nome) DO NOTHING;

-- ---------------------------------------------------------------------
-- EQUIPAMENTOS
-- ---------------------------------------------------------------------
INSERT INTO equipamento (patrimonio, descricao, status, categoria_id)
SELECT v.patrimonio, v.descricao, 'DISPONIVEL', c.id
  FROM (VALUES
        ('IFTM-001', 'Notebook Dell Latitude 5440', 'Informática'),
        ('IFTM-002', 'Notebook Lenovo ThinkPad E14', 'Informática'),
        ('IFTM-003', 'Tablet Samsung Galaxy Tab S9 FE', 'Informática'),
        ('IFTM-004', 'Projetor Epson PowerLite E20', 'Audiovisual'),
        ('IFTM-005', 'Câmera Canon EOS Rebel T7', 'Audiovisual'),
        ('IFTM-006', 'Microfone sem fio Shure BLX24', 'Audiovisual'),
        ('IFTM-007', 'Kit Arduino Uno R3 com sensores', 'Eletrônica e Robótica'),
        ('IFTM-008', 'Raspberry Pi 5 8GB', 'Eletrônica e Robótica'),
        ('IFTM-009', 'Kit LEGO Education SPIKE Prime', 'Eletrônica e Robótica'),
        ('IFTM-010', 'Switch Cisco Catalyst 2960 24 portas', 'Redes e Telecomunicações'),
        ('IFTM-011', 'Roteador MikroTik hEX RB750Gr3', 'Redes e Telecomunicações'),
        ('IFTM-012', 'Testador de cabos de rede RJ45', 'Redes e Telecomunicações'),
        ('IFTM-013', 'Multímetro digital Minipa ET-1002', 'Instrumentos de Medição'),
        ('IFTM-014', 'Osciloscópio digital Rigol DS1054Z', 'Instrumentos de Medição'),
        ('IFTM-015', 'Fonte DC ajustável Minipa MPL-3305M', 'Instrumentos de Medição')
       ) AS v (patrimonio, descricao, categoria)
  JOIN categoria c ON c.nome = v.categoria
ON CONFLICT (patrimonio) DO NOTHING;

-- ---------------------------------------------------------------------
-- EMPRESTIMOS E ITENS (somente se ainda nao houver nenhum emprestimo)
-- As datas sao relativas ao dia em que a migration roda (CURRENT_DATE), para
-- que sempre existam emprestimos devolvidos, em dia e em atraso.
-- ---------------------------------------------------------------------
DO $$
DECLARE
    v_admin       BIGINT;
    v_funcionario BIGINT;
    v_emp         BIGINT;
BEGIN
    IF EXISTS (SELECT 1 FROM emprestimo) THEN
        RETURN;
    END IF;

    SELECT id INTO v_admin       FROM usuario WHERE email = 'admin@email.com';
    SELECT id INTO v_funcionario FROM usuario WHERE email = 'funcionario@email.com';

    -- 1) Devolvido
    INSERT INTO emprestimo (nome_requisitante, matricula_requisitante, data_emprestimo, data_devolucao_prevista,
                            data_solicitacao, data_devolucao, usuario_id, status, observacoes)
    VALUES ('Lucas Ferreira Santos', '20241041001', CURRENT_DATE - 29, CURRENT_DATE - 24,
            CURRENT_DATE - 29 + TIME '08:15', CURRENT_DATE - 27 + TIME '16:40',
            v_admin, 'DEVOLVIDO', 'Apresentação do projeto integrador.')
    RETURNING id INTO v_emp;
    INSERT INTO item_emprestimo (emprestimo_id, equipamento_id)
    SELECT v_emp, id FROM equipamento WHERE patrimonio IN ('IFTM-001', 'IFTM-004');

    -- 2) Devolvido
    INSERT INTO emprestimo (nome_requisitante, matricula_requisitante, data_emprestimo, data_devolucao_prevista,
                            data_solicitacao, data_devolucao, usuario_id, status, observacoes)
    VALUES ('Ana Beatriz Souza', '20241041015', CURRENT_DATE - 22, CURRENT_DATE - 17,
            CURRENT_DATE - 22 + TIME '13:30', CURRENT_DATE - 20 + TIME '17:05',
            v_funcionario, 'DEVOLVIDO', 'Prática de sistemas embarcados.')
    RETURNING id INTO v_emp;
    INSERT INTO item_emprestimo (emprestimo_id, equipamento_id)
    SELECT v_emp, id FROM equipamento WHERE patrimonio IN ('IFTM-007', 'IFTM-013');

    -- 3) Devolvido
    INSERT INTO emprestimo (nome_requisitante, matricula_requisitante, data_emprestimo, data_devolucao_prevista,
                            data_solicitacao, data_devolucao, usuario_id, status, observacoes)
    VALUES ('Gabriel Martins Oliveira', '20231042010', CURRENT_DATE - 14, CURRENT_DATE - 9,
            CURRENT_DATE - 14 + TIME '09:00', CURRENT_DATE - 12 + TIME '11:20',
            v_funcionario, 'DEVOLVIDO', 'Montagem de laboratório de redes para a disciplina de Infraestrutura.')
    RETURNING id INTO v_emp;
    INSERT INTO item_emprestimo (emprestimo_id, equipamento_id)
    SELECT v_emp, id FROM equipamento WHERE patrimonio IN ('IFTM-002', 'IFTM-010', 'IFTM-012');

    -- 4) Em aberto e ATRASADO (previsao de devolucao ja passou)
    INSERT INTO emprestimo (nome_requisitante, matricula_requisitante, data_emprestimo, data_devolucao_prevista,
                            data_solicitacao, usuario_id, status, observacoes)
    VALUES ('Juliana Rocha Mendes', '20251040007', CURRENT_DATE - 9, CURRENT_DATE - 2,
            CURRENT_DATE - 9 + TIME '10:45',
            v_funcionario, 'EMPRESTADO', 'Gravação de vídeo para o TCC.')
    RETURNING id INTO v_emp;
    INSERT INTO item_emprestimo (emprestimo_id, equipamento_id)
    SELECT v_emp, id FROM equipamento WHERE patrimonio IN ('IFTM-001', 'IFTM-005');

    -- 5) Em aberto, dentro do prazo
    INSERT INTO emprestimo (nome_requisitante, matricula_requisitante, data_emprestimo, data_devolucao_prevista,
                            data_solicitacao, usuario_id, status, observacoes)
    VALUES ('Pedro Henrique Lima', '20241043022', CURRENT_DATE - 5, CURRENT_DATE + 6,
            CURRENT_DATE - 5 + TIME '14:10',
            v_admin, 'EMPRESTADO', 'Protótipo de estação meteorológica (IoT).')
    RETURNING id INTO v_emp;
    INSERT INTO item_emprestimo (emprestimo_id, equipamento_id)
    SELECT v_emp, id FROM equipamento WHERE patrimonio IN ('IFTM-007', 'IFTM-008', 'IFTM-014');

    -- 6) Em aberto, dentro do prazo
    INSERT INTO emprestimo (nome_requisitante, matricula_requisitante, data_emprestimo, data_devolucao_prevista,
                            data_solicitacao, usuario_id, status, observacoes)
    VALUES ('Camila Duarte Ribeiro', '20231041030', CURRENT_DATE - 1, CURRENT_DATE + 10,
            CURRENT_DATE - 1 + TIME '07:50',
            v_funcionario, 'EMPRESTADO', NULL)
    RETURNING id INTO v_emp;
    INSERT INTO item_emprestimo (emprestimo_id, equipamento_id)
    SELECT v_emp, id FROM equipamento WHERE patrimonio IN ('IFTM-004');

    -- Situacao atual dos equipamentos
    UPDATE equipamento SET status = 'EMPRESTADO'
     WHERE patrimonio IN ('IFTM-001', 'IFTM-004', 'IFTM-005', 'IFTM-007', 'IFTM-008', 'IFTM-014');
    UPDATE equipamento SET status = 'MANUTENCAO'
     WHERE patrimonio = 'IFTM-006';
END $$;
