package web.gestaoemprestimos.equipamento;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import web.gestaoemprestimos.common.enums.StatusEquipamento;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long>,
                                               JpaSpecificationExecutor<Equipamento> {

    List<Equipamento> findByStatusOrderByCategoriaNomeAscDescricaoAsc(StatusEquipamento status);

    long countByCategoriaId(Long categoriaId);

    boolean existsByPatrimonioIgnoreCase(String patrimonio);

    boolean existsByPatrimonioIgnoreCaseAndIdNot(String patrimonio, Long id);
}
