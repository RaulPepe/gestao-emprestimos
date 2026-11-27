package web.gestaoemprestimos.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RelatoriosController {

    private static final Logger log = LoggerFactory.getLogger(RelatoriosController.class);

    private final RelatoriosService relatorioService;

    public RelatoriosController(RelatoriosService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/relatorios/emprestimos")
    public ResponseEntity<byte[]> gerarRelatorioEmprestimos() {
        log.debug("Gerando relatório geral de empréstimos");

        byte[] relatorio = relatorioService.gerarRelatorioEmprestimos();

        log.debug("Retornando o relatório geral de empréstimos");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=RelatorioEmprestimos.pdf")
                .body(relatorio);
    }
}