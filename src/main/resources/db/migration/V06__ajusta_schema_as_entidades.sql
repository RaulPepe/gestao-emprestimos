-- =====================================================================
-- V06 - Alinha o schema do banco com as entidades JPA
--   * equipamento.nome  -> equipamento.descricao
--   * emprestimo ganha data_emprestimo, data_devolucao (real), usuario_id
--     (funcionario/admin que liberou o emprestimo) e a data prevista de
--     devolucao passa a ser apenas DATE
--   * remove colunas antigas que nao fazem mais parte do modelo
--   * remove o papel ROLE_ALUNO (alunos nao fazem login no sistema)
-- Escrita de forma idempotente para funcionar tanto em um banco novo
-- quanto em um banco local que ja tenha recebido ajustes manuais.
-- =====================================================================

-- ---------------------------------------------------------------------
-- EQUIPAMENTO
-- ---------------------------------------------------------------------
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_name = 'equipamento' AND column_name = 'nome') THEN

        IF EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'equipamento' AND column_name = 'descricao') THEN
            UPDATE equipamento SET descricao = nome WHERE descricao IS NULL;
            ALTER TABLE equipamento DROP COLUMN nome;
        ELSE
            ALTER TABLE equipamento RENAME COLUMN nome TO descricao;
        END IF;

    END IF;
END $$;

ALTER TABLE equipamento ADD COLUMN IF NOT EXISTS descricao VARCHAR(150);
ALTER TABLE equipamento ALTER COLUMN descricao TYPE VARCHAR(150);
UPDATE equipamento SET descricao = patrimonio WHERE descricao IS NULL;
ALTER TABLE equipamento ALTER COLUMN descricao SET NOT NULL;

-- ---------------------------------------------------------------------
-- EMPRESTIMO
-- ---------------------------------------------------------------------
ALTER TABLE emprestimo ADD COLUMN IF NOT EXISTS data_emprestimo DATE;
ALTER TABLE emprestimo ADD COLUMN IF NOT EXISTS data_devolucao_prevista DATE;
ALTER TABLE emprestimo ADD COLUMN IF NOT EXISTS data_devolucao TIMESTAMP;
ALTER TABLE emprestimo ADD COLUMN IF NOT EXISTS usuario_id BIGINT;
ALTER TABLE emprestimo DROP COLUMN IF EXISTS data_aprovacao;

-- Aproveita os valores das colunas antigas antes de remove-las
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_name = 'emprestimo' AND column_name = 'data_devolucao_real') THEN
        UPDATE emprestimo SET data_devolucao = data_devolucao_real
         WHERE data_devolucao IS NULL AND data_devolucao_real IS NOT NULL;
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_name = 'emprestimo' AND column_name = 'data_retirada') THEN
        UPDATE emprestimo SET data_emprestimo = CAST(data_retirada AS DATE)
         WHERE data_emprestimo IS NULL AND data_retirada IS NOT NULL;
    END IF;
END $$;

UPDATE emprestimo SET data_emprestimo = CAST(data_solicitacao AS DATE)
 WHERE data_emprestimo IS NULL AND data_solicitacao IS NOT NULL;
ALTER TABLE emprestimo ALTER COLUMN data_emprestimo SET NOT NULL;

-- Data prevista de devolucao: somente a data (sem hora); emprestimos antigos sem
-- previsao recebem o prazo padrao de 7 dias
ALTER TABLE emprestimo ALTER COLUMN data_devolucao_prevista TYPE DATE
      USING CAST(data_devolucao_prevista AS DATE);
UPDATE emprestimo SET data_devolucao_prevista = data_emprestimo + 7
 WHERE data_devolucao_prevista IS NULL;
ALTER TABLE emprestimo ALTER COLUMN data_devolucao_prevista SET NOT NULL;

ALTER TABLE emprestimo DROP COLUMN IF EXISTS data_retirada;
ALTER TABLE emprestimo DROP COLUMN IF EXISTS data_devolucao_real;

-- Fluxo atual: o emprestimo nasce EMPRESTADO (em aberto) e termina DEVOLVIDO
ALTER TABLE emprestimo ALTER COLUMN status SET DEFAULT 'EMPRESTADO';
UPDATE emprestimo SET status = 'EMPRESTADO' WHERE status IN ('PENDENTE', 'SOLICITADO', 'APROVADO');

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE table_name = 'emprestimo' AND constraint_name = 'fk_emprestimo_usuario') THEN
        ALTER TABLE emprestimo
            ADD CONSTRAINT fk_emprestimo_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id);
    END IF;
END $$;

-- ---------------------------------------------------------------------
-- ITEM_EMPRESTIMO: indice para a busca do sub-relatorio (itens por emprestimo)
-- ---------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_item_emprestimo_emprestimo ON item_emprestimo (emprestimo_id);

-- ---------------------------------------------------------------------
-- PAPEIS: alunos nao autenticam no sistema
-- ---------------------------------------------------------------------
DELETE FROM papel p
 WHERE p.nome = 'ROLE_ALUNO'
   AND NOT EXISTS (SELECT 1 FROM usuario_papel up WHERE up.papel_id = p.id);
