package web.gestaoemprestimos.core.report;

import net.sf.jasperreports.engine.*;
import java.io.InputStream;
import java.sql.Connection;
import java.util.Map;

public class JaspersoftUtil {

    public static byte[] gerarPdf(String caminhoRelatorio, Map<String, Object> parametros, Connection conexao) throws Exception {
        InputStream stream = JaspersoftUtil.class.getResourceAsStream(caminhoRelatorio);
        JasperPrint jasperPrint = JasperFillManager.fillReport(stream, parametros, conexao);
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }
    
}
