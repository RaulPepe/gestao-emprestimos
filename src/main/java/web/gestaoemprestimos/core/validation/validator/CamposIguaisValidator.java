package web.gestaoemprestimos.core.validation.validator;

import java.util.Objects;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import web.gestaoemprestimos.core.validation.CamposIguais;
import web.gestaoemprestimos.core.validation.util.ReflexaoUtil;

public class CamposIguaisValidator implements ConstraintValidator<CamposIguais, Object> {

    private String campo;
    private String campoConfirmacao;
    private String mensagem;

    @Override
    public void initialize(CamposIguais anotacao) {
        this.campo = anotacao.campo();
        this.campoConfirmacao = anotacao.campoConfirmacao();
        this.mensagem = anotacao.message();
    }

    @Override
    public boolean isValid(Object objetoRaiz, ConstraintValidatorContext contexto) {
        if (objetoRaiz == null) {
            return true;
        }

        Object valor = ReflexaoUtil.lerAtributo(objetoRaiz, campo);
        Object confirmacao = ReflexaoUtil.lerAtributo(objetoRaiz, campoConfirmacao);

        boolean iguais = Objects.equals(valor, confirmacao);
        if (!iguais) {
            contexto.disableDefaultConstraintViolation();
            contexto.buildConstraintViolationWithTemplate(mensagem)
                    .addPropertyNode(campoConfirmacao)
                    .addConstraintViolation();
        }
        return iguais;
    }
}
