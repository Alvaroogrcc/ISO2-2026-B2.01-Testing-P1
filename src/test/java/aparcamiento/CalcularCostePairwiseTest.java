package aparcamiento;

import aparcamiento.SoporteCasosCoste.EstadoFechas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Pairwise: combinaciones de estado de fechas y minutos")
class CalcularCostePairwiseTest {

    @ParameterizedTest(name = "Caso {0}: {1}, {2} min, {3} s -> {4}")
    @CsvSource(nullValues = "N/A", textBlock = """
            1, VALIDAS, -10, 0, EXCEPCION
            2, ENTRADA_NULA, -10, 1, EXCEPCION
            3, SALIDA_NULA, -10, 0, EXCEPCION
            4, AMBAS_NULAS, -10, 1, EXCEPCION
            5, VALIDAS, 15, 1, 0.00
            6, ENTRADA_NULA, 15, 0, EXCEPCION
            7, SALIDA_NULA, 15, 1, EXCEPCION
            8, AMBAS_NULAS, 15, 0, EXCEPCION
            9, VALIDAS, 100, 0, 3.50
            10, ENTRADA_NULA, 100, 1, EXCEPCION
            11, SALIDA_NULA, 100, 0, EXCEPCION
            12, AMBAS_NULAS, 100, 1, EXCEPCION
            13, VALIDAS, 800, 1, 20.00
            14, ENTRADA_NULA, 800, 0, EXCEPCION
            15, SALIDA_NULA, 800, 1, EXCEPCION
            16, AMBAS_NULAS, 800, 0, EXCEPCION
            17, VALIDAS, 1600, 0, 26.50
            18, ENTRADA_NULA, 1600, 1, EXCEPCION
            19, SALIDA_NULA, 1600, 0, EXCEPCION
            20, AMBAS_NULAS, 1600, 1, EXCEPCION
            21, VALIDAS, 2500, 1, 40.00
            22, ENTRADA_NULA, 2500, 0, EXCEPCION
            23, SALIDA_NULA, 2500, 1, EXCEPCION
            24, AMBAS_NULAS, 2500, 0, EXCEPCION
            25, VALIDAS, 5000, 0, 80.00
            26, ENTRADA_NULA, 5000, 1, EXCEPCION
            27, SALIDA_NULA, 5000, 0, EXCEPCION
            28, AMBAS_NULAS, 5000, 1, EXCEPCION
            """)
    void ejecutaCaso(String id, EstadoFechas estado, Long minutos,
                     Integer segundos, String esperado)
            throws EstanciaInvalidaException {
        SoporteCasosCoste.comprobar(id, estado, minutos, segundos, esperado);
    }
}
