# Desarrollo

Guía para compilar, probar y ampliar el proyecto. Para la organización del código, consulta [Arquitectura](arquitectura.md); para los cálculos, [Algoritmos](algoritmos.md).

## Requisitos y compilación

- JDK 11 o superior (el código se compila con `--release 11`).
- Maven 3. El proyecto solo depende de JUnit 5, para los tests.

```sh
mvn clean package      # compila, pasa los tests y crea target/conversor-bases-1.0-SNAPSHOT.jar
mvn test               # solo los tests
java -jar target/conversor-bases-1.0-SNAPSHOT.jar
```

En un IDE, importa el proyecto como proyecto Maven y ejecuta `com.example.conversor.MainApp`.

> En Eclipse o Spring Tools, si `mvn` falla de pronto con errores como *cannot find symbol* en archivos que no has tocado, suele ser porque el IDE está compilando a la vez sobre `target/classes`. Basta con volver a lanzar el comando.

## Tests

Los tests están en `src/test/java`, con la misma estructura de paquetes que el código:

| Test | Qué comprueba |
| --- | --- |
| `core.BasesTest` | Dígitos, validación completa y parcial (incluido el periodo), nombres y rangos de dígitos. |
| `core.ConverterTest` | Conversiones enteras y fraccionarias, periodos al leer y al escribir, límite de dígitos, trazas, operaciones, errores con clave. |
| `core.RationalTest` | Reducción, signo, aritmética y representación decimal. |
| `config.ConfigTest` | Guardado y lectura, listas, archivo ausente (usa un archivo temporal, nunca el del usuario). |
| `history.HistoryTest` | Orden, límite de 50, entradas repetidas, codificación y entradas corruptas. |
| `i18n.MessagesTest` | Los cuatro archivos tienen las mismas claves; carga de cada idioma, espacios y saltos de línea, claves sin traducir. |
| `ui.UserErrorTest` | Los errores cambian de idioma; todos los idiomas tienen cada error del núcleo con todos sus valores. |
| `ui.trace.TraceLineTest` | Tipos de línea, traducción, posición del dígito en todos los idiomas, plantillas completas y coherentes con el inglés del núcleo. |
| `ui.trace.TraceExportTest` | Nombre propuesto, extensión y contenido del archivo exportado. |

Los tests de la interfaz no abren ventanas: prueban la lógica que hay detrás.

## Javadoc

Todas las clases, métodos y constantes están documentados, en inglés como el resto del código. Cada paquete tiene su `package-info.java`. Para generar la documentación HTML en `target/javadoc`:

```sh
javadoc -package -encoding UTF-8 -charset UTF-8 -Xdoclint:all,-missing -d target/javadoc \
        -sourcepath src/main/java -subpackages com.example.conversor
```

Abre `target/javadoc/index.html`. Hace falta un `javadoc` de JDK 16 o superior, porque los comentarios usan la etiqueta `{@return ...}`. `mvn clean` borra la carpeta, así que hay que volver a generarla después.

`-Xdoclint:all,-missing` revisa que los comentarios estén bien escritos, pero no avisa de lo que no está documentado. Para comprobar que no falta documentación, cambia esa opción por `-Xdoclint:all`. Los únicos avisos que quedan son de campos privados de componentes Swing (unos 60): `javadoc` los pide porque esos componentes son serializables, pero la aplicación no los serializa nunca.

## Convenciones

- Código y comentarios en inglés; textos de la interfaz y documentación del proyecto en español.
- Comentarios Javadoc breves: qué hace o qué representa, no cómo. Los comentarios de línea explican el *porqué* de lo que no es evidente.
- El núcleo (`core`) no usa Swing ni `Messages`. Lo que se muestra al usuario sale de claves (`TraceKey`, `ErrorKey`) que la interfaz traduce.
- Ningún texto visible se escribe en el código: se enlaza con `Texts.bind`/`bindTip`/`bindRefresh` a una clave de `messages*.properties`.
- Ningún color se escribe en el código: se usa un papel de `Palette` mediante `Themes.fg`/`bg`, o se lee la paleta al pintar.

## Recetas

### Añadir o cambiar un texto de la interfaz

1. Añade la clave a los cuatro archivos de `src/main/resources/i18n/`: `messages.properties` (español), `messages_en.properties`, `messages_pt.properties` y `messages_zh.properties`. Los archivos están en UTF-8.
2. Enlaza el componente con `Texts.bind(componente, "clave")` (o `bindTip` para el tooltip).

`MessagesTest` falla si una clave falta en algún archivo.

### Añadir un idioma

1. Añade un valor a `i18n.Language` con su código y su nombre en ese idioma, por ejemplo `FR("fr", "Français")`.
2. Crea `messages_fr.properties` con todas las claves.
3. Añade el nuevo archivo a la lista de `MessagesTest.everyLanguageFileHasTheSameKeys`.

El selector del encabezado lista automáticamente todos los valores de `Language`. Si el idioma usa caracteres que Consolas no tiene, `TracePane` ya los pinta con la fuente sans-serif.

### Añadir un tipo de línea a la traza

1. Añade un valor a `core.TraceKey` con su texto en inglés (`%s` para cada valor), su papel (`STAGE`, `STEP` o `RESULT`) y, si produce un dígito, el índice de ese valor.
2. Regístralo desde `Converter` con `trace.add(TraceKey.NUEVO, valor1, valor2, ...)`.
3. Añade `trace.NUEVO` a los cuatro idiomas, con argumentos numerados (`%1$s`, `%2$s`...) en el orden que necesite cada idioma.

`TraceLineTest` comprueba que todos los idiomas tienen la plantilla, que usa todos los valores, que el dígito se encuentra y que la versión inglesa coincide con la del núcleo.

### Añadir un error del núcleo

1. Añade un valor a `core.ErrorKey` con su texto en inglés.
2. Lánzalo con `throw new CoreError.InvalidInput(ErrorKey.NUEVO, valores...)`, o con `CoreError.Arithmetic` si es un error aritmético.
3. Añade `error.core.NUEVO` a los cuatro idiomas.

`UserErrorTest` comprueba que todos los idiomas lo tienen con todos sus valores.

### Añadir un color

1. Añade el campo a `ui.support.Palette` y dale valor en las dos ramas de `load` (oscuro y claro).
2. Úsalo con `Themes.fg(componente, () -> NUEVO)` o leyéndolo en `paintComponent`, para que siga los cambios de tema.

### Guardar un ajuste nuevo

Añádelo en el `saveState` del panel que lo posee (o en `MainWindow.saveState`) y léelo en el `restoreState` correspondiente. Todo se guarda de una vez con `Config.putAll` al cerrar la ventana. Si el ajuste debe guardarse al momento, usa `Config.put`. Documenta la clave en la tabla de [Arquitectura](arquitectura.md#persistencia).
