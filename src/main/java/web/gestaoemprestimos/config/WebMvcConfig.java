package web.gestaoemprestimos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxViewResolver;
import web.gestaoemprestimos.core.web.interceptor.NotificacaoInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final NotificacaoInterceptor notificacaoInterceptor;

    public WebMvcConfig(NotificacaoInterceptor notificacaoInterceptor) {
        this.notificacaoInterceptor = notificacaoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(notificacaoInterceptor);
    }

    /**
     * Resolve os nomes de view "redirect:htmx:location:/url" (HX-Location).
     * Precisa ter prioridade maior que a do ThymeleafViewResolver, que trataria
     * qualquer nome iniciado por "redirect:" como um redirect comum.
     */
    @Bean
    public HtmxViewResolver htmxViewResolver() {
        HtmxViewResolver resolver = new HtmxViewResolver();
        resolver.setOrder(Ordered.LOWEST_PRECEDENCE - 10);
        return resolver;
    }
}
