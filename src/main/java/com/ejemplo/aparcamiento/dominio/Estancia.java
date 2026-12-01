package com.ejemplo.aparcamiento.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Estancia en un aparcamiento, delimitada por la fecha/hora de entrada y de salida.
 *
 * <p>La clase es inmutable y valida sus invariantes en el constructor. De este modo,
 * cualquier instancia que exista representa una estancia válida.</p>
 */
public final class Estancia {

    private final LocalDateTime entrada;
    private final LocalDateTime salida;

    /**
     * Crea una estancia válida.
     *
     * @param entrada fecha/hora del ticket de entrada
     * @param salida  fecha/hora del ticket de salida
     * @throws DatosEstanciaInvalidosException si alguna fecha es nula o si la salida
     *                                         es anterior a la entrada
     */
    public Estancia(LocalDateTime entrada, LocalDateTime salida)
            throws DatosEstanciaInvalidosException {

        if (entrada == null) {
            throw new DatosEstanciaInvalidosException(
                    DatosEstanciaInvalidosException.Motivo.ENTRADA_NULA,
                    "La fecha y hora de entrada no pueden ser nulas.");
        }
        if (salida == null) {
            throw new DatosEstanciaInvalidosException(
                    DatosEstanciaInvalidosException.Motivo.SALIDA_NULA,
                    "La fecha y hora de salida no pueden ser nulas.");
        }
        if (salida.isBefore(entrada)) {
            throw new DatosEstanciaInvalidosException(
                    DatosEstanciaInvalidosException.Motivo.SALIDA_ANTERIOR_A_ENTRADA,
                    "La fecha y hora de salida no puede ser anterior a la fecha y hora de entrada.");
        }

        this.entrada = entrada;
        this.salida = salida;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public Duration getDuracion() {
        return Duration.between(entrada, salida);
    }
}
