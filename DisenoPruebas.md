# Diseño de pruebas — Aparcamiento (Paso 2: Alvaro/Marcelino)

## Apartado 1. Pseudocódigo

```text
calcularCoste(entrada, salida):
    si entrada == null o salida == null:
        lanzar EstanciaInvalidaException("Las fechas no pueden ser nulas")

    si salida < entrada:
        lanzar EstanciaInvalidaException("La salida no puede ser anterior a la entrada")

    minutos ← (días entre salida y entrada) * 1440
             + (horaSalida - horaEntrada) * 60
             + (minutoSalida - minutoEntrada)

    si minutos <= 30:
        devolver 0.0

    minutos ← minutos - 30
    total ← 0.0

    mientras minutos > 0:
        si minutos > 1440:
            total ← total + 20.0
            minutos ← minutos - 1440
        si no:
            costeDía ← minutos * 0.05
            si costeDía > 20.0:
                costeDía ← 20.0
            total ← total + costeDía
            minutos ← 0

    devolver total
```

**Parámetros detectados en el código.** El método recibe dos `LocalDateTime`, `entrada` y `salida`, pero el resultado no depende de la fecha absoluta sino de:

- si `entrada` o `salida` son nulas;
- si `salida` es anterior a `entrada`;
- la duración truncada a minutos (`minutos`);
- los segundos de las fechas, que el cálculo de `minutos` ignora.

Por eso el diseño trabaja con los parámetros efectivos `estadoFechas`, `minutos` y `segundosSalida`, que resumen todos los casos posibles de `entrada` y `salida`.

## Apartado 4. Valores de prueba

| Parámetro | Tipo | Clases de equivalencia | Valores seleccionados | nº |
|---|---|---|---|---|
| estadoFechas | Categórico | Ambas válidas, entrada nula, salida nula, ambas nulas | Ambas válidas, entrada nula, salida nula, ambas nulas | 4 |
| minutos | `long` | (-∞,0), [0,30], (30,430], (430,1470], (1470,1870], (1870,2910], (2910,+∞) | Clase de equivalencia: -10, 15, 100, 800, 1600, 2500, 5000 / Valores límites: -1, 0, 30, 31, 430, 431, 1440, 1470, 1471, 1870, 1871, 2910, 2911 / Conjetura de errores: 10000 | 21 |
| segundosSalida | `int` | 0, (0,60) | 0, 1, 59 | 3 |

## Apartado 5. Máximo de casos (n-wise)

4 · 21 · 3 = **252 combinaciones teóricas**.

Como `minutos` y `segundosSalida` solo se evalúan cuando ambas fechas son válidas, las combinaciones realizables son:

- ambas válidas: 21 · 3 = 63;
- entrada nula: 1;
- salida nula: 1;
- ambas nulas: 1.

Total: **66 casos factibles** de los 252 teóricos. Los casos con fechas nulas no se combinan con `minutos` ni con `segundosSalida` porque la excepción se lanza antes de calcularlos.

## Apartado 6. Each use (24 casos)

| # | estadoFechas | minutos | segundos | Esperado |
|---|---|---|---|---|
| 1 | Entrada nula | — | — | Excepción |
| 2 | Salida nula | — | — | Excepción |
| 3 | Ambas nulas | — | — | Excepción |
| 4 | Ambas válidas | -10 | 0 | Excepción |
| 5 | Ambas válidas | -1 | 1 | Excepción |
| 6 | Ambas válidas | 0 | 59 | 0,00 € |
| 7 | Ambas válidas | 15 | 0 | 0,00 € |
| 8 | Ambas válidas | 30 | 59 | 0,00 € |
| 9 | Ambas válidas | 31 | 0 | 0,05 € |
| 10 | Ambas válidas | 100 | 1 | 3,50 € |
| 11 | Ambas válidas | 430 | 0 | 20,00 € |
| 12 | Ambas válidas | 431 | 59 | 20,00 € |
| 13 | Ambas válidas | 800 | 0 | 20,00 € |
| 14 | Ambas válidas | 1440 | 1 | 20,00 € |
| 15 | Ambas válidas | 1470 | 59 | 20,00 € |
| 16 | Ambas válidas | 1471 | 0 | 20,05 € |
| 17 | Ambas válidas | 1600 | 1 | 26,50 € |
| 18 | Ambas válidas | 1870 | 59 | 40,00 € |
| 19 | Ambas válidas | 1871 | 0 | 40,00 € |
| 20 | Ambas válidas | 2500 | 1 | 40,00 € |
| 21 | Ambas válidas | 2910 | 59 | 40,00 € |
| 22 | Ambas válidas | 2911 | 0 | 40,05 € |
| 23 | Ambas válidas | 5000 | 1 | 80,00 € |
| 24 | Ambas válidas | 10000 | 59 | 140,00 € |

