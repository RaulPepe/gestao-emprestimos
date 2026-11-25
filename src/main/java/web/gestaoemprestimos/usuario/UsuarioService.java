package web.gestaoemprestimos.usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PapelRepository papelRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PapelRepository papelRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.papelRepository = papelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registrarUsuario(Usuario usuario, String papelNome) {
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        usuario.setAtivo(true);

        Papel papel = papelRepository.findByNome(papelNome)
            .orElseThrow(() -> new RuntimeException("Papel não encontrado no banco de dados: " + papelNome));

        usuario.getPapeis().clear();
        usuario.getPapeis().add(papel);

        usuarioRepository.save(usuario);
    }

    @Transactional
    public void registrarFuncionario(Usuario usuario) {
        registrarUsuario(usuario, "ROLE_FUNCIONARIO");
    }
}
