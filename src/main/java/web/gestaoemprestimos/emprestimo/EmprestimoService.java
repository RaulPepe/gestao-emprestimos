package web.gestaoemprestimos.emprestimo;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.gestaoemprestimos.common.enums.StatusEmprestimo;
import web.gestaoemprestimos.common.exception.EntidadeNaoEncontradaException;
import web.gestaoemprestimos.emprestimo.dto.EmprestimoRequest;
import web.gestaoemprestimos.equipamento.Equipamento;
import web.gestaoemprestimos.equipamento.EquipamentoRepository;
import web.gestaoemprestimos.usuario.Usuario;
import web.gestaoemprestimos.usuario.UsuarioRepository; // Supondo que você já tenha criado na Etapa 6 ou faremos agora

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final UsuarioRepository usuarioRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             EquipamentoRepository equipamentoRepository,
                             UsuarioRepository usuarioRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Page<Emprestimo> buscarTodos(Pageable pageable) {
        return emprestimoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Empréstimo não encontrado."));
    }

    @Transactional
    public Emprestimo solicitarEmprestimo(EmprestimoRequest request) {
        Usuario solicitante = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado."));

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(solicitante);
        emprestimo.setDataSolicitacao(LocalDateTime.now());
        emprestimo.setStatus(StatusEmprestimo.SOLICITADO);

        for (Long equipId : request.getEquipamentosIds()) {
            Equipamento equip = equipamentoRepository.findById(equipId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Equipamento ID " + equipId + " não encontrado."));
            
            ItemEmprestimo item = new ItemEmprestimo();
            item.setEquipamento(equip);
            emprestimo.adicionarItem(item);
        }

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public void aprovarEmprestimo(Long id) {
        Emprestimo emprestimo = buscarPorId(id);
        if (emprestimo.getStatus() != StatusEmprestimo.SOLICITADO) {
            throw new IllegalStateException("Apenas empréstimos SOLICITADOS podem ser aprovados.");
        }
        emprestimo.setStatus(StatusEmprestimo.APROVADO);
        emprestimo.setDataAprovacao(LocalDateTime.now());
        // Aqui você poderia alterar o status do Equipamento para INDISPONIVEL, se desejar
        emprestimoRepository.save(emprestimo);
    }
    
    @Transactional
    public void registrarRetirada(Long id) {
        Emprestimo emprestimo = buscarPorId(id);
        if (emprestimo.getStatus() != StatusEmprestimo.APROVADO) {
            throw new IllegalStateException("Apenas empréstimos APROVADOS podem ser retirados.");
        }
        emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);
        emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public void registrarDevolucao(Long id) {
        Emprestimo emprestimo = buscarPorId(id);
        if (emprestimo.getStatus() != StatusEmprestimo.EMPRESTADO) {
            throw new IllegalStateException("Apenas empréstimos ativos (EMPRESTADO) podem ser devolvidos.");
        }
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDataDevolucao(LocalDateTime.now());
        // Aqui você voltaria o status do Equipamento para DISPONIVEL
        emprestimoRepository.save(emprestimo);
    }
}