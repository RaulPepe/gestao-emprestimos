package web.gestaoemprestimos.common;

import java.time.format.DateTimeFormatter;

/** Formatos de data usados em mensagens para o usuario. */
public final class Formatos {

    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatos() {
    }
}
