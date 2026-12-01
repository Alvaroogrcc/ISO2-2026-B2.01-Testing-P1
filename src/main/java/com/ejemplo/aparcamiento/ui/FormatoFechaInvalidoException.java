package com.ejemplo.aparcamiento.ui;

/**
 * Excepción de la interfaz de usuario que indica que el texto introducido no
 * tiene el formato de fecha/hora esperado.
 */
public final class FormatoFechaInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public FormatoFechaInvalidoException(String textoIntroducido, Throwable causa) {
        super("Formato de fecha/hora no válido: \"" + textoIntroducido
                + "\". Use dd/MM/yyyy HH:mm.", causa);
    }
}
