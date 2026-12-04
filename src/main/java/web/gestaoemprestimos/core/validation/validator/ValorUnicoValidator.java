package web.gestaoemprestimos.core.validation.validator;

import org.springframework.context.ApplicationContext;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import web.gestaoemprestimos.core.validation.ValorUnico;
import web.gestaoemprestimos.core.validation.VerificadorValorUnico;
import web.gestaoemprestimos.core.validation.util.ReflexaoUtil;

public class ValorUnicoValidator implements ConstraintValidator<ValorUnico, Object> {

    private final ApplicationContext applicationContext;

    private String atributo;
    private String mensagem;
    private VerificadorValorUnico verificador;

    public ValorUnicoValidator(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void initialize(ValorUnico anotacao) {
        this.atributo = anotacao.atributo();
        this.mensagem = anotacao.message();
        this.verificador = applicationContext.getBean(anotacao.verificador());
    }

    @Override
    public boolean isValid(Object objetoRaiz, ConstraintValidatorContext contexto) {
        if (objetoRaiz == null) {
            return true;
        }

        Object valor = ReflexaoUtil.lerAtributo(objetoRaiz, atributo);
        if (valor == null || (valor instanceof String texto && texto.isBlank())) {
            return true;
        }

        boolean unico = verificador.isUnico(valor, objetoRaiz);
        if (!unico) {
            contexto.disableDefaultConstraintViolation();
            contexto.buildConstraintViolationWithTemplate(mensagem)
                    .addPropertyNode(atributo)
                    .addConstraintViolation();
        }
        return unico;
    }
}
