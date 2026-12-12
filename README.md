# Conversor de Sistemas Numéricos

Aplicación de escritorio en Java (Swing) para convertir números entre bases 2 a 36, ver la traza paso a paso de cada cálculo y operar con números escritos en bases distintas. Soporta parte fraccionaria, modo claro/oscuro y cuatro idiomas.

![Conversión en modo claro](docs/capturas/claro-conversion.png)

## Capturas

| Modo oscuro — Conversión | Modo oscuro — Operaciones |
| --- | --- |
| ![Conversión en modo oscuro](docs/capturas/oscuro-conversion.png) | ![Operaciones en modo oscuro](docs/capturas/oscuro-operaciones.png) |

| Historial | Fracción periódica |
| --- | --- |
| ![Historial en modo oscuro](docs/capturas/oscuro-historial.png) | ![1 ÷ 7 = 0.(142857) en modo claro](docs/capturas/claro-periodica.png) |

## Características

- **Conversión entre bases 2..36**, usando las letras A..Z para dígitos mayores que 9. Las bases comunes muestran su nombre (Binario, Octal, Decimal, Hexadecimal).
- **Parte fraccionaria** con punto decimal (por ejemplo `101101.1`₂ → `2D.8`₁₆) y un **máximo de dígitos fraccionarios configurable** (de 1 a 50, 20 por defecto).
- **Fracciones periódicas**: se detectan y el periodo se escribe entre paréntesis (`1 ÷ 3` = `0.(3)`, `0.1`₁₀ → `0.0(0011)`₂). También se pueden escribir así en los campos, por ejemplo `0.1(6)`.
- **Operaciones** (+, −, ×, ÷) entre dos números en bases diferentes, con el resultado en la base que elijas. Los cálculos con parte fraccionaria y las divisiones usan fracciones exactas.
- **Traza paso a paso** de cada conversión u operación (parte entera y fraccionaria), pensada para aprender el procedimiento. La traza resalta cada tipo de línea:
  - las **etapas** del cálculo en color de acento;
  - los **pasos** con sangría, con el **dígito que produce cada paso** en naranja (`resto 13`, `-> dígito 8`, `+ 1`);
  - los **resultados** en verde, y el resultado final destacado.

  Al hacer clic en una línea queda marcada, para seguir el cálculo con más facilidad.
- **Exportar la traza** a un archivo de texto (`.txt`, UTF-8) con el título, la fecha y todos los pasos.
- **Modo paso a paso**: la traza puede revelarse línea por línea, manualmente o en reproducción automática a velocidad ajustable (0.5×, 1×, 2× o 4×), con un contador "Paso N de M".
- **Validación en tiempo real**: los campos solo aceptan los dígitos válidos para la base seleccionada, un único punto decimal, un signo `-` opcional al inicio y un periodo entre paréntesis al final de la parte fraccionaria. Bajo cada campo se indica qué caracteres se permiten.
- **Historial** de las últimas 50 conversiones y operaciones, con su hora. Al hacer clic en una entrada se repite el cálculo.
- **Sesión guardada**: al cerrar la ventana se recuerdan la pestaña, los números, las bases, la operación, el máximo de dígitos fraccionarios, la velocidad de reproducción, la carpeta de la última exportación, el idioma y el tema. Al volver a abrir se restauran y, si había resultados, se recalculan.
- **Interfaz moderna**:
  - Pestañas para Conversión, Operaciones e Historial, con la traza siempre visible a la derecha.
  - El resultado aparece en la propia tarjeta, con botón para copiarlo.
  - Botón ⇄ para intercambiar las bases y reutilizar el resultado como nueva entrada.
  - Modo claro y oscuro, que se cambian con el botón de luna/sol del encabezado.
- **Idiomas**: español, inglés, portugués y chino. También la traza y los mensajes de error se muestran en el idioma elegido; al cambiarlo, la traza visible se reescribe sin perder el paso en el que estabas.

La configuración, la sesión y el historial se guardan en `~/.conversor.properties`.

## Requisitos

- Java 11 o superior.
- Maven, para compilar desde la línea de comandos (opcional si usas un IDE).

## Cómo ejecutar

Desde la carpeta del proyecto:

```sh
mvn clean package
java -jar target/conversor-bases-1.0-SNAPSHOT.jar
```

Si no tienes Maven, importa el proyecto en tu IDE (Eclipse, Spring Tools o IntelliJ) como proyecto Maven y ejecuta la clase `com.example.conversor.MainApp`.

Para ejecutar solo los tests:

```sh
mvn test
```

## Estructura del proyecto

```
src/main/java/com/example/conversor/
├── MainApp.java          Punto de entrada
├── core/                 Lógica sin interfaz: conversiones, operaciones y traza
│   ├── Converter.java
│   ├── Bases.java        Dígitos, validación y descripción de cada base
│   ├── Rational.java     Fracción exacta para la parte fraccionaria
│   ├── Trace.java        Pasos del cálculo, cada uno con su tipo y sus valores
│   ├── TraceKey.java     Tipos de línea de la traza y su texto en inglés
│   ├── CoreError.java    Errores del núcleo, con su clave y sus valores
│   └── ErrorKey.java     Tipos de error y su texto en inglés
├── config/Config.java    Preferencias, sesión e historial guardados
├── history/              Historial de conversiones y operaciones
├── i18n/                 Idiomas y textos traducidos
└── ui/
    ├── MainWindow.java   Ventana: encabezado, pestañas y traza
    ├── HeaderBar.java, HelpDialog.java
    ├── ConversionPanel.java, OperationsPanel.java, HistoryPanel.java
    ├── trace/            Visor de la traza, resaltado y modo paso a paso
    ├── components/       Botones, tarjetas, campos y combos con estilo propio
    ├── icons/            Iconos dibujados con Java2D
    └── support/          Paleta de colores, fuentes, cambio de tema y de idioma
src/main/resources/i18n/  Textos de la interfaz (messages_*.properties)
src/test/java/            Tests JUnit 5
```

