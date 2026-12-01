package com.ejemplo.aparcamiento;

import com.ejemplo.aparcamiento.dominio.CalculadoraTarifa;
import com.ejemplo.aparcamiento.ui.AplicacionAparcamiento;
import com.ejemplo.aparcamiento.ui.EscritorPantalla;
import com.ejemplo.aparcamiento.ui.LectorTeclado;

/**
 * Punto de entrada de la aplicación. Es el único lugar donde se conectan la
 * interfaz de consola y el dominio.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AplicacionAparcamiento aplicacion = new AplicacionAparcamiento(
                new LectorTeclado(System.in),
                new EscritorPantalla(System.out),
                new CalculadoraTarifa());

        aplicacion.ejecutar();
    }
}
