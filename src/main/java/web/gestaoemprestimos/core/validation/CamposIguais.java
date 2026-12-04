package web.gestaoemprestimos.core.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import web.gestaoemprestimos.core.validation.validator.CamposIguaisValidator;

/**
 * Validacao de classe que exige que dois atributos tenham o mesmo valor (ex.:
 * senha e confirmacao de senha). O erro fica associado ao {@link #campoConfirmacao()}.
 */
@Documented
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CamposIguaisValidator.class)
public @interface CamposIguais {

    String campo();

    String campoConfirmacao();

    String message() default "Os valores informados não conferem";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
