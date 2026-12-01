package com.ejemplo.aparcamiento.ui;

import com.ejemplo.aparcamiento.dominio.CalculadoraTarifa;
import com.ejemplo.aparcamiento.dominio.DatosEstanciaInvalidosException;
import com.ejemplo.aparcamiento.dominio.Estancia;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

/**
 * Controlador de la interfaz de línea de comandos.
 *
 * <p>Esta clase conoce tanto la interfaz de usuario como el dominio, pero el
 * dominio no depende de la interfaz. Así se evita acoplar las reglas de negocio
 * a la consola.</p>
 */
public final class AplicacionAparcamiento {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final String AYUDA_FORMATO =
            "Formato: dd/MM/yyyy HH:mm (por ejemplo, 01/12/2026 09:30).";

    private final LectorTeclado lector;
    private final EscritorPantalla escritor;
    private final CalculadoraTarifa calculadora;

    public AplicacionAparcamiento(LectorTeclado lector,
                                  EscritorPantalla escritor,
                                  CalculadoraTarifa calculadora) {
        this.lector = Objects.requireNonNull(lector, "El lector no puede ser nulo.");
        this.escritor = Objects.requireNonNull(escritor, "El escritor no puede ser nulo.");
        this.calculadora = Objects.requireNonNull(calculadora, "La calculadora no puede ser nula.");
    }

    public void ejecutar() {
        escritor.escribirLinea("=== CÁLCULO DE ESTANCIA DE APARCAMIENTO ===");
        escritor.escribirLinea(AYUDA_FORMATO);
        escritor.escribirLinea("Deje una línea vacía para salir.");
        escritor.escribirLinea();

        while (true) {
            try {
                LocalDateTime entrada = pedirFecha("Fecha/hora de entrada: ");
                if (entrada == null) {
                    despedirse();
                    return;
                }

                LocalDateTime salida = pedirFecha("Fecha/hora de salida: ");
                if (salida == null) {
                    despedirse();
                    return;
                }

                Estancia estancia = new Estancia(entrada, salida);
                BigDecimal coste = calculadora.calcularCoste(estancia);
                mostrarResultado(estancia, coste);
            } catch (FormatoFechaInvalidoException e) {
                escritor.escribirLinea("ERROR: " + e.getMessage());
            } catch (DatosEstanciaInvalidosException e) {
                escritor.escribirLinea("ERROR: " + e.getMessage());
            } catch (IOException e) {
                escritor.escribirLinea();
                escritor.escribirLinea("No se ha podido leer de teclado. Se cierra la aplicación.");
                return;
            }

            escritor.escribirLinea();
        }
    }

    private LocalDateTime pedirFecha(String mensaje)
            throws IOException, FormatoFechaInvalidoException {

        escritor.escribir(mensaje);
        String texto = lector.leerLinea();
        if (texto.isEmpty()) {
            return null;
        }

        try {
            return LocalDateTime.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new FormatoFechaInvalidoException(texto, e);
        }
    }

    private void mostrarResultado(Estancia estancia, BigDecimal coste) {
        escritor.escribirLinea("Entrada : " + FORMATO_FECHA.format(estancia.getEntrada()));
        escritor.escribirLinea("Salida  : " + FORMATO_FECHA.format(estancia.getSalida()));
        escritor.escribirLinea("Duración: " + formatearDuracion(estancia.getDuracion()));
        escritor.escribirLinea("Coste total: " + formatearImporte(coste));
    }

    private String formatearDuracion(Duration duracion) {
        long totalMinutos = duracion.toMinutes();
        long dias = totalMinutos / (24 * 60);
        long horas = (totalMinutos % (24 * 60)) / 60;
        long minutos = totalMinutos % 60;

        StringBuilder texto = new StringBuilder();
        if (dias > 0) {
            texto.append(dias).append(" d ");
        }
        texto.append(horas).append(" h ").append(minutos).append(" min");
        return texto.toString();
    }

    private String formatearImporte(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP)
                .toPlainString()
                .replace('.', ',')
                + " €";
    }

    private void despedirse() {
        escritor.escribirLinea("Hasta luego.");
    }
}
