package web.gestaoemprestimos.equipamento;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import web.gestaoemprestimos.equipamento.dto.EquipamentoFiltro;

/** Monta a consulta de equipamentos conforme os filtros preenchidos na tela. */
public final class EquipamentoSpecs {

    private EquipamentoSpecs() {
    }

    public static Specification<Equipamento> filtrar(EquipamentoFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();

            if (filtro.getTermo() != null && !filtro.getTermo().isBlank()) {
                String termo = "%" + filtro.getTermo().trim().toLowerCase() + "%";
                condicoes.add(cb.or(
                        cb.like(cb.lower(root.<String>get("patrimonio")), termo),
                        cb.like(cb.lower(root.<String>get("descricao")), termo)));
            }

            if (filtro.getCategoriaId() != null) {
                condicoes.add(cb.equal(root.get("categoria").get("id"), filtro.getCategoriaId()));
            }

            if (filtro.getStatus() != null) {
                condicoes.add(cb.equal(root.get("status"), filtro.getStatus()));
            }

            return cb.and(condicoes.toArray(new Predicate[0]));
        };
    }
}