Los casos 6 y 8 comprueban que los segundos no modifican el tramo gratuito: 30 minutos y 59 segundos siguen siendo gratuitos porque `minutos` se trunca.

### Casos de borde adicionales (segundos y cambios de fecha)

| Caso | Entrada | Salida | Esperado |
|---|---|---|---|
| B1 | 01/01/2026 00:00:00 | 31/12/2025 23:59:59 | Excepción (salida anterior) |
| B2 | 01/01/2026 00:00:00 | 01/01/2026 00:00:01 | 0,00 € |
| B3 | 01/01/2026 00:00:00 | 01/01/2026 00:30:59 | 0,00 € |
| B4 | 01/01/2026 00:00:00 | 01/01/2026 00:31:00 | 0,05 € |
| B5 | 31/12/2025 23:30:00 | 01/01/2026 00:40:00 | 2,00 € |
| B6 | 29/02/2024 23:30:00 | 01/03/2024 00:40:00 | 2,00 € |

Estos casos no forman parte de los criterios de cobertura anteriores, pero cubren el truncado de segundos, el orden exacto de las fechas y los cambios de día, año y año bisiesto.

## Apartado 7. Pairwise (28 casos)

El pairwise se hace con los valores de clase de equivalencia. Los dos parámetros con más clases son `minutos` (7 clases) y `estadoFechas` (4 clases), por lo que el tamaño mínimo es 7 · 4 = 28 casos. Los segundos se alternan entre 0 y 30 para cubrir también el par `segundosSalida` con los otros dos parámetros.

En las filas con alguna fecha nula, `minutos` y `segundos` no se evalúan; se listan para dejar explícita la combinación pairwise.

| # | estadoFechas | minutos | segundos | Esperado |
|---|---|---|---|---|
| 1 | Ambas válidas | -10 | 0 | Excepción |
| 2 | Entrada nula | -10 | 30 | Excepción |
| 3 | Salida nula | -10 | 0 | Excepción |
| 4 | Ambas nulas | -10 | 30 | Excepción |
| 5 | Ambas válidas | 15 | 30 | 0,00 € |
| 6 | Entrada nula | 15 | 0 | Excepción |
| 7 | Salida nula | 15 | 30 | Excepción |
| 8 | Ambas nulas | 15 | 0 | Excepción |
| 9 | Ambas válidas | 100 | 0 | 3,50 € |
| 10 | Entrada nula | 100 | 30 | Excepción |
| 11 | Salida nula | 100 | 0 | Excepción |
| 12 | Ambas nulas | 100 | 30 | Excepción |
| 13 | Ambas válidas | 800 | 30 | 20,00 € |
| 14 | Entrada nula | 800 | 0 | Excepción |
| 15 | Salida nula | 800 | 30 | Excepción |
| 16 | Ambas nulas | 800 | 0 | Excepción |
| 17 | Ambas válidas | 1600 | 0 | 26,50 € |
| 18 | Entrada nula | 1600 | 30 | Excepción |
| 19 | Salida nula | 1600 | 0 | Excepción |
| 20 | Ambas nulas | 1600 | 30 | Excepción |
| 21 | Ambas válidas | 2500 | 30 | 40,00 € |
| 22 | Entrada nula | 2500 | 0 | Excepción |
| 23 | Salida nula | 2500 | 30 | Excepción |
| 24 | Ambas nulas | 2500 | 0 | Excepción |
| 25 | Ambas válidas | 5000 | 0 | 80,00 € |
| 26 | Entrada nula | 5000 | 30 | Excepción |
| 27 | Salida nula | 5000 | 0 | Excepción |
| 28 | Ambas nulas | 5000 | 30 | Excepción |

