package web.gestaoemprestimos.common.enums;

/** Situacao de um equipamento no laboratorio. */
public enum StatusEquipamento {

    DISPONIVEL("Disponível"),
    EMPRESTADO("Emprestado"),
    MANUTENCAO("Em manutenção"),
    INATIVO("Inativo");

    private final String descricao;

    StatusEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
