package aparcamiento;

import aparcamiento.SoporteCasosCoste.EstadoFechas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Cobertura de decisiones")
class CalcularCosteDecisionesTest {

    @ParameterizedTest(name = "Caso {0}: {1}, {2} min -> {3}")
    @CsvSource(nullValues = "N/A", textBlock = """
            1, ENTRADA_NULA, N/A, EXCEPCION
            2, SALIDA_NULA, N/A, EXCEPCION
            3, VALIDAS, -1, EXCEPCION
            4, VALIDAS, 0, 0.00
            5, VALIDAS, 31, 0.05
            6, VALIDAS, 431, 20.00
            7, VALIDAS, 1470, 20.00
            8, VALIDAS, 1471, 20.05
            9, VALIDAS, 1871, 40.00
            10, VALIDAS, 5000, 80.00
            """)
    void ejecutaCaso(String id, EstadoFechas estado, Long minutos,
                     String esperado) throws EstanciaInvalidaException {
        SoporteCasosCoste.comprobar(id, estado, minutos, 0, esperado);
    }
}
