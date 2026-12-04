package web.gestaoemprestimos.emprestimo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;

import web.gestaoemprestimos.common.Formatos;
import web.gestaoemprestimos.common.enums.StatusEmprestimo;
import web.gestaoemprestimos.common.enums.StatusEquipamento;
import web.gestaoemprestimos.common.exception.EntidadeNaoEncontradaException;
import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.emprestimo.dto.EmprestimoFiltro;
import web.gestaoemprestimos.emprestimo.dto.EmprestimoRequest;
import web.gestaoemprestimos.emprestimo.dto.ResumoEmprestimos;
import web.gestaoemprestimos.equipamento.Equipamento;
import web.gestaoemprestimos.equipamento.EquipamentoRepository;
import web.gestaoemprestimos.usuario.Usuario;
import web.gestaoemprestimos.usuario.UsuarioRepository;

/**
 * Regras de negocio dos emprestimos:
 * <ol>
 * <li>todo emprestimo tem de 1 a 5 equipamentos, todos DISPONIVEIS no momento do registro;</li>
 * <li>a devolucao prevista nao pode ser anterior a data do emprestimo e o prazo maximo e de
 *     {@value #PRAZO_MAXIMO_DIAS} dias;</li>
 * <li>um aluno com emprestimo em atraso nao pode retirar novos equipamentos;</li>
 * <li>ao registrar, os equipamentos passam a EMPRESTADO e o usuario logado fica como responsavel;</li>
 * <li>ao devolver, o emprestimo passa a DEVOLVIDO, a data/hora da devolucao e registrada e os
 *     equipamentos voltam a DISPONIVEL;</li>
 * <li>um emprestimo ja devolvido nao pode ser devolvido novamente.</li>
 * </ol>
 */
@Service
@Transactional(readOnly = true)
public class EmprestimoService {

    public static final int PRAZO_MAXIMO_DIAS = 30;
    public static final int PRAZO_PADRAO_DIAS = 7;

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

    // ------------------------------------------------------------- Consultas

