package web.gestaoemprestimos.core.validation.util;

import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.DirectFieldAccessor;

/**
 * Le o valor de um atributo de qualquer objeto (record, classe com getter ou
 * atributo privado), usado pelas validacoes de classe.
 */
public final class ReflexaoUtil {

    private ReflexaoUtil() {
    }

    public static Object lerAtributo(Object objeto, String atributo) {
        if (objeto == null) {
            return null;
        }
        try {
            if (objeto.getClass().isRecord()) {
                return objeto.getClass().getMethod(atributo).invoke(objeto);
            }
            return new BeanWrapperImpl(objeto).getPropertyValue(atributo);
        } catch (Exception e) {
            return new DirectFieldAccessor(objeto).getPropertyValue(atributo);
        }
    }
}
