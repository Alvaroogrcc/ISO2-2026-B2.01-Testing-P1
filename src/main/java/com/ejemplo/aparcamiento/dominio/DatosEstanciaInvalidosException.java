package com.ejemplo.aparcamiento.dominio;

/**
 * Excepción de dominio que indica que los datos de una estancia no son válidos.
 */
public final class DatosEstanciaInvalidosException extends Exception {

    private static final long serialVersionUID = 1L;

    public enum Motivo {
        ENTRADA_NULA,
        SALIDA_NULA,
        SALIDA_ANTERIOR_A_ENTRADA
    }

    private final Motivo motivo;

    public DatosEstanciaInvalidosException(Motivo motivo, String mensaje) {
        super(mensaje);
        this.motivo = motivo;
    }

    public Motivo getMotivo() {
        return motivo;
    }
}
