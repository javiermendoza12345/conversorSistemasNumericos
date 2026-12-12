# Algoritmos

Cómo calcula `core.Converter` cada conversión y operación. Las trazas de ejemplo son las que muestra la aplicación en español.

## Representación de los números

- Un número es una cadena de dígitos `0–9` y `A–Z` (en mayúsculas o minúsculas), con un `-` opcional al principio, un `.` opcional y, tras el punto, un **periodo** opcional entre paréntesis al final: `0.1(6)` es 0.1666…
- Las bases van de 2 a 36 (`Bases.MIN`, `Bases.MAX`). Un dígito vale `0–9` o `10 + (letra − 'A')`, y debe ser menor que la base.
- Los enteros se calculan con `BigInteger`, sin límite de tamaño.
- Lo que tiene parte fraccionaria o periodo se calcula con `Rational`: numerador y denominador `BigInteger`, siempre reducido y con el denominador positivo. No hay redondeo interno. El único redondeo es el de los decimales mostrados en la traza (15 cifras, seguidos de `…`), que no afecta al resultado.

## Leer un entero: regla de Horner

`Converter.parse` recorre los dígitos de izquierda a derecha y acumula `acc = acc × base + dígito`.

```
Lectura de '13' en base 10
  Paso: acc=0 * 10 + 1
  Paso: acc=1 * 10 + 3
Resultado (decimal): 13
```

## Escribir un entero: divisiones sucesivas

`Converter.toBase(BigInteger, ...)` divide el valor por la base de destino hasta llegar a 0. Los restos, leídos del último al primero, son los dígitos:

```
Conversión de 13 (decimal) a base 2
  13 / 2 = 6 resto 1
  6 / 2 = 3 resto 0
  3 / 2 = 1 resto 1
  1 / 2 = 0 resto 1
Resultado: 1101
```

El signo se trata aparte: se convierte el valor absoluto y se antepone `-`.

## Leer un número con parte fraccionaria

`Converter.parseRational` separa la parte entera, la fraccionaria y el periodo:

1. **Parte entera**: igual que arriba, con Horner.
2. **Parte fraccionaria**: el dígito *i*-ésimo tras el punto suma `d / base^i`.
3. **Periodo**: si tras `k` dígitos fraccionarios viene un bloque periódico `p` de longitud `n`, cuyo valor en la base es `P`, el periodo suma

   ```
   P / (base^k · (base^n − 1))
   ```

   Es la suma de la serie geométrica `P/base^(k+n) + P/base^(k+2n) + …`. Por ejemplo, `0.1(6)` en base 10 es `1/10 + 6/(10 · 9) = 1/10 + 1/15 = 1/6`:

```
Lectura de '0.1(6)' (con parte fraccionaria) en base 10
  Paso entero: acc=0 * 10 + 0
  Paso fraccionario: se suma 1/(10^1) = 0.1
  Paso periódico: el periodo (6) suma 6/(10^1 * (10^1 - 1)) = 0.0666666666666667…
Resultado (decimal): 0.166666666666667…
```

Gracias a esto, `0.(9)` vale exactamente 1, y un resultado periódico se puede volver a escribir en los campos y obtener el mismo valor.

## Escribir un número con parte fraccionaria y detectar el periodo

`Converter.toBase(Rational, ...)` escribe la parte entera con divisiones sucesivas. Para la fracción `r / den` (con `0 < r < den`), repite:

1. multiplica el resto por la base: `r × base`;
2. el cociente `(r × base) div den` es el siguiente dígito;
3. el nuevo resto es `(r × base) mod den`.

Se detiene cuando:

- **el resto es 0**: la fracción termina;
- **un resto ya apareció**: desde ese punto los dígitos se repiten para siempre. Si el resto apareció por primera vez antes del dígito en la posición *j*, los dígitos desde *j* forman el periodo y se escriben entre paréntesis. Como solo hay `den` restos posibles, esto ocurre siempre en, como mucho, `den` pasos;
- **se alcanza el máximo de dígitos fraccionarios** (20 por defecto, de 1 a 50 en la interfaz): la fracción se **corta**, no se redondea, y la traza lo indica con «Fracción cortada a N dígitos».

Los restos vistos se guardan en un `HashMap<BigInteger, Integer>` (resto → posición del primer dígito que generó).

Ejemplo: 0.1 (decimal) en base 2.

```
Conversión de 0.1 (= 1/10, decimal) a base 2
  ...
  Paso fraccionario: frac*2 = 0.2 -> dígito 0
  Paso fraccionario: frac*2 = 0.4 -> dígito 0
  Paso fraccionario: frac*2 = 0.8 -> dígito 0
  Paso fraccionario: frac*2 = 1.6 -> dígito 1
  Paso fraccionario: frac*2 = 1.2 -> dígito 1
  El resto se repite: los dígitos desde la posición 2 se repiten indefinidamente (periodo 4)
Resultado: 0.0(0011)
```

Los restos son 1/10, 1/5, 2/5, 4/5, 3/5 y de nuevo 1/5. 1/5 apareció antes del segundo dígito, así que el periodo empieza en la posición 2 y tiene 4 dígitos.

Si el periodo no se cierra dentro del máximo de dígitos, no se detecta. Por ejemplo, 1/97 en base 10 tiene un periodo de 96 dígitos, así que con el límite por defecto se muestra cortado a 20 dígitos.

## Operaciones

`Converter.operate(a, baseA, b, baseB, op, baseResultado, ...)`:

1. Si los dos operandos son enteros y la operación no es una división, los lee con `parse`, opera con `BigInteger` y escribe el resultado con divisiones sucesivas.
2. Si alguno tiene parte fraccionaria o periodo, **o la operación es `/`**, los lee con `parseRational` y opera con `Rational`. Así la división es siempre exacta: `1 ÷ 3 = 0.(3)` en lugar de `0`.
3. Una división por cero lanza `CoreError.Arithmetic` con `ErrorKey.DIVISION_BY_ZERO`.

```
Operación: 'FF' (base 16) / '11' (base 2) -> base 10
Lectura de 'FF' (con parte fraccionaria) en base 16
  Paso entero: acc=0 * 16 + 15
  Paso entero: acc=15 * 16 + 15
Resultado (decimal): 255
Lectura de '11' (con parte fraccionaria) en base 2
  ...
Resultado (decimal): 3
  División con fracciones: 255 / 3 = 85
Conversión de 85 (decimal) a base 10
  ...
Resultado: 85
```

`Converter.operate` también admite una división entera (con truncamiento hacia cero) en su rama de enteros. Hoy la interfaz no llega a ella, porque `/` siempre usa fracciones.

## Validación

- `Bases.isValid(texto, base)`: número completo. Admite espacios alrededor, un `-` inicial, como mucho un `.`, dígitos válidos y un periodo cerrado, con al menos un dígito, solo después del punto y al final.
- `Bases.isValidPartial(texto, base)`: texto que se está escribiendo. Además admite el texto vacío, un `-` o un `.` sueltos y un periodo todavía sin cerrar. Lo usa `BaseInputFilter` para rechazar cada pulsación que no podría llevar a un número válido.
