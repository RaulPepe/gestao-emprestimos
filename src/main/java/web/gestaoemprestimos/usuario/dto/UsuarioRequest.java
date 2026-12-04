package web.gestaoemprestimos.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import web.gestaoemprestimos.core.validation.CamposIguais;
import web.gestaoemprestimos.core.validation.ValorUnico;
import web.gestaoemprestimos.usuario.EmailUnicoVerificador;

/** Dados do formulario de cadastro de usuario (feito apenas pelo administrador). */
@Getter
@Setter
@NoArgsConstructor
@ValorUnico(atributo = "email", verificador = EmailUnicoVerificador.class,
            message = "Já existe um usuário cadastrado com este e-mail")
@CamposIguais(campo = "senha", campoConfirmacao = "confirmacaoSenha",
              message = "A confirmação não confere com a senha")
public class UsuarioRequest {

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
    private String nome;

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Informe um e-mail válido")
    @Size(max = 100, message = "O e-mail deve ter no máximo 100 caracteres")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 6, max = 64, message = "A senha deve ter entre 6 e 64 caracteres")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).*$", message = "A senha deve conter letras e números")
    private String senha;

    @NotBlank(message = "Confirme a senha")
    private String confirmacaoSenha;

    @NotNull(message = "Selecione o perfil de acesso")
    private Long papelId;
}
