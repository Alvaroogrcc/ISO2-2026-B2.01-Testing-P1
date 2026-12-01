package aparcamiento;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

class Consola {

    private Scanner teclado = new Scanner(System.in);

    private DateTimeFormatter formato =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public LocalDateTime leerFecha(String mensaje) {

        System.out.println(mensaje);

        String fecha = teclado.nextLine();

        return LocalDateTime.parse(fecha, formato);
    }

    public void mostrarResultado(double coste) {

        System.out.println("El coste total es: " + coste + " euros");
    }

    public void mostrarError(String mensaje) {

        System.out.println("ERROR: " + mensaje);
    }
}
