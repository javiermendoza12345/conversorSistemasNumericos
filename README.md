# Conversor de Sistemas Numéricos

Aplicación de escritorio en Java (Swing) para convertir números entre bases 2 a 36, ver la traza paso a paso de cada cálculo y operar con números escritos en bases distintas. Soporta parte fraccionaria, modo claro/oscuro y cuatro idiomas.

![Conversión en modo claro](docs/capturas/claro-conversion.png)

## Capturas

| Modo oscuro — Conversión | Modo oscuro — Operaciones |
| --- | --- |
| ![Conversión en modo oscuro](docs/capturas/oscuro-conversion.png) | ![Operaciones en modo oscuro](docs/capturas/oscuro-operaciones.png) |

## Características

- **Conversión entre bases 2..36**, usando las letras A..Z para dígitos mayores que 9. Las bases comunes muestran su nombre (Binario, Octal, Decimal, Hexadecimal).
- **Parte fraccionaria** con punto decimal (por ejemplo `101101.1`₂ → `2D.8`₁₆).
- **Operaciones** (+, −, ×, ÷) entre dos números en bases diferentes, con el resultado en la base que elijas. La división se calcula con `BigDecimal`.
- **Traza paso a paso** de cada conversión u operación (parte entera y fraccionaria), pensada para aprender el procedimiento.
- **Validación en tiempo real**: los campos solo aceptan los dígitos válidos para la base seleccionada, un único punto decimal y un signo `-` opcional al inicio. Bajo cada campo se indica qué caracteres se permiten.
- **Interfaz moderna**:
  - Pestañas para Conversión y Operaciones, con la traza siempre visible a la derecha.
  - El resultado aparece en la propia tarjeta, con botón para copiarlo.
  - Botón ⇄ para intercambiar las bases y reutilizar el resultado como nueva entrada.
  - Modo claro y oscuro, que se cambian con el botón de luna/sol del encabezado.
- **Idiomas**: español, inglés, portugués y chino. El idioma y el tema se recuerdan entre sesiones (en `~/.conversor.properties`).

## Requisitos

- Java 11 o superior.
- Maven, para compilar desde la línea de comandos (opcional si usas un IDE).

## Cómo ejecutar

Desde la carpeta del proyecto:

```sh
mvn clean package
java -jar target/conversor-bases-1.0-SNAPSHOT.jar
```

Si no tienes Maven, importa el proyecto en tu IDE (Eclipse, Spring Tools o IntelliJ) como proyecto Maven y ejecuta la clase `MainApp`.

## Guía de uso

**Conversión**
1. Escribe el número en el campo **Número**.
2. Elige la **Base origen** y la **Base destino**.
3. Pulsa **Convertir** o Enter. El resultado aparece debajo y la traza completa a la derecha.
4. Con el botón ⇄ se intercambian las bases y el último resultado pasa a ser la nueva entrada.

**Operaciones**
1. Escribe **A** y **B** y elige la base de cada uno.
2. Selecciona la operación (+, −, ×, ÷) y la **Base del resultado**.
3. Pulsa **Calcular** o Enter en cualquiera de los dos campos.

**Encabezado**
- **Idioma**: cambia el idioma de toda la interfaz.
- **Ayuda** (o F1): muestra una guía rápida.
- **Luna/sol**: alterna entre modo claro y oscuro.

En la traza, los botones **Copiar** y **Limpiar** copian el texto al portapapeles o lo borran.

## Precisión y límites

- La parte fraccionaria se convierte con hasta 20 dígitos en la base destino (ajustable en el código).
- Los cálculos internos usan `BigDecimal` con 50 cifras significativas.

## Mejoras futuras

- Permitir configurar el número máximo de dígitos fraccionarios.
- Resaltar los pasos de la traza y permitir avanzar paso a paso.
- Detectar y representar fracciones periódicas.

## Licencia

Distribuido bajo la licencia Apache 2.0. Consulta el archivo [LICENSE](LICENSE).
