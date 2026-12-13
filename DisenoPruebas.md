# Diseño de pruebas — Aparcamiento (Paso 2: Alvaro/Marcelino)

## Apartado 1. Pseudocódigo

```text
calcularCoste(entrada, salida):
    si entrada == null o salida == null:
        lanzar excepción ("Las fechas no pueden ser nulas")

    si salida < entrada:
        lanzar excepción ("La salida no puede ser anterior a la entrada")

    minutos = diferencia en minutos entre entrada y salida

    si minutos <= 30:
        devolver 0.0

    minutos = minutos - 30
    total = 0.0

    mientras minutos > 0:
        si minutos > 1440:
            total = total + 20.0
            minutos = minutos - 1440
        si no:
            costeDia = minutos * 0.05
            si costeDia > 20.0:
                costeDia = 20.0
            total = total + costeDia
            minutos = 0

    devolver total
```

El método recibe dos fechas (`entrada` y `salida`). Para probarlo nos fijamos en lo que realmente cambia el resultado: si alguna fecha falta, si la salida es anterior, cuántos minutos dura la estancia y si los segundos afectan al cálculo.

## Apartado 2. Identificar las unidades de prueba

La unidad de prueba es el método `calcularCoste(LocalDateTime entrada, LocalDateTime salida)`, que contiene la lógica del cálculo y las comprobaciones de las fechas.

- Método: `calcularCoste(entrada, salida)`.
- Tipo de prueba: pruebas unitarias.

## Apartado 3. Identificar las variables que se deben tener en cuenta

| Variable | Tipo | Descripción |
|---|---|---|
| entrada | `LocalDateTime` | Fecha y hora del ticket de entrada. |
| salida | `LocalDateTime` | Fecha y hora del ticket de salida. |

El resultado depende de si alguna fecha es nula, de si la salida es anterior a la entrada, de la duración en minutos y de los segundos. Por eso el diseño trabaja con los parámetros efectivos `estadoFechas`, `minutos` y `segundosSalida`.

## Apartado 4. Valores de prueba

| Parámetro | Tipo | Clases de equivalencia | Valores seleccionados | nº |
|---|---|---|---|---|
| estadoFechas | Categórico | Ambas válidas, entrada nula, salida nula, ambas nulas | Ambas válidas, entrada nula, salida nula, ambas nulas | 4 |
| minutos | `long` | (-∞,0), [0,30], (30,430], (430,1470], (1470,1870], (1870,2910], (2910,+∞) | Clase de equivalencia: -10, 15, 100, 800, 1600, 2500, 5000 / Valores límites: -1, 0, 30, 31, 430, 431, 1440 (24 h), 1470, 1471, 1870, 1871, 2910, 2911 / Valor extremo: 10000 | 21 |
| segundosSalida | `int` | 0, (0,60) | 0, 1, 59 | 3 |

## Apartado 5. Máximo de casos (n-wise)

4 · 21 · 3 = **252 combinaciones teóricas**.

En realidad solo se combinan minutos y segundos cuando las dos fechas son válidas:

- ambas válidas: 21 · 3 = 63;
- entrada nula: 1;
- salida nula: 1;
- ambas nulas: 1.

Total: **66 casos posibles**. Cuando falta una fecha, no tiene sentido combinar minutos y segundos porque el método falla antes.

## Apartado 6. Each use (24 casos)

Cada valor seleccionado aparece al menos una vez: los 21 valores de `minutos`, los 4 estados de fechas y los 3 valores de segundos. Los 21 valores de minutos se prueban con fechas válidas; los 3 estados con fechas nulas se añaden aparte, así que salen 24 casos. Cuando una fecha es nula no se usan minutos ni segundos.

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

Los casos 6 y 8 comprueban que los segundos no cambian el precio: 0 minutos y 59 segundos, y 30 minutos y 59 segundos, siguen siendo gratis.

### Casos de borde adicionales (no incluidos en los 24)

