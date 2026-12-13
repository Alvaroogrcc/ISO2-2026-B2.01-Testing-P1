package aparcamiento;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la interfaz de consola y del punto de entrada.
 *
 * Se incluyen para cubrir main y Consola, que también forman parte del
 * BUNDLE que comprueba JaCoCo.
 */
@DisplayName("Aplicación de consola")
@ResourceLock("SYSTEM_IN_OUT")
class AparcamientoAppTest {

    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;

    @BeforeEach
    void prepararFlujos() {
        entradaOriginal = System.in;
        salidaOriginal = System.out;
        salida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restaurarFlujos() {
        System.setOut(salidaOriginal);
        System.setIn(entradaOriginal);
    }

    @Test
    @DisplayName("Calcula y muestra el coste de una estancia válida")
    void calculaYmuestraElCoste() {
        String texto = ejecutar("01/01/2026 10:00\n01/01/2026 11:00\n");

        assertTrue(texto.contains("El coste total es: 1.5 euros"), texto);
    }

    @Test
    @DisplayName("Informa de una salida anterior a la entrada")
    void informaDeSalidaAnterior() {
        String texto = ejecutar("01/01/2026 12:00\n01/01/2026 11:00\n");

        assertTrue(texto.contains(
                "ERROR: La salida no puede ser anterior a la entrada"), texto);
    }

    @Test
    @DisplayName("Informa de un formato de fecha incorrecto")
    void informaDeFormatoIncorrecto() {
        String texto = ejecutar("fecha incorrecta\n");

        assertTrue(texto.contains(
                "ERROR: El formato de fecha es incorrecto."), texto);
    }

    private String ejecutar(String entrada) {
        System.setIn(new ByteArrayInputStream(
                entrada.getBytes(StandardCharsets.UTF_8)));
        AparcamientoApp.main(new String[0]);
        return salida.toString(StandardCharsets.UTF_8);
    }
}
