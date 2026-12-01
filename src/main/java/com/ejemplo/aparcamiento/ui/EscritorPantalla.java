package com.ejemplo.aparcamiento.ui;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Componente de interfaz de usuario encargado de escribir en pantalla.
 */
public final class EscritorPantalla {

    private final PrintStream salida;

    public EscritorPantalla(OutputStream salida) {
        Objects.requireNonNull(salida, "La salida no puede ser nula.");
        this.salida = new PrintStream(salida, true, StandardCharsets.UTF_8);
    }

    public void escribir(String texto) {
        salida.print(texto);
        salida.flush();
    }

    public void escribirLinea(String texto) {
        salida.println(texto);
    }

    public void escribirLinea() {
        salida.println();
    }
}
