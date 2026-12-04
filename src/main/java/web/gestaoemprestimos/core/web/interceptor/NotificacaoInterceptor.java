package web.gestaoemprestimos.core.web.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import web.gestaoemprestimos.core.web.notificacao.Notificacao;

/**
 * Quando uma requisicao htmx devolve uma view com uma {@link Notificacao} no
 * model, envia o evento "exibirNotificacao" no cabecalho HX-Trigger. O app.js
 * escuta esse evento e mostra o toast do SweetAlert2.
 */
@Component
public class NotificacaoInterceptor implements HandlerInterceptor {

    private static final String EVENTO = "exibirNotificacao";

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {

        if (modelAndView == null || request.getHeader("HX-Request") == null) {
            return;
        }

        Object valor = modelAndView.getModel().get(Notificacao.ATRIBUTO);
        if (valor instanceof Notificacao notificacao) {
            response.setHeader("HX-Trigger", "{\"" + EVENTO + "\":" + notificacao.toJson() + "}");
        }
    }
}
