package web.gestaoemprestimos.config;

import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Abre uma porta HTTP extra (8080 por padrao) apenas para redirecionar o
 * navegador para a porta HTTPS (server.port = 8443). Toda URL exige transporte
 * confidencial (CONFIDENTIAL), entao http://localhost:8080/qualquer-coisa vira
 * https://localhost:8443/qualquer-coisa.
 */
@Configuration
public class HttpsRedirectConfig {

    @Value("${server.port:8443}")
    private int portaHttps;

    @Value("${app.http.port:8080}")
    private int portaHttp;

    @Bean
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory() {
            @Override
            protected void postProcessContext(Context context) {
                SecurityConstraint restricao = new SecurityConstraint();
                restricao.setUserConstraint("CONFIDENTIAL");
                SecurityCollection colecao = new SecurityCollection();
                colecao.addPattern("/*");
                restricao.addCollection(colecao);
                context.addConstraint(restricao);
            }
        };
        tomcat.addAdditionalTomcatConnectors(conectorRedirecionamentoHttp());
        return tomcat;
    }

    private Connector conectorRedirecionamentoHttp() {
        Connector conector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
        conector.setScheme("http");
        conector.setPort(portaHttp);
        conector.setSecure(false);
        conector.setRedirectPort(portaHttps);
        return conector;
    }
}
