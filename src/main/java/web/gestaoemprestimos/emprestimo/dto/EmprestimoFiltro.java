package web.gestaoemprestimos.emprestimo.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Parametros da pesquisa de emprestimos (vindos da query string). */
@Getter
@Setter
@NoArgsConstructor
public class EmprestimoFiltro {

    /** Parte do nome do aluno ou da matricula. */
    private String termo;

    private SituacaoEmprestimo situacao;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataInicial;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataFinal;
}
