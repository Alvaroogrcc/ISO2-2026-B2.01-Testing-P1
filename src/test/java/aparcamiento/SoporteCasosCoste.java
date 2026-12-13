package aparcamiento;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Apoyo común para las tablas de casos de prueba de calcularCoste.
 */
final class SoporteCasosCoste {

    static final LocalDateTime BASE = LocalDateTime.of(2026, 1, 1, 0, 0);
    static final String EXCEPCION = "EXCEPCION";

    private static final String MENSAJE_FECHAS_NULAS =
            "Las fechas no pueden ser nulas";
    private static final String MENSAJE_SALIDA_ANTERIOR =
            "La salida no puede ser anterior a la entrada";

    enum EstadoFechas {
        VALIDAS,
        ENTRADA_NULA,
        SALIDA_NULA,
        AMBAS_NULAS
    }

    private SoporteCasosCoste() {
    }

    static void comprobar(String id, EstadoFechas estado, Long minutos,
                          Integer segundos, String esperado)
            throws EstanciaInvalidaException {
        LocalDateTime entrada = switch (estado) {
            case VALIDAS, SALIDA_NULA -> BASE;
            case ENTRADA_NULA, AMBAS_NULAS -> null;
        };

        LocalDateTime salida = switch (estado) {
            case VALIDAS -> BASE.plusMinutes(minutos)
                    .plusSeconds(segundos == null ? 0 : segundos);
            case ENTRADA_NULA -> minutos == null
                    ? BASE
                    : BASE.plusMinutes(minutos)
                            .plusSeconds(segundos == null ? 0 : segundos);
            case SALIDA_NULA, AMBAS_NULAS -> null;
        };

        comprobar(id, entrada, salida, esperado);
    }

    static void comprobar(String id, LocalDateTime entrada,
                          LocalDateTime salida, String esperado)
            throws EstanciaInvalidaException {
        AparcamientoApp app = new AparcamientoApp();

        if (EXCEPCION.equals(esperado)) {
            EstanciaInvalidaException excepcion = assertThrows(
                    EstanciaInvalidaException.class,
                    () -> app.calcularCoste(entrada, salida),
                    "Caso " + id + ": se esperaba una excepción");

            String mensajeEsperado = entrada == null || salida == null
                    ? MENSAJE_FECHAS_NULAS
                    : MENSAJE_SALIDA_ANTERIOR;

            assertEquals(mensajeEsperado, excepcion.getMessage(),
                    "Caso " + id + ": mensaje de la excepción");
        } else {
            double coste = app.calcularCoste(entrada, salida);
            assertEquals(Double.parseDouble(esperado), coste, 0.001,
                    "Caso " + id + ": coste esperado " + esperado);
        }
    }
}