| Caso | Entrada | Salida | Esperado |
|---|---|---|---|
| B1 | 01/01/2026 00:00:00 | 31/12/2025 23:59:59 | Excepción (salida anterior a la entrada) |
| B2 | 01/01/2026 00:00:00 | 01/01/2026 00:00:01 | 0,00 € |
| B3 | 01/01/2026 00:00:00 | 01/01/2026 00:30:59 | 0,00 € |
| B4 | 01/01/2026 00:00:00 | 01/01/2026 00:31:00 | 0,05 € |
| B5 | 31/12/2025 23:30:00 | 01/01/2026 00:40:00 | 2,00 € |
| B6 | 29/02/2024 23:30:00 | 01/03/2024 00:40:00 | 2,00 € |
| B7 | 01/01/2026 00:00:30 | 01/01/2026 00:00:29 | Excepción (salida anterior por 1 segundo) |
| B8 | 31/01/2026 23:30:00 | 01/02/2026 00:40:00 | 2,00 € |

Estos casos comprueban detalles fáciles de pasar por alto: segundos, cambio de día, mes, año y año bisiesto. No forman parte de los conteos de cobertura.

## Apartado 7. Pairwise (28 casos)

La pareja más exigente es `minutos` (7 clases) × `estadoFechas` (4 valores), que da 28 casos. Los segundos se alternan entre 0 y 1 para cubrir sus dos clases.

Las filas con fechas nulas se mantienen para cubrir todas las parejas; en esos casos el método lanza la excepción antes de usar `minutos` y `segundos`.

| # | estadoFechas | minutos | segundos | Esperado |
|---|---|---|---|---|
| 1 | Ambas válidas | -10 | 0 | Excepción |
| 2 | Entrada nula | -10 | 1 | Excepción |
| 3 | Salida nula | -10 | 0 | Excepción |
| 4 | Ambas nulas | -10 | 1 | Excepción |
| 5 | Ambas válidas | 15 | 1 | 0,00 € |
| 6 | Entrada nula | 15 | 0 | Excepción |
| 7 | Salida nula | 15 | 1 | Excepción |
| 8 | Ambas nulas | 15 | 0 | Excepción |
| 9 | Ambas válidas | 100 | 0 | 3,50 € |
| 10 | Entrada nula | 100 | 1 | Excepción |
| 11 | Salida nula | 100 | 0 | Excepción |
| 12 | Ambas nulas | 100 | 1 | Excepción |
| 13 | Ambas válidas | 800 | 1 | 20,00 € |
| 14 | Entrada nula | 800 | 0 | Excepción |
| 15 | Salida nula | 800 | 1 | Excepción |
| 16 | Ambas nulas | 800 | 0 | Excepción |
| 17 | Ambas válidas | 1600 | 0 | 26,50 € |
| 18 | Entrada nula | 1600 | 1 | Excepción |
| 19 | Salida nula | 1600 | 0 | Excepción |
| 20 | Ambas nulas | 1600 | 1 | Excepción |
| 21 | Ambas válidas | 2500 | 1 | 40,00 € |
| 22 | Entrada nula | 2500 | 0 | Excepción |
| 23 | Salida nula | 2500 | 1 | Excepción |
| 24 | Ambas nulas | 2500 | 0 | Excepción |
| 25 | Ambas válidas | 5000 | 0 | 80,00 € |
| 26 | Entrada nula | 5000 | 1 | Excepción |
| 27 | Salida nula | 5000 | 0 | Excepción |
| 28 | Ambas nulas | 5000 | 1 | Excepción |

## Apartado 8. Cobertura de decisiones (10 casos)

Decisiones del código:

- D1 = `entrada == null o salida == null`
- D2 = `salida < entrada`
- D3 = `minutos <= 30`
- D4 = `minutos > 0` (condición del `while`)
- D5 = `minutos > 1440`
- D6 = `costeDia > 20.0`

Para cubrir las decisiones, cada una debe evaluarse verdadera y falsa al menos una vez.

