package web.gestaoemprestimos.equipamento;

import org.springframework.data.jpa.repository.JpaRepository;
import web.gestaoemprestimos.common.enums.StatusEquipamento;

import java.util.List;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    List<Equipamento> findByStatus(StatusEquipamento status);

}