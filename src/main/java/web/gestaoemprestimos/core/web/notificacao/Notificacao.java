package web.gestaoemprestimos.core.web.notificacao;

import java.io.Serializable;

/**
 * Mensagem curta (toast) exibida ao usuario apos uma acao.
 * <p>
 * Os controllers colocam uma instancia no model (ou como flash attribute) com a
 * chave {@link #ATRIBUTO}. Em requisicoes htmx o {@code NotificacaoInterceptor}
 * envia a notificacao no cabecalho HX-Trigger; em carregamentos completos de
 * pagina o layout padrao a exibe diretamente.
 */
public class Notificacao implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nome do atributo usado no model e nos flash attributes. */
    public static final String ATRIBUTO = "notificacao";

    private static final int DURACAO_PADRAO = 4000;

    private final String mensagem;
    private final TipoNotificacao tipo;
    private final int duracao;

    public Notificacao(String mensagem, TipoNotificacao tipo, int duracao) {
        this.mensagem = mensagem;
        this.tipo = tipo;
        this.duracao = duracao;
    }

    public static Notificacao sucesso(String mensagem) {
        return new Notificacao(mensagem, TipoNotificacao.SUCESSO, DURACAO_PADRAO);
    }

    public static Notificacao erro(String mensagem) {
        return new Notificacao(mensagem, TipoNotificacao.ERRO, 6000);
    }

    public static Notificacao aviso(String mensagem) {
        return new Notificacao(mensagem, TipoNotificacao.AVISO, 5000);
    }

    public static Notificacao informacao(String mensagem) {
        return new Notificacao(mensagem, TipoNotificacao.INFORMACAO, DURACAO_PADRAO);
    }

    public String getMensagem() {
        return mensagem;
    }

    public String getIcone() {
        return tipo.getIcone();
    }

    public int getDuracao() {
        return duracao;
    }

    /**
     * Gera o JSON da notificacao usando apenas caracteres ASCII (acentos viram
     * \\uXXXX), pois o valor vai em um cabecalho HTTP.
     */
    public String toJson() {
        return "{\"mensagem\":\"" + escaparJson(mensagem) + "\","
                + "\"icone\":\"" + tipo.getIcone() + "\","
                + "\"duracao\":" + duracao + "}";
    }

    private static String escaparJson(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length() + 16);
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20 || c > 0x7E) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return tipo + ": " + mensagem;
    }
}
