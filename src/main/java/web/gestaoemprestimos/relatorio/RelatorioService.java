package web.gestaoemprestimos.relatorio;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import web.gestaoemprestimos.core.report.JaspersoftUtil;

@Slf4j
@Service
public class RelatorioService {

    private final JaspersoftUtil jaspersoftUtil;

    public RelatorioService(JaspersoftUtil jaspersoftUtil) {
        this.jaspersoftUtil = jaspersoftUtil;
    }

    /**
     * Relatorio de todos os emprestimos (emprestimos.jasper) com o sub-relatorio
     * de itens de cada emprestimo (itens_emprestimo.jasper) - relacao 1:N.
     */
    public byte[] gerarRelatorioEmprestimos() {
        log.debug("Gerando o relatório de empréstimos com sub-relatório de itens");
        return jaspersoftUtil.gerarRelatorio("relatorios/emprestimos.jasper");
    }
}
