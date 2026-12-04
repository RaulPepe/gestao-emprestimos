package web.gestaoemprestimos.usuario;

import org.springframework.stereotype.Component;

import web.gestaoemprestimos.core.validation.VerificadorValorUnico;

/** O e-mail e o login do usuario: nao pode haver dois usuarios com o mesmo e-mail. */
@Component
public class EmailUnicoVerificador implements VerificadorValorUnico {

    private final UsuarioRepository usuarioRepository;

    public EmailUnicoVerificador(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public boolean isUnico(Object valor, Object objetoRaiz) {
        return !usuarioRepository.existsByUsernameIgnoreCase(valor.toString().trim());
    }
}
