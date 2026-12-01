package aparcamiento;

import java.time.LocalDateTime;

public class AparcamientoApp {

    public static void main(String[] args) {

        Consola consola = new Consola();

        try {

            LocalDateTime entrada = consola.leerFecha(
                "Introduce la fecha de entrada (dd/MM/yyyy HH:mm):"
            );

            LocalDateTime salida = consola.leerFecha(
                "Introduce la fecha de salida (dd/MM/yyyy HH:mm):"
            );

            // Calculamos el precio
            AparcamientoApp app = new AparcamientoApp();

            double coste = app.calcularCoste(entrada, salida);

            // Mostramos el resultado
            consola.mostrarResultado(coste);

        } catch (EstanciaInvalidaException e) {

            consola.mostrarError(e.getMessage());

        } catch (java.time.format.DateTimeParseException e) {

            consola.mostrarError("El formato de fecha es incorrecto.");
        }
    }

    public double calcularCoste(LocalDateTime entrada, LocalDateTime salida)
            throws EstanciaInvalidaException {

        // Comprobacion de fechas nulas
        if (entrada == null || salida == null) {
            throw new EstanciaInvalidaException("Las fechas no pueden ser nulas");
        }

        // Comprobacion de fecha de salida anterior a entrada
        if (salida.isBefore(entrada)) {
            throw new EstanciaInvalidaException("La salida no puede ser anterior a la entrada");
        }

        // Calculamos los minutos de la estancia
        long minutos = (salida.toLocalDate().toEpochDay() - entrada.toLocalDate().toEpochDay()) * 1440;

        minutos += (salida.getHour() - entrada.getHour()) * 60;
        minutos += salida.getMinute() - entrada.getMinute();

        // Primeros 30 minutos gratuitos
        if (minutos <= 30) {
            return 0.0;
        }

        minutos = minutos - 30;

        double costeTotal = 0.0;

        // Calculamos el coste por periodos de 24 horas
        while (minutos > 0) {

            if (minutos > 1440) {
                costeTotal = costeTotal + 20.0;
                minutos = minutos - 1440;
            }
            else {

                double costeDia = minutos * 0.05;

                if (costeDia > 20.0) {
                    costeDia = 20.0;
                }

                costeTotal = costeTotal + costeDia;
                minutos = 0;
            }
        }

        return costeTotal;
    }
}
