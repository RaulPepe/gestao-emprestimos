package web.gestaoemprestimos.core.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import web.gestaoemprestimos.core.validation.validator.ValorUnicoValidator;

/**
 * Validacao de classe que garante que o valor de um atributo ainda nao existe
 * no banco (patrimonio, e-mail, nome de categoria...). A consulta e delegada ao
 * bean informado em {@link #verificador()}. Valores nulos ou em branco sao
 * aceitos: a obrigatoriedade fica com {@code @NotBlank}/{@code @NotNull}.
 *
 * <pre>
 * &#64;ValorUnico(atributo = "patrimonio", verificador = PatrimonioUnicoVerificador.class,
 *             message = "Ja existe um equipamento com este patrimonio")
 * public class EquipamentoRequest { ... }
 * </pre>
 */
@Documented
@Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValorUnicoValidator.class)
@Repeatable(ValorUnico.Lista.class)
public @interface ValorUnico {

    /** Nome do atributo do DTO que sera verificado. */
    String atributo();

    /** Bean que faz a consulta de unicidade. */
    Class<? extends VerificadorValorUnico> verificador();

    String message() default "Este valor já está cadastrado";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    @Documented
    @Target({ ElementType.TYPE, ElementType.ANNOTATION_TYPE })
    @Retention(RetentionPolicy.RUNTIME)
    @interface Lista {
        ValorUnico[] value();
    }
}
