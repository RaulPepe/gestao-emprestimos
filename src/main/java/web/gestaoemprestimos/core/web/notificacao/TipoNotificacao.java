package web.gestaoemprestimos.core.web.notificacao;

/**
 * Tipos de notificacao exibidos pelo SweetAlert2. O valor de {@link #getIcone()}
 * e exatamente o nome do icone esperado pela biblioteca no navegador.
 */
public enum TipoNotificacao {

    SUCESSO("success"),
    ERRO("error"),
    AVISO("warning"),
    INFORMACAO("info");

    private final String icone;

    TipoNotificacao(String icone) {
        this.icone = icone;
    }

    public String getIcone() {
        return icone;
    }
}
