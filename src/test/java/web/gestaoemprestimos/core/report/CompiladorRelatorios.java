package web.gestaoemprestimos.core.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;

/**
 * Utilitario de desenvolvimento: compila todos os arquivos .jrxml de
 * src/main/resources/relatorios para .jasper (mesma versao do JasperReports
 * declarada no pom.xml).
 *
 * Como usar: no VS Code, abra esta classe e clique em "Run" acima do main
 * (a pasta de trabalho deve ser a raiz do projeto). Rode novamente sempre
 * que alterar algum .jrxml.
 */
public class CompiladorRelatorios {

    private static final Path PASTA_RELATORIOS = Paths.get("src", "main", "resources", "relatorios");

    public static void main(String[] args) throws IOException, JRException {
        if (!Files.isDirectory(PASTA_RELATORIOS)) {
            throw new IllegalStateException("Pasta não encontrada: " + PASTA_RELATORIOS.toAbsolutePath()
                    + " (execute a partir da raiz do projeto)");
        }

        List<Path> fontes;
        try (Stream<Path> arquivos = Files.list(PASTA_RELATORIOS)) {
            fontes = arquivos.filter(p -> p.toString().endsWith(".jrxml")).sorted().toList();
        }

        for (Path fonte : fontes) {
            String nomeCompilado = fonte.getFileName().toString().replace(".jrxml", ".jasper");
            Path destino = fonte.resolveSibling(nomeCompilado);
            JasperCompileManager.compileReportToFile(fonte.toString(), destino.toString());
            System.out.println("Compilado: " + fonte.getFileName() + " -> " + destino.getFileName());
        }

        System.out.println(fontes.size() + " relatório(s) compilado(s).");
    }
}
