package com.ejemplo.aparcamiento.ui;

import com.ejemplo.aparcamiento.dominio.CalculadoraTarifa;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AplicacionAparcamientoTest {

    @Test
    void calculaYmuestraElCosteDeUnaEstancia() {
        String salida = ejecutar("01/12/2026 10:00\n01/12/2026 11:00\n\n");

        assertTrue(salida.contains("Duración: 1 h 0 min"), salida);
        assertTrue(salida.contains("Coste total: 1,50 €"), salida);
    }

    @Test
    void informaDeUnFormatoIncorrectoYVuelveAPedirLosDatos() {
        String salida = ejecutar("fecha incorrecta\n01/12/2026 10:00\n01/12/2026 11:00\n\n");

        assertTrue(salida.contains("ERROR: Formato de fecha/hora no válido"), salida);
        assertTrue(salida.contains("Coste total: 1,50 €"), salida);
    }

    @Test
    void informaDeUnaSalidaAnteriorALaEntrada() {
        String salida = ejecutar("01/12/2026 12:00\n01/12/2026 11:00\n\n");

        assertTrue(salida.contains(
                "ERROR: La fecha y hora de salida no puede ser anterior"), salida);
        assertTrue(salida.contains("Hasta luego."), salida);
    }

    @Test
    void saleAlIntroducirUnaLineaVacia() {
        String salida = ejecutar("\n");

        assertTrue(salida.contains("Hasta luego."), salida);
    }

    private String ejecutar(String entrada) {
        ByteArrayInputStream entradaBytes = new ByteArrayInputStream(
                entrada.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream salidaBytes = new ByteArrayOutputStream();

        AplicacionAparcamiento aplicacion = new AplicacionAparcamiento(
                new LectorTeclado(entradaBytes),
                new EscritorPantalla(salidaBytes),
                new CalculadoraTarifa());

        aplicacion.ejecutar();

        return salidaBytes.toString(StandardCharsets.UTF_8);
    }
}