## Apartado 8. Cobertura de decisiones (10 casos)

D1 = `entrada == null || salida == null` (A = entrada nula, B = salida nula).
D2 = `salida.isBefore(entrada)`.
D3 = `minutos <= 30`.
D4 = `minutos > 0` (condición del `while`).
D5 = `minutos > 1440`.
D6 = `costeDía > 20.0`.

| # | estadoFechas | minutos | Esperado | Decisión |
|---|---|---|---|---|
| 1 | Entrada nula | — | Excepción | D1 = V (A = V, B = F) |
| 2 | Salida nula | — | Excepción | D1 = V (A = F, B = V) |
| 3 | Ambas válidas | -1 | Excepción | D1 = F; D2 = V |
| 4 | Ambas válidas | 0 | 0,00 € | D2 = F; D3 = V |
| 5 | Ambas válidas | 31 | 0,05 € | D3 = F; D4 = V → F; D5 = F; D6 = F |
| 6 | Ambas válidas | 431 | 20,00 € | D5 = F; D6 = V |
| 7 | Ambas válidas | 1470 | 20,00 € | D5 = F; D6 = V |
| 8 | Ambas válidas | 1471 | 20,05 € | D5 = V; D6 = F |
| 9 | Ambas válidas | 1871 | 40,00 € | D5 = V; D6 = V |
| 10 | Ambas válidas | 4320 | 60,00 € | D5 = V (varias veces); D6 = V al final |

D4 no puede ser falsa al entrar en el bucle cuando D3 es falsa: tras descontar los 30 minutos gratuitos siempre queda una cantidad positiva. Su valor falso se observa al salir del bucle, cuando la rama `else` pone `minutos = 0` (caso 5).

## Apartado 9. MC/DC

### D1 = A: `entrada == null`, B: `salida == null` (A ∨ B)

| A | B | A ∨ B | Dominante | |
|---|---|---|---|---|
| F | F | F | A, B | ✓ |
| F | V | V | B | ✓ |
| V | F | V | A | ✓ |
| V | V | V | A, B | no necesario |

MC/DC exige demostrar que cada operando cambia el resultado por sí solo:

- (F, F) → F frente a (V, F) → V: cambiar A cambia el resultado.
- (F, F) → F frente a (F, V) → V: cambiar B cambia el resultado.

### Decisiones atómicas D2–D6

| Decisión | Expresión | Caso que la hace V | Caso que la hace F |
|---|---|---|---|
| D2 | `salida.isBefore(entrada)` | `minutos = -1` | `minutos = 0` |
| D3 | `minutos <= 30` | `minutos = 0` | `minutos = 31` |
| D4 | `minutos > 0` (tras descontar 30) | `m = 1` (entra en el bucle) | `m = 0` (sale del bucle) |
| D5 | `minutos > 1440` | `minutos = 1471` | `minutos = 31` |
| D6 | `costeDía > 20.0` | `minutos = 431` | `minutos = 31` |

D2–D6 son decisiones atómicas: para ellas, MC/DC exige simplemente que se evalúen sus dos resultados, por lo que la tabla anterior y la suite consolidada cubren el criterio.

### Suite MC/DC consolidada (10 casos)

