package web.gestaoemprestimos.emprestimo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import web.gestaoemprestimos.common.enums.StatusEmprestimo;
import web.gestaoemprestimos.emprestimo.dto.EmprestimoFiltro;

/** Monta a consulta de emprestimos conforme os filtros preenchidos na tela. */
public final class EmprestimoSpecs {

    private EmprestimoSpecs() {
    }

    public static Specification<Emprestimo> filtrar(EmprestimoFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();

            if (filtro.getTermo() != null && !filtro.getTermo().isBlank()) {
                String termo = "%" + filtro.getTermo().trim().toLowerCase() + "%";
                condicoes.add(cb.or(
                        cb.like(cb.lower(root.<String>get("nomeRequisitante")), termo),
                        cb.like(root.<String>get("matriculaRequisitante"), termo)));
            }

            if (filtro.getSituacao() != null) {
                LocalDate hoje = LocalDate.now();
                switch (filtro.getSituacao()) {
                    case EM_ABERTO -> condicoes.add(cb.equal(root.get("status"), StatusEmprestimo.EMPRESTADO));
                    case ATRASADO -> {
                        condicoes.add(cb.equal(root.get("status"), StatusEmprestimo.EMPRESTADO));
                        condicoes.add(cb.lessThan(root.<LocalDate>get("dataDevolucaoPrevista"), hoje));
                    }
                    case DEVOLVIDO -> condicoes.add(cb.equal(root.get("status"), StatusEmprestimo.DEVOLVIDO));
                }
            }

            if (filtro.getDataInicial() != null) {
                condicoes.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("dataEmprestimo"), filtro.getDataInicial()));
            }

            if (filtro.getDataFinal() != null) {
                condicoes.add(cb.lessThanOrEqualTo(root.<LocalDate>get("dataEmprestimo"), filtro.getDataFinal()));
            }

            return cb.and(condicoes.toArray(new Predicate[0]));
        };
    }
}
