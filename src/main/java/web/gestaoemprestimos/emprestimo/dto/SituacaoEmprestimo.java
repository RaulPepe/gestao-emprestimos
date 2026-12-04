package web.gestaoemprestimos.emprestimo.dto;

/** Opcoes do filtro de situacao na pesquisa de emprestimos. */
public enum SituacaoEmprestimo {

    EM_ABERTO("Em aberto"),
    ATRASADO("Atrasados"),
    DEVOLVIDO("Devolvidos");

    private final String descricao;

    SituacaoEmprestimo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