| # | estadoFechas | minutos | Esperado | Cubre |
|---|---|---|---|---|
| 1 | Entrada nula | — | Excepción | D1 (A = V, B = F) |
| 2 | Salida nula | — | Excepción | D1 (A = F, B = V) |
| 3 | Ambas válidas | 0 | 0,00 € | D1 (F, F); D2 = F; D3 = V |
| 4 | Ambas válidas | -1 | Excepción | D2 = V |
| 5 | Ambas válidas | 31 | 0,05 € | D3 = F; D4 = V → F; D5 = F; D6 = F |
| 6 | Ambas válidas | 431 | 20,00 € | D5 = F; D6 = V |
| 7 | Ambas válidas | 1471 | 20,05 € | D5 = V; D6 = F |
| 8 | Ambas válidas | 1871 | 40,00 € | D5 = V; D6 = V |
| 9 | Ambas válidas | 1600 | 26,50 € | D5 = V; D6 = F en el segundo bloque |
| 10 | Ambas válidas | 4320 | 60,00 € | D5 = V repetido; D6 = V al final |

## Apartado 10. Comentarios

| Criterio | Casos |
|---|---|
| Decisiones | 10 |
| MC/DC | 10 |
| Each use | 24 |
| Pairwise | 28 |
| n-wise | 252 teóricos / 66 factibles |

Los valores esperados de este documento se han verificado contra el código actual de `AparcamientoApp.calcularCoste`.

Observaciones sobre el código y el diseño:

1. **Parámetros reales y efectivos.** El método recibe `entrada` y `salida`, pero el cálculo solo usa la diferencia truncada a minutos y la nulidad de las fechas. Por eso el diseño se hace con `estadoFechas`, `minutos` y `segundosSalida`.

2. **Segundos ignorados.** `calcularCoste` calcula `minutos` con los días, las horas y los minutos, pero no con los segundos ni los nanosegundos. Una estancia positiva de menos de un minuto es gratuita, y 30 minutos y 59 segundos también son gratuitos. En cambio, `salida.isBefore(entrada)` sí compara con precisión completa: una salida anterior a la entrada por un segundo lanza la excepción aunque `minutos` truncado sea 0. Conviene añadir este caso de borde a la suite JUnit.

3. **Tope diario.** El diseño refleja el comportamiento actual de `AparcamientoApp.calcularCoste`. Con este código, el tope de 20,00 € se aplica a bloques de 1440 minutos contados después de descontar los 30 minutos gratuitos. Por eso los umbrales son 430, 1470, 1870, 2910, etc. Si se interpreta que el tope debe aplicarse a cada período de 24 horas desde la entrada, algunos valores cambiarían (por ejemplo, 24 h 30 min daría 21,50 € en lugar de 20,00 €). Es una decisión de negocio que conviene aclarar antes de implementar las pruebas JUnit.

4. **Comparación de doubles.** El coste se devuelve como `double` y se construye multiplicando por 0,05. En JUnit conviene comparar con una tolerancia (por ejemplo, `assertEquals(esperado, real, 0.001)`) y no con igualdad exacta. En el documento los importes se muestran con coma decimal; en el código JUnit se escribirán con punto (`0.05`, `20.00`, etc.).

5. **Fechas de prueba.** Los casos deben construirse con fechas que crucen cambios de día, de mes y de año (por ejemplo, `31/12/2025 23:59` → `01/01/2026 00:00`) para comprobar la aritmética de fechas. La fórmula usada por el código es correcta para esos cambios, pero es un punto habitual de errores.

6. **Mensajes de excepción.** Para las pruebas de error se puede comprobar el tipo `EstanciaInvalidaException` y, si se desea, el mensaje: `"Las fechas no pueden ser nulas"` o `"La salida no puede ser anterior a la entrada"`.

7. **Interfaz de consola.** `Consola` usa el formato `dd/MM/yyyy HH:mm`; las pruebas de `calcularCoste` deben construir los `LocalDateTime` directamente para no acoplarse a la entrada por teclado.
