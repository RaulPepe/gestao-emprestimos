package web.gestaoemprestimos.emprestimo.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dados do formulario de novo emprestimo. As anotacoes cuidam do formato de
 * cada campo; as regras que dependem do banco ou de mais de um campo (prazo,
 * disponibilidade, atraso do aluno) ficam no EmprestimoService.
 */
@Getter
@Setter
@NoArgsConstructor
public class EmprestimoRequest {

    public static final int MAXIMO_EQUIPAMENTOS = 5;

    @NotBlank(message = "O nome do aluno é obrigatório")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
    @Pattern(regexp = "^[\\p{L} .'-]*$", message = "O nome deve conter apenas letras")
    private String nomeRequisitante;

    @NotBlank(message = "A matrícula é obrigatória")
    @Pattern(regexp = "^\\d{5,20}$", message = "A matrícula deve ter apenas números (de 5 a 20 dígitos)")
    private String matriculaRequisitante;

    @NotNull(message = "Informe a data do empréstimo")
    @PastOrPresent(message = "A data do empréstimo não pode estar no futuro")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataEmprestimo;

    @NotNull(message = "Informe a data prevista de devolução")
    @FutureOrPresent(message = "A devolução prevista não pode estar no passado")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataDevolucaoPrevista;

    @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres")
    private String observacoes;

    @NotEmpty(message = "Selecione pelo menos um equipamento")
    @Size(max = MAXIMO_EQUIPAMENTOS, message = "Um empréstimo pode ter no máximo " + MAXIMO_EQUIPAMENTOS + " equipamentos")
    private List<Long> equipamentosIds = new ArrayList<>();
}
