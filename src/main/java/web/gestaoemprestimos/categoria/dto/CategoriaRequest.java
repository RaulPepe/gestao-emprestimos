package web.gestaoemprestimos.categoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import web.gestaoemprestimos.categoria.NomeCategoriaUnicoVerificador;
import web.gestaoemprestimos.core.validation.ValorUnico;

/** Dados do formulario de cadastro/edicao de categoria. */
@Getter
@Setter
@NoArgsConstructor
@ValorUnico(atributo = "nome", verificador = NomeCategoriaUnicoVerificador.class,
            message = "Já existe uma categoria com este nome")
public class CategoriaRequest {

    /** Preenchido apenas na edicao (usado para nao comparar o nome com o proprio registro). */
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
    private String nome;

    @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
    private String descricao;
}