| # | estadoFechas | minutos | Esperado | Qué cubre |
|---|---|---|---|---|
| 1 | Entrada nula | — | Excepción | D1 = V |
| 2 | Salida nula | — | Excepción | D1 = V |
| 3 | Ambas válidas | -1 | Excepción | D1 = F, D2 = V |
| 4 | Ambas válidas | 0 | 0,00 € | D1 = F, D2 = F, D3 = V |
| 5 | Ambas válidas | 31 | 0,05 € | D3 = F, D4 = V y F, D5 = F, D6 = F |
| 6 | Ambas válidas | 431 | 20,00 € | D4 = V y F, D5 = F, D6 = V |
| 7 | Ambas válidas | 1470 | 20,00 € | D5 = F, D6 = V |
| 8 | Ambas válidas | 1471 | 20,05 € | D5 = V, D6 = F |
| 9 | Ambas válidas | 1871 | 40,00 € | D5 = V, D6 = V |
| 10 | Ambas válidas | 5000 | 80,00 € | D5 = V repetida, D6 = V |

## Apartado 9. MC/DC

### D1: `entrada == null o salida == null`

| A: entrada nula | B: salida nula | Resultado | Sirve para |
|---|---|---|---|
| No | No | No | caso base |
| No | Sí | Sí | ver el efecto de B |
| Sí | No | Sí | ver el efecto de A |
| Sí | Sí | Sí | no hace falta |

Con estos casos se ve que A y B pueden cambiar el resultado por separado.

### Decisiones simples (D2 a D6)

| Decisión | Caso donde es verdadera | Caso donde es falsa |
|---|---|---|
| D2: `salida < entrada` | -1 minuto | 0 minutos |
| D3: `minutos <= 30` | 0 minutos | 31 minutos |
| D4: `minutos > 0` | entra al bucle con 1 minuto cobrable | sale del bucle al terminar |
| D5: `minutos > 1440` | 1471 minutos | 31 minutos |
| D6: `costeDia > 20.0` | 431 minutos | 31 minutos |

D2–D6 son decisiones simples: basta con que se evalúen verdaderas y falsas al menos una vez. La tabla anterior y los casos siguientes lo cubren.

### Casos MC/DC (10 casos)

| # | estadoFechas | minutos | Esperado | Cubre |
|---|---|---|---|---|
| 1 | Entrada nula | — | Excepción | D1 (A verdadera) |
| 2 | Salida nula | — | Excepción | D1 (B verdadera) |
| 3 | Ambas válidas | 0 | 0,00 € | D1 falsa, D2 falsa, D3 verdadera |
| 4 | Ambas válidas | -1 | Excepción | D2 verdadera |
| 5 | Ambas válidas | 31 | 0,05 € | D3, D5 y D6 falsas; D4 = V y F |
| 6 | Ambas válidas | 431 | 20,00 € | D4 = V y F; D6 verdadera |
| 7 | Ambas válidas | 1471 | 20,05 € | D5 verdadera |
| 8 | Ambas válidas | 1871 | 40,00 € | D5 y D6 verdaderas |
| 9 | Ambas válidas | 1600 | 26,50 € | segundo bloque sin tope |
| 10 | Ambas válidas | 5000 | 80,00 € | varios bloques de 24 h |

## Apartado 10. Comentarios

| Criterio | Casos |
|---|---|
| Decisiones | 10 |
| MC/DC | 10 |
| Each use | 24 |
| Pairwise | 28 |
| n-wise | 252 teóricos (66 posibles) |

Los resultados esperados están comprobados con el código actual de `AparcamientoApp.calcularCoste`.

Notas rápidas:

- El cálculo usa minutos completos; los segundos no se cobran.
- Si la salida es anterior aunque sea por 1 segundo, sí hay error.
- Los topes de 20,00 € se aplican como lo hace ahora el código: en bloques de 1440 minutos después de quitar los 30 minutos gratis. Si se interpretara el tope por periodos de 24 h desde la entrada, algunos importes cambiarían (por ejemplo, 24 h 30 min daría 21,50 € en vez de 20,00 €). Aquí se documenta el comportamiento actual.
- La interfaz de consola usa el formato `dd/MM/yyyy HH:mm`; para probar `calcularCoste` conviene crear los `LocalDateTime` directamente.
- En JUnit conviene comparar los `double` con margen, por ejemplo `assertEquals(esperado, real, 0.001)`.
- Es buena idea probar cambios de día, de mes y de año bisiesto.
