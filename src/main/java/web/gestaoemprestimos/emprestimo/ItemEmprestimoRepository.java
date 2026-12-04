package web.gestaoemprestimos.emprestimo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemEmprestimoRepository extends JpaRepository<ItemEmprestimo, Long> {

    boolean existsByEquipamentoId(Long equipamentoId);
}
