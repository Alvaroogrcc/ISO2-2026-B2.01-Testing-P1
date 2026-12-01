package com.ejemplo.aparcamiento.ui;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Componente de interfaz de usuario encargado de leer líneas de teclado.
 */
public final class LectorTeclado {

    private final BufferedReader lector;

    public LectorTeclado(InputStream entrada) {
        Objects.requireNonNull(entrada, "La entrada no puede ser nula.");
        this.lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
    }

    /**
     * Lee una línea y elimina los espacios que sobran en los extremos.
     *
     * @return la línea leída
     * @throws IOException si no se puede leer o se alcanza el final de la entrada
     */
    public String leerLinea() throws IOException {
        String linea = lector.readLine();
        if (linea == null) {
            throw new EOFException("No hay más datos en la entrada.");
        }
        return linea.trim();
    }
}
