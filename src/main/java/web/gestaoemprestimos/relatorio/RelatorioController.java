package web.gestaoemprestimos.relatorio;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    /** Abre o PDF no navegador (o usuario pode salvar ou imprimir a partir dele). */
    @GetMapping("/emprestimos")
    public ResponseEntity<byte[]> emprestimos() {
        byte[] pdf = relatorioService.gerarRelatorioEmprestimos();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=RelatorioEmprestimos.pdf")
                .body(pdf);
    }
}
