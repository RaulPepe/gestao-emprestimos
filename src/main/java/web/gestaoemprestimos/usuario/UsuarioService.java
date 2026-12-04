package web.gestaoemprestimos.usuario;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.usuario.dto.UsuarioRequest;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    /** Apenas a equipe do laboratorio acessa o sistema; alunos nao possuem login. */
    private static final List<String> PAPEIS_PERMITIDOS = List.of(Papel.ADMIN, Papel.FUNCIONARIO);

    private final UsuarioRepository usuarioRepository;
    private final PapelRepository papelRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PapelRepository papelRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.papelRepository = papelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<Usuario> listar(Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }

    public List<Papel> listarPapeisPermitidos() {
        return papelRepository.findByNomeInOrderByNomeAsc(PAPEIS_PERMITIDOS);
    }

    @Transactional
    public Usuario salvar(UsuarioRequest request) {
        Papel papel = papelRepository.findById(request.getPapelId())
                .filter(p -> PAPEIS_PERMITIDOS.contains(p.getNome()))
                .orElseThrow(() -> new RegraNegocioException("Perfil de acesso inválido."));

        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome().trim());
        usuario.setUsername(request.getEmail().trim().toLowerCase());
        usuario.setSenha(passwordEncoder.encode(request.getSenha()));
        usuario.setAtivo(true);
        usuario.getPapeis().add(papel);
        return usuarioRepository.save(usuario);
    }
}
