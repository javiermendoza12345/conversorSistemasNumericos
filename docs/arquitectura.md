# Arquitectura

Este documento describe cómo está organizado el código y cómo fluyen los datos de un cálculo, desde el campo de texto hasta la traza. Para el detalle de cada clase y método, consulta el Javadoc (ver [Desarrollo](desarrollo.md#javadoc)).

## Paquetes

```
com.example.conversor
├── MainApp            Punto de entrada: abre la ventana en el hilo de eventos de Swing
├── core               Cálculos, sin Swing ni textos traducidos
├── config             Preferencias y sesión en ~/.conversor.properties
├── history            Historial de cálculos
├── i18n               Idiomas y textos de la interfaz
└── ui                 Ventana y pestañas
    ├── trace          Visor de la traza, paso a paso, leyenda y exportación
    ├── components     Componentes Swing con estilo propio
    ├── icons          Iconos dibujados con Java2D
    └── support        Paleta, fuentes y enlaces de idioma y tema
```

Las dependencias van en un solo sentido: `ui` usa todo lo demás, y `core`, `config`, `history` e `i18n` no dependen de ningún otro paquete del proyecto. Gracias a esto el núcleo se puede probar y reutilizar sin interfaz.

| Paquete | Clases | Responsabilidad |
| --- | --- | --- |
| `core` | `Converter` | Lee números en una base, los escribe en otra y opera con ellos. |
| | `Bases` | Dígitos `0–9`/`A–Z`, validación de números completos y a medio escribir, nombres de las bases. |
| | `Rational` | Fracción exacta con `BigInteger`, siempre reducida y con denominador positivo. |
| | `Trace`, `TraceKey` | Registro de pasos: cada paso es una clave y sus valores. |
| | `CoreError`, `ErrorKey` | Errores con clave y valores. |
| `config` | `Config` | Lectura y escritura de `~/.conversor.properties`. |
| `history` | `History`, `HistoryEntry` | Últimos 50 cálculos, sin duplicados, y su formato de guardado. |
| `i18n` | `Language`, `Messages` | Idioma actual y textos de `i18n/messages*.properties`. |
| `ui` | `MainWindow` | Construye la ventana, guarda y restaura la sesión. |
| | `HeaderBar`, `HelpDialog` | Encabezado (idioma, ayuda, tema) y guía rápida. |
| | `ConversionPanel`, `OperationsPanel`, `HistoryPanel` | Las tres pestañas. |
| | `FractionDigits` | Máximo de dígitos fraccionarios, compartido por Conversión y Operaciones. |
| | `UserError` | Errores de entrada detectados por la interfaz y traducción de los errores del núcleo. |
| `ui.trace` | `TracePanel` | Tarjeta de la traza: botones, controles paso a paso, velocidad y leyenda. |
| | `TracePane` | Muestra las líneas con colores, marca la línea pulsada y revela la traza paso a paso. |
| | `TraceLine` | Traduce los pasos del núcleo a líneas con texto, tipo y posición del dígito. |
| | `TraceExport`, `LegendLayout` | Archivo exportado y disposición adaptable de la leyenda. |

## Flujo de una conversión

```mermaid
sequenceDiagram
    participant U as Usuario
    participant P as ConversionPanel
    participant C as core.Converter
    participant T as TracePanel / TracePane
    participant H as History / Config
    U->>P: Escribe "0.1", bases 10 → 2, pulsa Convertir
    Note over P: BaseInputFilter ya solo dejó escribir dígitos válidos
    P->>P: Bases.isValid(...) o UserError
    P->>C: convert("0.1", 10, 2, trace, 20)
    C-->>P: "0.0(0011)" y la traza con sus pasos
    P->>T: show(trace, "final", resultado)
    T->>T: TraceLine.render(...) en el idioma actual
    P->>P: ResultBox.showResult(...)
    P->>H: history.add(...) → Config.putList("history", ...)
```

1. **Entrada.** `BaseInputFilter` filtra cada pulsación con `Bases.isValidPartial`: solo deja escribir lo que todavía puede llegar a ser un número válido en la base elegida, y pasa las letras a mayúsculas.
2. **Validación.** Al pulsar *Convertir*, el panel comprueba el número completo con `Bases.isValid`. Si falla, lanza un `UserError`. El núcleo valida de nuevo por su cuenta, así que también es seguro llamarlo desde otro código.
3. **Cálculo.** `Converter.convert` usa `BigInteger` si el número es entero y `Rational` si tiene parte fraccionaria o periodo. Cada paso se registra en la `Trace`. Los algoritmos se explican en [Algoritmos](algoritmos.md).
4. **Resultado.** El panel muestra el resultado en su `ResultBox`, pasa la traza al `TracePanel` y añade la entrada al historial (salvo cuando se recalcula al restaurar la sesión, repetir desde el historial o cambiar el máximo de dígitos).
5. **Error.** Cualquier excepción se convierte con `UserError.messageOf` en un `Supplier<String>`, que se muestra en el `ResultBox` y en la traza.

Las operaciones siguen el mismo camino con `OperationsPanel` y `Converter.operate`.

## La traza: del núcleo a la pantalla

El núcleo no guarda texto, sino **pasos**: un `TraceKey` y sus valores como texto. Por ejemplo, `DIVIDE_STEP` con los valores `13, 2, 6, 1`. Cada `TraceKey` tiene:

- su texto en inglés (`"%s / %s = %s rem %s"`), que usan `Trace.steps()` y los tests del núcleo;
- su **papel**: `STAGE` (inicio de una parte del cálculo), `STEP` (un paso) o `RESULT` (valor al que llega una parte);
- el índice del valor que es el **dígito producido** (`digitArg`), o `-1`.

En la interfaz, `TraceLine.render` busca la plantilla `trace.<CLAVE>` del idioma actual. Las plantillas usan argumentos con número (`%1$s`, `%2$s`...), así que cada idioma puede ordenar los valores como necesite. Si falta una plantilla, usa el texto en inglés.

Para resaltar el dígito, `TraceLine.of` envuelve ese valor en dos caracteres de control antes de dar formato, localiza su posición en el texto resultante y luego los quita. Así el dígito se encuentra en cualquier idioma, esté donde esté en la frase.

`TracePane` pinta cada línea según su tipo: etapas en color de acento, pasos con sangría y el dígito en naranja, resultados en verde y el resultado final destacado. Las letras que la fuente monoespaciada no tiene (los caracteres chinos) se pintan con la fuente sans-serif.

### Paso a paso

`TracePane` guarda los índices de las líneas no vacías y cuántas se muestran (`currentStep`, `-1` = traza completa). `TracePanel` maneja los botones, los atajos de teclado y un `javax.swing.Timer` para la reproducción automática: 900 ms por paso a velocidad 1×, dividido por la velocidad elegida.

### Exportar

`TracePanel` pide el archivo con un `JFileChooser`, añade `.txt` si el nombre no tiene extensión, pregunta antes de reemplazar y escribe con `TraceExport.document` + `TraceExport.write`: título, fecha y la traza completa en UTF-8, con los saltos de línea del sistema.

## Errores

| Origen | Tipo | Cómo se traduce |
| --- | --- | --- |
| La interfaz (campos vacíos, número inválido para su base) | `UserError`: clave de `messages*.properties` y un sufijo (por ejemplo la base) | `Messages.get(clave) + sufijo` |
| El núcleo | `CoreError.InvalidInput` (`IllegalArgumentException`) o `CoreError.Arithmetic` (`ArithmeticException`), con un `ErrorKey` y sus valores | Plantilla `error.core.<CLAVE>` con los valores; en inglés si falta |
| Cualquier otra excepción | — | Su mensaje tal cual |

El mensaje en inglés de los errores del núcleo es su `getMessage()`, así que quien use el núcleo sin la interfaz sigue teniendo mensajes legibles.

En la práctica, desde la interfaz solo se llega a la **división por cero**: los demás errores del núcleo los frena antes la validación de los campos y las listas de bases.

## Idioma y tema en caliente

Ni el idioma ni el tema reconstruyen la ventana. En su lugar, cada componente se registra una vez y se vuelve a recorrer el árbol de componentes:

- **Idioma** (`ui.support.Texts`): `bind` (texto), `bindTip` (tooltip) y `bindAllowedChars` (texto seguido de los dígitos válidos de la base) guardan la clave en una *client property* del componente. `bindRefresh` guarda un `Runnable` para textos construidos por código. Al cambiar de idioma, `Messages.setLanguage` carga el nuevo `ResourceBundle` y `Texts.apply` recorre la ventana. Así, la traza (`TracePane.relocalize`) y los errores visibles (`ResultBox`) se escriben de nuevo sin perder el paso actual.
- **Tema** (`ui.support.Themes`): `Palette` contiene los colores del tema actual como campos estáticos. `Themes.fg`/`bg` guardan un `Supplier<Color>` (el *papel* del color) en el componente, y `Themes.restyle` los vuelve a aplicar. Los componentes que se pintan solos leen la paleta al pintar, y los que necesitan algo más implementan `Themeable`.

## Persistencia

Todo se guarda en `~/.conversor.properties` mediante `Config`, que relee el archivo en cada llamada. Si no existe o no se puede leer o escribir, la aplicación sigue funcionando con los valores por defecto.

| Clave | Contenido | Cuándo se guarda |
| --- | --- | --- |
| `language` | `es`, `en`, `pt` o `zh` | Al elegir idioma y al cerrar |
| `theme` | `light` o `dark` | Al cambiar de tema y al cerrar |
| `tab` | `conv`, `op` o `hist` | Al cerrar |
| `conv.value`, `conv.from`, `conv.to`, `conv.computed` | Entrada de Conversión y si había resultado | Al cerrar |
| `op.a`, `op.baseA`, `op.b`, `op.baseB`, `op.operator`, `op.resultBase`, `op.computed` | Entrada de Operaciones y si había resultado | Al cerrar |
| `fraction.digits` | Máximo de dígitos fraccionarios (1–50) | Al cerrar |
| `trace.speed` | `0.5`, `1`, `2` o `4` | Al cerrar |
| `trace.exportDir` | Carpeta de la última exportación | Al cerrar |
| `history.0`, `history.1`, ... | Una entrada por línea, campos separados por tabuladores (`HistoryEntry.encode`) | Cada vez que cambia el historial |

Al abrir, `MainWindow.restoreState` restaura primero el máximo de dígitos, luego la pestaña y las entradas, y recalcula los resultados que había. Recalcula la pestaña activa en último lugar, para que la traza visible sea la suya.
