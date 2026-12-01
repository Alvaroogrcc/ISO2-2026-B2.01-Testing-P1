package com.ejemplo.aparcamiento.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Calcula el coste de una estancia según las reglas de negocio del aparcamiento.
 *
 * <ul>
 *     <li>Los primeros 30 minutos son gratuitos.</li>
 *     <li>A partir de ese momento se cobran 0,05 € por minuto (los minutos empezados
 *     se cobran completos).</li>
 *     <li>El coste máximo es de 20 € por cada período de 24 horas contado desde la
 *     entrada.</li>
 * </ul>
 */
public final class CalculadoraTarifa {

    public static final long MINUTOS_GRATUITOS = 30L;
    public static final BigDecimal PRECIO_POR_MINUTO = new BigDecimal("0.05");
    public static final BigDecimal TOPE_DIARIO = new BigDecimal("20.00");

    private static final Duration PERIODO_DIARIO = Duration.ofHours(24);

    /**
     * Calcula el coste total de una estancia a partir de dos fechas/hora.
     *
     * @param entrada fecha/hora de entrada
     * @param salida  fecha/hora de salida
     * @return coste total, con dos decimales
     * @throws DatosEstanciaInvalidosException si las fechas son nulas o la salida
     *                                         es anterior a la entrada
     */
    public BigDecimal calcularCoste(LocalDateTime entrada, LocalDateTime salida)
            throws DatosEstanciaInvalidosException {
        return calcularCoste(new Estancia(entrada, salida));
    }

    /**
     * Calcula el coste total de una estancia ya validada.
     *
     * @param estancia estancia válida
     * @return coste total, con dos decimales
     */
    public BigDecimal calcularCoste(Estancia estancia) {
        Objects.requireNonNull(estancia, "La estancia no puede ser nula.");

        Duration restante = estancia.getDuracion();
        Duration minutosGratuitosRestantes = Duration.ofMinutes(MINUTOS_GRATUITOS);
        BigDecimal total = BigDecimal.ZERO;

        while (!restante.isZero()) {
            Duration bloque = restante.compareTo(PERIODO_DIARIO) > 0
                    ? PERIODO_DIARIO
                    : restante;

            Duration facturable = bloque;
            if (!minutosGratuitosRestantes.isZero()) {
                if (bloque.compareTo(minutosGratuitosRestantes) <= 0) {
                    facturable = Duration.ZERO;
                    minutosGratuitosRestantes = minutosGratuitosRestantes.minus(bloque);
                } else {
                    facturable = bloque.minus(minutosGratuitosRestantes);
                    minutosGratuitosRestantes = Duration.ZERO;
                }
            }

            total = total.add(costeDelBloque(facturable));
            restante = restante.minus(bloque);
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal costeDelBloque(Duration facturable) {
        long minutos = minutosCobrados(facturable);
        BigDecimal coste = PRECIO_POR_MINUTO.multiply(BigDecimal.valueOf(minutos));
        return coste.min(TOPE_DIARIO);
    }

    /**
     * Redondea hacia arriba los minutos empezados. Por ejemplo, 30 minutos y
     * 1 segundo cuentan como 1 minuto facturable una vez descontado el tramo gratuito.
     */
    private long minutosCobrados(Duration duracion) {
        if (duracion.isZero() || duracion.isNegative()) {
            return 0L;
        }

        long segundos = duracion.getSeconds();
        if (duracion.getNano() > 0) {
            segundos++;
        }
        return (segundos + 59) / 60;
    }
}
