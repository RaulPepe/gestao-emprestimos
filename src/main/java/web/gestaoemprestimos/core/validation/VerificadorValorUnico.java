package web.gestaoemprestimos.core.validation;

/**
 * Servico (bean do Spring) que consulta o banco para dizer se um valor ainda nao
 * foi usado. Cada atributo unico do sistema tem a sua implementacao.
 */
public interface VerificadorValorUnico {

    /**
     * @param valor       valor digitado pelo usuario
     * @param objetoRaiz  DTO inteiro que esta sendo validado (permite ignorar o
     *                    proprio registro em uma edicao, por exemplo)
     * @return true se o valor pode ser usado
     */
    boolean isUnico(Object valor, Object objetoRaiz);
}
