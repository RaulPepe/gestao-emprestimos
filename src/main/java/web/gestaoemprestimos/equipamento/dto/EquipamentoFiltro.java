package web.gestaoemprestimos.equipamento.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import web.gestaoemprestimos.common.enums.StatusEquipamento;

/** Parametros da pesquisa de equipamentos (vindos da query string). */
@Getter
@Setter
@NoArgsConstructor
public class EquipamentoFiltro {

    /** Parte do patrimonio ou da descricao. */
    private String termo;

    private Long categoriaId;

    private StatusEquipamento status;
}
