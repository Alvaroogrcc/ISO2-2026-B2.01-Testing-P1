package aparcamiento;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Casos de borde B1-B8")
class CalcularCosteBordesTest {

    @ParameterizedTest(name = "Caso {0}: {1} -> {2} => {3}")
    @CsvSource(textBlock = """
            B1, 2026-01-01T00:00:00, 2025-12-31T23:59:59, EXCEPCION
            B2, 2026-01-01T00:00:00, 2026-01-01T00:00:01, 0.00
            B3, 2026-01-01T00:00:00, 2026-01-01T00:30:59, 0.00
            B4, 2026-01-01T00:00:00, 2026-01-01T00:31:00, 0.05
            B5, 2025-12-31T23:30:00, 2026-01-01T00:40:00, 2.00
            B6, 2024-02-29T23:30:00, 2024-03-01T00:40:00, 2.00
            B7, 2026-01-01T00:00:30, 2026-01-01T00:00:29, EXCEPCION
            B8, 2026-01-31T23:30:00, 2026-02-01T00:40:00, 2.00
            """)
    void ejecutaCaso(String id, String entrada, String salida,
                     String esperado) throws EstanciaInvalidaException {
        SoporteCasosCoste.comprobar(id, LocalDateTime.parse(entrada),
                LocalDateTime.parse(salida), esperado);
    }
}
