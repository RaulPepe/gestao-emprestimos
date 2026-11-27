package web.gestaoemprestimos.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import web.gestaoemprestimos.core.report.JaspersoftUtil;

@Service
public class RelatoriosService {

    private static final Logger log = LoggerFactory.getLogger(RelatoriosService.class);

    private final JaspersoftUtil jaspersoftUtil;

    public RelatoriosService(JaspersoftUtil jaspersoftUtil) {
        this.jaspersoftUtil = jaspersoftUtil;
    }

    public byte[] gerarRelatorioEmprestimos() {
        log.debug("Chamando JaspersoftUtil para gerar relatório de empréstimos");
        return jaspersoftUtil.gerarRelatorio("relatorios/emprestimos.jasper");
    }
}