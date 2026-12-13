package aparcamiento;

import aparcamiento.SoporteCasosCoste.EstadoFechas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Each use: cada valor de prueba aparece al menos una vez")
class CalcularCosteEachUseTest {

    @ParameterizedTest(name = "Caso {0}: {1}, {2} min, {3} s -> {4}")
    @CsvSource(nullValues = "N/A", textBlock = """
            1, ENTRADA_NULA, N/A, N/A, EXCEPCION
            2, SALIDA_NULA, N/A, N/A, EXCEPCION
            3, AMBAS_NULAS, N/A, N/A, EXCEPCION
            4, VALIDAS, -10, 0, EXCEPCION
            5, VALIDAS, -1, 1, EXCEPCION
            6, VALIDAS, 0, 59, 0.00
            7, VALIDAS, 15, 0, 0.00
            8, VALIDAS, 30, 59, 0.00
            9, VALIDAS, 31, 0, 0.05
            10, VALIDAS, 100, 1, 3.50
            11, VALIDAS, 430, 0, 20.00
            12, VALIDAS, 431, 59, 20.00
            13, VALIDAS, 800, 0, 20.00
            14, VALIDAS, 1440, 1, 20.00
            15, VALIDAS, 1470, 59, 20.00
            16, VALIDAS, 1471, 0, 20.05
            17, VALIDAS, 1600, 1, 26.50
            18, VALIDAS, 1870, 59, 40.00
            19, VALIDAS, 1871, 0, 40.00
            20, VALIDAS, 2500, 1, 40.00
            21, VALIDAS, 2910, 59, 40.00
            22, VALIDAS, 2911, 0, 40.05
            23, VALIDAS, 5000, 1, 80.00
            24, VALIDAS, 10000, 59, 140.00
            """)
    void ejecutaCaso(String id, EstadoFechas estado, Long minutos,
                     Integer segundos, String esperado)
            throws EstanciaInvalidaException {
        SoporteCasosCoste.comprobar(id, estado, minutos, segundos, esperado);
    }
}