    public Page<Emprestimo> pesquisar(EmprestimoFiltro filtro, Pageable pageable) {
        return emprestimoRepository.findAll(EmprestimoSpecs.filtrar(filtro), pageable);
    }

    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Empréstimo não encontrado"));
    }

    public ResumoEmprestimos resumo() {
        long emAberto = emprestimoRepository.countByStatus(StatusEmprestimo.EMPRESTADO);
        long atrasados = emprestimoRepository.countByStatusAndDataDevolucaoPrevistaBefore(
                StatusEmprestimo.EMPRESTADO, LocalDate.now());
        long devolvidos = emprestimoRepository.countByStatus(StatusEmprestimo.DEVOLVIDO);
        long disponiveis = equipamentoRepository
                .findByStatusOrderByCategoriaNomeAscDescricaoAsc(StatusEquipamento.DISPONIVEL).size();
        return new ResumoEmprestimos(emAberto, atrasados, devolvidos, disponiveis);
    }

    /** Formulario em branco com as datas sugeridas (hoje e hoje + prazo padrao). */
    public EmprestimoRequest novoFormulario() {
        EmprestimoRequest request = new EmprestimoRequest();
        request.setDataEmprestimo(LocalDate.now());
        request.setDataDevolucaoPrevista(LocalDate.now().plusDays(PRAZO_PADRAO_DIAS));
        return request;
    }

    // ------------------------------------------------------------ Validacao

    /**
     * Regras que dependem de mais de um campo ou do banco de dados. Os erros sao
     * adicionados ao mesmo BindingResult das anotacoes, para aparecerem ao lado
     * de cada campo do formulario.
     */
    public void validarRegras(EmprestimoRequest request, Errors erros) {
        LocalDate inicio = request.getDataEmprestimo();
        LocalDate previsao = request.getDataDevolucaoPrevista();

        if (inicio != null && previsao != null && !erros.hasFieldErrors("dataDevolucaoPrevista")) {
            if (previsao.isBefore(inicio)) {
                erros.rejectValue("dataDevolucaoPrevista", "prazo.invalido",
                        "A devolução prevista não pode ser anterior à data do empréstimo");
            } else if (ChronoUnit.DAYS.between(inicio, previsao) > PRAZO_MAXIMO_DIAS) {
                erros.rejectValue("dataDevolucaoPrevista", "prazo.maximo",
                        "O prazo máximo de um empréstimo é de " + PRAZO_MAXIMO_DIAS + " dias");
            }
        }

        String matricula = request.getMatriculaRequisitante();
        if (matricula != null && !erros.hasFieldErrors("matriculaRequisitante")) {
            buscarAtrasoDoAluno(matricula.trim()).ifPresent(atrasado -> erros.rejectValue("matriculaRequisitante",
                    "aluno.atrasado", "Este aluno possui o empréstimo nº " + atrasado.getId()
                            + " em atraso desde " + atrasado.getDataDevolucaoPrevista().format(Formatos.DATA)
                            + ". Registre a devolução antes de um novo empréstimo."));
        }

        List<Long> ids = request.getEquipamentosIds();
        if (ids != null && !ids.isEmpty() && !erros.hasFieldErrors("equipamentosIds")) {
            for (Equipamento equipamento : equipamentoRepository.findAllById(ids)) {
                if (equipamento.getStatus() != StatusEquipamento.DISPONIVEL) {
                    erros.rejectValue("equipamentosIds", "equipamento.indisponivel",
                            "O equipamento " + equipamento.getPatrimonio() + " não está mais disponível ("
                                    + equipamento.getStatus().getDescricao() + ")");
                }
            }
        }
    }

    private Optional<Emprestimo> buscarAtrasoDoAluno(String matricula) {
        return emprestimoRepository
                .findFirstByMatriculaRequisitanteAndStatusAndDataDevolucaoPrevistaBeforeOrderByDataDevolucaoPrevistaAsc(
                        matricula, StatusEmprestimo.EMPRESTADO, LocalDate.now());
    }

    // ------------------------------------------------------------- Operacoes

    /**
     * Registra o emprestimo. As regras sao conferidas de novo aqui porque outro
     * funcionario pode ter emprestado o mesmo equipamento enquanto o formulario
     * estava aberto.
     */
    @Transactional
    public Emprestimo registrar(EmprestimoRequest request, String emailResponsavel) {
        List<Long> ids = List.copyOf(new LinkedHashSet<>(request.getEquipamentosIds()));
        List<Equipamento> equipamentos = equipamentoRepository.findAllById(ids);
        if (equipamentos.size() != ids.size()) {
            throw new RegraNegocioException("Um dos equipamentos selecionados não existe mais.");
        }
        for (Equipamento equipamento : equipamentos) {
            if (equipamento.getStatus() != StatusEquipamento.DISPONIVEL) {
                throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                        + " não está mais disponível.");
            }
        }
        if (buscarAtrasoDoAluno(request.getMatriculaRequisitante().trim()).isPresent()) {
            throw new RegraNegocioException("O aluno possui empréstimo em atraso.");
        }

        Usuario responsavel = usuarioRepository.findByUsernameIgnoreCase(emailResponsavel)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário logado não encontrado"));

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setNomeRequisitante(request.getNomeRequisitante().trim());
        emprestimo.setMatriculaRequisitante(request.getMatriculaRequisitante().trim());
        emprestimo.setDataEmprestimo(request.getDataEmprestimo());
        emprestimo.setDataDevolucaoPrevista(request.getDataDevolucaoPrevista());
        emprestimo.setDataSolicitacao(LocalDateTime.now());
        emprestimo.setUsuario(responsavel);
        emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);
        String observacoes = request.getObservacoes();
        emprestimo.setObservacoes(observacoes == null || observacoes.isBlank() ? null : observacoes.trim());

        for (Equipamento equipamento : equipamentos) {
            equipamento.setStatus(StatusEquipamento.EMPRESTADO);
            ItemEmprestimo item = new ItemEmprestimo();
            item.setEquipamento(equipamento);
            emprestimo.adicionarItem(item);
        }

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo registrarDevolucao(Long id) {
        Emprestimo emprestimo = buscarPorId(id);
        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RegraNegocioException("O empréstimo nº " + id + " já foi devolvido.");
        }

        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDataDevolucao(LocalDateTime.now());
        for (ItemEmprestimo item : emprestimo.getItens()) {
            Equipamento equipamento = item.getEquipamento();
            // Equipamento colocado em manutencao/inativo durante o emprestimo nao volta a ficar disponivel
            if (equipamento.getStatus() == StatusEquipamento.EMPRESTADO) {
                equipamento.setStatus(StatusEquipamento.DISPONIVEL);
            }
        }
        return emprestimoRepository.save(emprestimo);
    }
}
