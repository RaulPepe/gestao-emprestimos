package web.gestaoemprestimos.config;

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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(configurer -> configurer
                .requestMatchers("/login", "/login-error", "/favicon.ico", "/css/**", "/js/**", "/images/**", "/img/**", "/layout/**", "/components/**", "/", "/index.html")
                .permitAll()
                .requestMatchers("/usuarios/**", "/categorias/**", "/equipamentos/**").hasRole("ADMIN")
                .requestMatchers("/emprestimos/**", "/relatorios/**").hasAnyRole("ADMIN", "ALUNO", "FUNCIONARIO")
                .anyRequest().authenticated())
            .formLogin(form -> form
                    .loginPage("/login")
                    .defaultSuccessUrl("/emprestimos")
                    .successHandler(successHandler())
                    .failureForwardUrl("/login-error")
                    .permitAll())
            .logout(logout -> logout.logoutUrl("/logout")
                    .logoutSuccessHandler((request, response, authentication) -> {
                        if ("true".equals(request.getHeader("HX-Request"))) {
                            response.addHeader("HX-Redirect", "/login?logout");
                            response.setStatus(HttpServletResponse.SC_OK);
                        } else {
                            response.sendRedirect("/login?logout");
                        }
                    }).invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
            .csrf((csrf) -> csrf.csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()));

        return http.build();
    }

    private AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            RequestCache requestCache = new HttpSessionRequestCache();
            requestCache.removeRequest(request, response);

            String targetUrl = "/emprestimos";
            if ("true".equals(request.getHeader("HX-Request"))) {
                String hxLocationPayload = String.format("{\"path\":\"%s\", \"target\":\"#main\", \"select\":\"#main\", \"swap\":\"outerHTML\"}", targetUrl);
                response.addHeader("HX-Location", hxLocationPayload);
                response.addHeader("HX-Trigger", "atualizarAuth");
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.sendRedirect(targetUrl);
            }
        };
    }

    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery("SELECT email, senha, ativo FROM usuario WHERE email = ?");
        manager.setAuthoritiesByUsernameQuery(
                "SELECT u.email, p.nome FROM usuario u " +
                "INNER JOIN usuario_papel up ON u.id = up.usuario_id " +
                "INNER JOIN papel p ON p.id = up.papel_id " +
                "WHERE u.email = ?");
        return manager;
    }

    @SuppressWarnings("deprecation")
    @Bean
    public PasswordEncoder passwordEncoder() {
        String idEncoder = "argon2";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8());
        encoders.put("bcrypt", new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder());
        encoders.put("noop", NoOpPasswordEncoder.getInstance());
        return new DelegatingPasswordEncoder(idEncoder, encoders);
    }
}

final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {
    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> csrfToken) {
        this.xor.handle(request, response, csrfToken);
        CsrfToken token = csrfToken.get();
        if (token != null) {
            response.setHeader(token.getHeaderName(), token.getToken());
        }
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        return this.xor.resolveCsrfTokenValue(request, csrfToken);
    }
}