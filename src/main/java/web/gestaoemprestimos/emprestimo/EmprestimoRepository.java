package web.gestaoemprestimos.emprestimo;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import web.gestaoemprestimos.common.enums.StatusEmprestimo;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long>,
                                              JpaSpecificationExecutor<Emprestimo> {

    long countByStatus(StatusEmprestimo status);

    long countByStatusAndDataDevolucaoPrevistaBefore(StatusEmprestimo status, LocalDate data);

    /** Emprestimo em aberto e vencido de um aluno (usado para bloquear novos emprestimos). */
    Optional<Emprestimo> findFirstByMatriculaRequisitanteAndStatusAndDataDevolucaoPrevistaBeforeOrderByDataDevolucaoPrevistaAsc(
            String matricula, StatusEmprestimo status, LocalDate data);
}
