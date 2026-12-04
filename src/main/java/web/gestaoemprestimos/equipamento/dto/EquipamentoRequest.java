package web.gestaoemprestimos.equipamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import web.gestaoemprestimos.common.enums.StatusEquipamento;
import web.gestaoemprestimos.core.validation.ValorUnico;
import web.gestaoemprestimos.equipamento.PatrimonioUnicoVerificador;

/** Dados do formulario de cadastro/edicao de equipamento. */
@Getter
@Setter
@NoArgsConstructor
@ValorUnico(atributo = "patrimonio", verificador = PatrimonioUnicoVerificador.class,
            message = "Já existe um equipamento com este número de patrimônio")
public class EquipamentoRequest {

    /** Preenchido apenas na edicao. */
    private Long id;

    @NotBlank(message = "O patrimônio é obrigatório")
    @Size(max = 50, message = "O patrimônio deve ter no máximo 50 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9-]*$", message = "Use apenas letras, números e hífen (ex.: IFTM-016)")
    private String patrimonio;

    @NotBlank(message = "A descrição é obrigatória")
    @Size(min = 3, max = 150, message = "A descrição deve ter entre 3 e 150 caracteres")
    private String descricao;

    @NotNull(message = "Selecione a categoria")
    private Long categoriaId;

    /** Usado apenas na edicao; no cadastro o equipamento sempre nasce DISPONIVEL. */
    private StatusEquipamento status;
}
