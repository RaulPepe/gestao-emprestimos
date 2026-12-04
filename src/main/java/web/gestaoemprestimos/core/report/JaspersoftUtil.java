package web.gestaoemprestimos.core.report;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;

/**
 * Gera relatorios PDF a partir dos arquivos .jasper que ficam em
 * src/main/resources/relatorios. O parametro SUBREPORT_DIR e preenchido
 * automaticamente com a pasta do relatorio, para localizar os sub-relatorios.
 * <p>
 * Quando a aplicacao roda a partir das pastas do projeto (VS Code), os .jrxml da
 * pasta sao compilados automaticamente se o .jasper correspondente nao existir
 * ou estiver mais antigo que o .jrxml.
 */
@Component
public class JaspersoftUtil {

    private static final Logger log = LoggerFactory.getLogger(JaspersoftUtil.class);

    private final DataSource dataSource;

    public JaspersoftUtil(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public byte[] gerarRelatorio(String arquivoJasper) {
        return gerarRelatorio(arquivoJasper, null);
    }

    public byte[] gerarRelatorio(String arquivoJasper, Map<String, Object> parametros) {
        compilarSeNecessario(arquivoJasper);

        try (Connection conexao = dataSource.getConnection()) {
            ClassPathResource cpr = new ClassPathResource(arquivoJasper);
            if (!cpr.exists()) {
                throw new IllegalStateException("Arquivo de relatório não encontrado no classpath: " + arquivoJasper);
            }
            try (InputStream arquivo = cpr.getInputStream()) {
                String urlRelatorio = cpr.getURL().toString();
                String diretorioRelatorios = urlRelatorio.substring(0, urlRelatorio.lastIndexOf("/") + 1);

                Map<String, Object> parametrosRelatorio = parametros == null ? new HashMap<>() : new HashMap<>(parametros);
                parametrosRelatorio.put("SUBREPORT_DIR", diretorioRelatorios);
                log.debug("Gerando {} (SUBREPORT_DIR = {})", arquivoJasper, diretorioRelatorios);

                JasperPrint jasperPrint = JasperFillManager.fillReport(arquivo, parametrosRelatorio, conexao);
                return JasperExportManager.exportReportToPdf(jasperPrint);
            }
        } catch (JRException | IOException | SQLException e) {
            log.error("Erro na geração do relatório PDF ({}): {}", arquivoJasper, e.getMessage(), e);
            throw new RuntimeException("Não foi possível gerar o relatório.", e);
        }
    }

    /**
     * Compila todos os .jrxml da pasta do relatorio (principal e sub-relatorios)
     * que ainda nao tenham .jasper ou cujo .jrxml tenha sido alterado depois.
     * So funciona quando os recursos estao em uma pasta (nao dentro de um .jar).
     */
    private void compilarSeNecessario(String arquivoJasper) {
        ClassPathResource fonte = new ClassPathResource(arquivoJasper.replace(".jasper", ".jrxml"));
        try {
            if (!fonte.exists() || !"file".equals(fonte.getURL().getProtocol())) {
                return;
            }
            File pasta = fonte.getFile().getParentFile();
            File[] arquivosJrxml = pasta.listFiles((dir, nome) -> nome.endsWith(".jrxml"));
            if (arquivosJrxml == null) {
                return;
            }
            for (File jrxml : arquivosJrxml) {
                File jasper = new File(pasta, jrxml.getName().replace(".jrxml", ".jasper"));
                if (!jasper.exists() || jasper.lastModified() < jrxml.lastModified()) {
                    log.info("Compilando {} -> {}", jrxml.getName(), jasper.getAbsolutePath());
                    JasperCompileManager.compileReportToFile(jrxml.getAbsolutePath(), jasper.getAbsolutePath());
                }
            }
        } catch (IOException | JRException e) {
            log.error("Erro ao compilar os relatórios .jrxml: {}", e.getMessage(), e);
            throw new RuntimeException("Não foi possível compilar o relatório.", e);
        }
    }
}
