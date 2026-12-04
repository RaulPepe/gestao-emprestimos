package web.gestaoemprestimos.categoria.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Parametros da pesquisa de categorias (vindos da query string). */
@Getter
@Setter
@NoArgsConstructor
public class CategoriaFiltro {

    private String nome;
}
