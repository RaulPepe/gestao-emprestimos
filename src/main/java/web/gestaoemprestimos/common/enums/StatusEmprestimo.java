package web.gestaoemprestimos.common.enums;

/** Situacao gravada de um emprestimo. O "atraso" e calculado pela data prevista. */
public enum StatusEmprestimo {

    EMPRESTADO("Em aberto"),
    DEVOLVIDO("Devolvido");

    private final String descricao;

    StatusEmprestimo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
