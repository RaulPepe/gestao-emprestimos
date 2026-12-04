package web.gestaoemprestimos.common.exception;

/**
 * Violacao de uma regra de negocio (ex.: devolver um emprestimo ja devolvido,
 * excluir uma categoria que ainda possui equipamentos). A mensagem e exibida
 * ao usuario como notificacao.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
