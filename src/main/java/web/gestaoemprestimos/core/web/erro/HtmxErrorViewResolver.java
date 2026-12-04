package web.gestaoemprestimos.core.web.erro;

import java.util.Map;

import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.servlet.error.DefaultErrorViewResolver;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Escolhe a pagina de erro (templates/error/403.html, 404.html, 500.html ou
 * templates/error.html). Quando o erro acontece numa requisicao htmx, devolve
 * so o fragmento "conteudo" para ser trocado dentro do #main.
 */
@Component
public class HtmxErrorViewResolver extends DefaultErrorViewResolver {

    public HtmxErrorViewResolver(ApplicationContext applicationContext, WebProperties webProperties) {
        super(applicationContext, webProperties.getResources());
    }

    @Override
    public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status, Map<String, Object> model) {
        ModelAndView modelAndView = super.resolveErrorView(request, status, model);

        if (request.getHeader("HX-Request") == null) {
            return modelAndView;
        }

        if (modelAndView != null) {
            modelAndView.setViewName(modelAndView.getViewName() + " :: conteudo");
            return modelAndView;
        }
        return new ModelAndView("error :: conteudo", model, status);
    }
}
