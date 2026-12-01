package com.ejemplo.aparcamiento.dominio;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstanciaTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Test
    void creaUnaEstanciaValidaYExponeSusDatos() throws Exception {
        Estancia estancia = new Estancia(ENTRADA, ENTRADA.plusHours(2));

        assertEquals(ENTRADA, estancia.getEntrada());
        assertEquals(ENTRADA.plusHours(2), estancia.getSalida());
        assertEquals(Duration.ofHours(2), estancia.getDuracion());
    }

    @Test
    void permiteEntradaYSalidaEnElMismoInstante() throws Exception {
        Estancia estancia = new Estancia(ENTRADA, ENTRADA);

        assertEquals(Duration.ZERO, estancia.getDuracion());
    }

    @Test
    void rechazaEntradaNula() {
        DatosEstanciaInvalidosException excepcion = assertThrows(
                DatosEstanciaInvalidosException.class,
                () -> new Estancia(null, ENTRADA));

        assertEquals(DatosEstanciaInvalidosException.Motivo.ENTRADA_NULA,
                excepcion.getMotivo());
    }

    @Test
    void rechazaSalidaNula() {
        DatosEstanciaInvalidosException excepcion = assertThrows(
                DatosEstanciaInvalidosException.class,
                () -> new Estancia(ENTRADA, null));

        assertEquals(DatosEstanciaInvalidosException.Motivo.SALIDA_NULA,
                excepcion.getMotivo());
    }

    @Test
    void rechazaSalidaAnteriorALaEntrada() {
        DatosEstanciaInvalidosException excepcion = assertThrows(
                DatosEstanciaInvalidosException.class,
                () -> new Estancia(ENTRADA, ENTRADA.minusMinutes(1)));

        assertEquals(DatosEstanciaInvalidosException.Motivo.SALIDA_ANTERIOR_A_ENTRADA,
                excepcion.getMotivo());
    }
}
