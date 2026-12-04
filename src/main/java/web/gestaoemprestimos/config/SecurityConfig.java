package web.gestaoemprestimos.config;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    private static final String PAGINA_APOS_LOGIN = "/emprestimos";

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(configurer -> configurer
                // Recursos publicos
                .requestMatchers("/favicon.ico", "/css/**", "/js/**", "/images/**",
                        "/", "/index.html", "/login", "/login-error", "/error", "/error/**")
                .permitAll()
                // Somente administradores: cadastros de apoio e usuarios
                .requestMatchers("/categorias/**", "/equipamentos/**", "/usuarios/**").hasRole("ADMIN")
                // Equipe do laboratorio (administradores e funcionarios)
                .requestMatchers("/emprestimos/**", "/relatorios/**").hasAnyRole("ADMIN", "FUNCIONARIO")
                .anyRequest().authenticated())
            .formLogin(form -> form
                    .loginPage("/login")
                    .successHandler(successHandler())
                    .failureForwardUrl("/login-error")
                    .permitAll())
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessHandler((request, response, authentication) ->
                            redirecionar(request, response, "/login?logout"))
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID"))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
            .csrf(csrf -> csrf.csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()));

        return http.build();
    }

    /**
     * Depois do login volta para a pagina que o usuario tentou abrir ou, se nao
     * houver nenhuma, para a lista de emprestimos. Em requisicoes htmx usa
     * HX-Redirect para recarregar a pagina inteira (o menu muda conforme o papel).
     */
    private AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            RequestCache requestCache = new HttpSessionRequestCache();
            SavedRequest pedidoSalvo = requestCache.getRequest(request, response);
            String destino = PAGINA_APOS_LOGIN;
            if (pedidoSalvo != null) {
                destino = pedidoSalvo.getRedirectUrl();
                requestCache.removeRequest(request, response);
            }
            redirecionar(request, response, destino);
        };
    }

    private static void redirecionar(HttpServletRequest request, HttpServletResponse response, String url)
            throws IOException {
        if ("true".equals(request.getHeader("HX-Request"))) {
            response.setHeader("HX-Redirect", url);
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            response.sendRedirect(url);
        }
    }

    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery(
                "SELECT email, senha, ativo FROM usuario WHERE LOWER(email) = LOWER(?)");
        manager.setAuthoritiesByUsernameQuery(
                "SELECT u.email, p.nome FROM usuario u "
                + "INNER JOIN usuario_papel up ON u.id = up.usuario_id "
                + "INNER JOIN papel p ON p.id = up.papel_id "
                + "WHERE LOWER(u.email) = LOWER(?)");
        return manager;
    }

    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {
        // Novas senhas sao gravadas com Argon2; {noop} fica aceito apenas para
        // senhas antigas de desenvolvimento.
        String idEncoder = "argon2";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8());
        encoders.put("noop", NoOpPasswordEncoder.getInstance());
        return new DelegatingPasswordEncoder(idEncoder, encoders);
    }
}

/**
 * Mantem a protecao BREACH do token CSRF e devolve o token em um cabecalho de
 * toda resposta, para o app.js reenvia-lo nas requisicoes htmx.
 */
final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> csrfToken) {
        this.xor.handle(request, response, csrfToken);
        // O atributo da requisicao guarda o token ja mascarado (XOR), que e o
        // formato aceito por resolveCsrfTokenValue.
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (token != null) {
            response.setHeader(token.getHeaderName(), token.getToken());
        }
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        return this.xor.resolveCsrfTokenValue(request, csrfToken);
    }
}
