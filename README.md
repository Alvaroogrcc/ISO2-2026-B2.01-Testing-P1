# ISO2-2026-B2.01-Testing-P1

## Enunciado

Se trata de escribir y probar un método que, aceptando dos objetos de tipo fecha/hora (representando el ticket de entrada y el de salida de un aparcamiento), devuelva el coste total de la estancia.

En caso de que la fecha de salida sea anterior a la de entrada, o se pasen objetos nulos, se tiene que lanzar una excepción que indique esta situación. Valore la posibilidad de realizar estas comprobaciones a nivel de constructor, usando los métodos que aseguran el encapsulamiento.

Además, complete lo que se necesite para incluir los siguientes aspectos:

- La interfaz de usuario será en línea de comandos. Desarrolle un componente con clases y métodos específicos para leer datos de teclado y escribir en pantalla.
- Las reglas de negocio estipulan que los primeros 30 minutos son gratuitos. A partir de ahí, se cobra a 0,05 € el minuto, con un tope máximo diario de 20 €.
- Utilice excepciones para controlar el flujo del programa donde sea necesario.
- No acople las clases de la lógica de dominio con la interfaz de usuario.

## Parejas

| Pareja   | Integrantes                              |
|----------|------------------------------------------|
| Pareja 1 | Víctor Bravo y Juan Zopeque              |
| Pareja 2 | Álvaro García y Marcelino Izquierdo      |
| Pareja 3 | Raúl Arroyo y Abraham Escalona           |

## Tareas

| Tarea                    | Pareja responsable |
|--------------------------|--------------------|
| Implementación           | Pareja 1           |
| Diseño de pruebas        | Pareja 2           |
| Implementación de pruebas| Pareja 3           |

## Implementación

Proyecto Java con Maven. El dominio no depende de la interfaz de usuario.

```
src/main/java/com/ejemplo/aparcamiento/
├── Main.java                         Punto de entrada y composición
├── dominio/
│   ├── Estancia.java                 Entidad inmutable con validación en constructor
│   ├── CalculadoraTarifa.java        Reglas de negocio
│   └── DatosEstanciaInvalidosException.java
└── ui/
    ├── AplicacionAparcamiento.java   Controlador de la consola
    ├── LectorTeclado.java            Lectura de teclado
    ├── EscritorPantalla.java         Escritura en pantalla
    └── FormatoFechaInvalidoException.java
```

### Reglas aplicadas

- Los primeros 30 minutos son gratuitos.
- A partir de ahí se cobran 0,05 € por minuto. Los minutos empezados se cobran
  completos.
- El coste máximo es de 20 € por cada período de 24 horas contado desde la
  entrada. El tramo gratuito se aplica una sola vez, al inicio de la estancia.

Ejemplos:

| Duración | Importe |
|---|---:|
| 30 min | 0,00 € |
| 31 min | 0,05 € |
| 1 h | 1,50 € |
| 6 h | 16,50 € |
| 12 h | 20,00 € |
| 25 h | 23,00 € |
| 48 h | 40,00 € |

### Validación y excepciones

`Estancia` valida en el constructor que las dos fechas no sean nulas y que la
salida no sea anterior a la entrada. Si falla alguna condición lanza
`DatosEstanciaInvalidosException` con un motivo concreto. El método
`CalculadoraTarifa.calcularCoste(LocalDateTime, LocalDateTime)` construye una
`Estancia`, por lo que reutiliza esas comprobaciones.

La consola captura las excepciones de formato y de dominio para informar al
usuario y volver a pedir los datos.

### Ejecución

Requiere JDK 17 o superior y Maven.

```bash
mvn test
mvn package
java -jar target/aparcamiento-1.0.0.jar
```

También se puede ejecutar directamente desde el código compilado:

```bash
mvn compile
java -cp target/classes com.ejemplo.aparcamiento.Main
```

### Ejemplo de uso

```
=== CÁLCULO DE ESTANCIA DE APARCAMIENTO ===
Formato: dd/MM/yyyy HH:mm (por ejemplo, 01/12/2026 09:30).
Deje una línea vacía para salir.

Fecha/hora de entrada: 01/12/2026 10:00
Fecha/hora de salida: 01/12/2026 11:00
Entrada : 01/12/2026 10:00
Salida  : 01/12/2026 11:00
Duración: 1 h 0 min
Coste total: 1,50 €
```

### Pruebas

`mvn test` ejecuta las pruebas de:

- validación del constructor de `Estancia`;
- tarifa (tramo gratuito, minutos empezados, importes normales, tope diario y
  estancias de varios días);
- consola (cálculo, errores de formato, salida anterior a la entrada y salida del
  programa con una línea vacía).