Para añadir o corregir un texto basta con editar los archivos `messages*.properties`; `messages.properties` contiene el español.

## Documentación técnica

- [Arquitectura](docs/arquitectura.md): paquetes, flujo de un cálculo, traza traducible, errores, cambio de idioma y tema, y datos guardados.
- [Algoritmos](docs/algoritmos.md): lectura y escritura en cada base, fracciones exactas, detección del periodo y operaciones.
- [Desarrollo](docs/desarrollo.md): compilación, tests, Javadoc, convenciones y cómo añadir textos, idiomas, líneas de traza, errores o colores.

El código está documentado con Javadoc (en inglés). Puedes generarlo con el comando de [Desarrollo](docs/desarrollo.md#javadoc).

## Guía de uso

**Conversión**
1. Escribe el número en el campo **Número**.
2. Elige la **Base origen** y la **Base destino**.
3. Si lo necesitas, ajusta **Máx. dígitos fraccionarios** con − y +.
4. Pulsa **Convertir** o Enter. El resultado aparece debajo y la traza completa a la derecha.
5. Con el botón ⇄ se intercambian las bases y el último resultado pasa a ser la nueva entrada.

**Operaciones**
1. Escribe **A** y **B** y elige la base de cada uno.
2. Selecciona la operación (+, −, ×, ÷), la **Base del resultado** y, si lo necesitas, el **Máx. dígitos fraccionarios**.
3. Pulsa **Calcular** o Enter en cualquiera de los dos campos.

**Historial**
1. La pestaña **Historial** muestra las conversiones y operaciones correctas, de la más reciente a la más antigua.
2. Haz clic en una entrada para cargarla en su pestaña y repetir el cálculo. Si repites un cálculo, sube al primer lugar en lugar de duplicarse.
3. **Borrar historial** lo vacía.

**Encabezado**
- **Idioma**: cambia el idioma de toda la interfaz.
- **Ayuda** (o F1): muestra una guía rápida.
- **Luna/sol**: alterna entre modo claro y oscuro.

**Traza**
- La leyenda al pie explica los colores: Etapa, Dígito obtenido y Resultado.
- Haz clic en cualquier línea para marcarla mientras sigues el cálculo.
- La traza está en el idioma de la interfaz. Si cambias de idioma, se reescribe al momento, también a mitad del paso a paso.
- **Copiar** copia la traza completa como texto plano al portapapeles y **Limpiar** la borra.
- **Exportar** guarda la traza completa en un archivo de texto. Propone un nombre con la fecha (por ejemplo `traza-20261211-1344.txt`), añade `.txt` si escribes el nombre sin extensión y pregunta antes de reemplazar un archivo existente. El archivo empieza con el título de la aplicación y la fecha, seguido de todos los pasos, aunque se esté viendo paso a paso. La próxima vez se abre en la misma carpeta.

**Paso a paso**

Tras convertir o calcular se ve la traza completa. Con los controles bajo la traza puedes recorrerla paso a paso: las líneas aparecen de una en una y la actual queda marcada.

| Control | Atajo (con la traza enfocada) | Acción |
| --- | --- | --- |
| ⏮ | Inicio | Ir al primer paso |
| ◀ | ← | Paso anterior |
| ▶ / ⏸ | Espacio | Reproducir automáticamente o pausar |
| ▶ | → | Paso siguiente |
| Ver todo | Fin | Mostrar la traza completa |

Con el selector **Velocidad** (0.5×, 1×, 2×, 4×) eliges cuánto tarda cada paso en la reproducción automática: 1× equivale a 0.9 s por paso. El cambio se aplica al instante, incluso durante la reproducción, y la velocidad elegida se recuerda entre sesiones.

## Precisión y límites

- La parte fraccionaria del resultado tiene como máximo los dígitos indicados en **Máx. dígitos fraccionarios** (20 por defecto, de 1 a 50). El valor es el mismo en Conversión y Operaciones; si hay un resultado a la vista, se recalcula al cambiarlo.
- Los números con parte fraccionaria se representan como fracciones exactas (numerador y denominador con `BigInteger`), así que no hay errores de redondeo internos.
- Al convertir la parte fraccionaria se multiplica el resto por la base; si un resto se repite, los dígitos desde su primera aparición forman el periodo y se escriben entre paréntesis. La traza lo indica con una línea como «El resto se repite: los dígitos desde la posición N se repiten indefinidamente (periodo P)».
- Si la fracción no termina ni completa su periodo dentro del límite, se corta (no se redondea) y la traza lo indica con «Fracción cortada a N dígitos». Ocurre con periodos muy largos, como el de 1/97 (96 dígitos).
- En los campos, el periodo va al final de la parte fraccionaria y entre paréntesis: `0.(3)`, `-1.0(0011)`.
- En la traza, los valores que no terminan se muestran con 15 cifras seguidas de "…" y su fracción exacta, por ejemplo `(= 1/6)`.

## Licencia

Distribuido bajo la licencia Apache 2.0. Consulta el archivo [LICENSE](LICENSE).
