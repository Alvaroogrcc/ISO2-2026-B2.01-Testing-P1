package com.ejemplo.aparcamiento.dominio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculadoraTarifaTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 1, 8, 0);

    private final CalculadoraTarifa calculadora = new CalculadoraTarifa();

    @Test
    void losPrimerosTreintaMinutosSonGratuitos() throws Exception {
        assertImporte("0.00", coste(0));
        assertImporte("0.00", coste(29));
        assertImporte("0.00", coste(30));
    }

    @Test
    void cobraUnMinutoAlSuperarLosTreintaMinutos() throws Exception {
        assertImporte("0.05", coste(31));
    }

    @Test
    void cobraLosMinutosEmpezadosComoMinutosCompletos() throws Exception {
        BigDecimal coste = calculadora.calcularCoste(
                BASE,
                BASE.plusMinutes(30).plusSeconds(1));

        assertImporte("0.05", coste);
    }

    @Test
    void calculaImportesSinLlegarAlTope() throws Exception {
        assertImporte("1.50", coste(60));
        assertImporte("3.00", coste(90));
        assertImporte("16.50", coste(6 * 60));
    }

    @Test
    void aplicaElTopeMaximoDiario() throws Exception {
        assertImporte("20.00", coste(12 * 60));
        assertImporte("20.00", coste(24 * 60));
    }

    @Test
    void aplicaElTopePorCadaPeriodoDeVeinticuatroHoras() throws Exception {
        assertImporte("23.00", coste(25 * 60));
        assertImporte("38.00", coste(30 * 60));
        assertImporte("40.00", coste(48 * 60));
    }

    @Test
    void rechazaFechaDeEntradaNula() {
        DatosEstanciaInvalidosException excepcion = assertThrows(
                DatosEstanciaInvalidosException.class,
                () -> calculadora.calcularCoste(null, BASE));

        assertEquals(DatosEstanciaInvalidosException.Motivo.ENTRADA_NULA,
                excepcion.getMotivo());
    }

    @Test
    void rechazaFechaDeSalidaNula() {
        DatosEstanciaInvalidosException excepcion = assertThrows(
                DatosEstanciaInvalidosException.class,
                () -> calculadora.calcularCoste(BASE, null));

        assertEquals(DatosEstanciaInvalidosException.Motivo.SALIDA_NULA,
                excepcion.getMotivo());
    }

    @Test
    void rechazaSalidaAnteriorALaEntrada() {
        DatosEstanciaInvalidosException excepcion = assertThrows(
                DatosEstanciaInvalidosException.class,
                () -> calculadora.calcularCoste(BASE, BASE.minusSeconds(1)));

        assertEquals(DatosEstanciaInvalidosException.Motivo.SALIDA_ANTERIOR_A_ENTRADA,
                excepcion.getMotivo());
    }

    private BigDecimal coste(long minutos) throws Exception {
        return calculadora.calcularCoste(BASE, BASE.plusMinutes(minutos));
    }

    private static void assertImporte(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real),
                () -> "Importe esperado " + esperado + " €, pero se obtuvo " + real + " €");
    }
}
