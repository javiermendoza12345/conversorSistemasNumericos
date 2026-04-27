

# Conversor de Sistemas Numéricos

Proyecto Java (Swing) para convertir números entre bases, mostrar la traza paso a paso y realizar operaciones entre números en distintas bases (soporta parte fraccionaria).

Características principales
- Conversión entre bases 2..36, incluyendo letras A..Z para dígitos mayores que 9.
- Soporte para números con parte fraccionaria (punto decimal).
- Operaciones aritméticas (+, -, *, /) entre dos números en bases diferentes. La división produce resultado en coma flotante (BigDecimal).
- Interfaz gráfica con validación en tiempo real: solo se pueden escribir dígitos/ letras válidas para la base seleccionada, un único punto decimal y un signo '-' opcional al inicio.
- Muestra paso a paso la conversión (cálculo de la parte entera y fraccionaria) para facilitar el aprendizaje.

Precisión y límites
- Las conversiones de parte fraccionaria generan hasta 20 dígitos en la base destino (ajustable en el código).
- La precisión interna usa BigDecimal con 50 cifras significativas por defecto.

Cómo ejecutar (desde Windows cmd.exe):

1. Ir al directorio del proyecto:

   cd C:\Users\javie\Documents\workspace-spring-tools\ConversorSistemasNumericos

2. Compilar y generar jar con Maven (requiere Maven instalado):

   mvn clean package

3. Ejecutar el jar:

   java -jar target\conversor-bases-1.0-SNAPSHOT.jar

Si no tiene Maven, importe el proyecto en su IDE (Eclipse/IntelliJ) como proyecto Maven y ejecute la clase `MainApp`.

Guía de uso rápida
- Panel superior:
  - Seleccione la base origen (lista izquierda) y la base destino (lista derecha).
  - Escriba el número en el campo "Número". Puede usar letras A..Z según la base.
  - Pulse "Convertir" para ver la traza completa en el panel central.

- Panel derecho (Operaciones):
  - Ingrese A y B en el campo correspondiente.
  - Seleccione la base para A y para B, y la base del resultado.
  - El campo "op" permite elegir +, -, * o /.
  - Pulse "Calcular" para ver la traza de la operación y el resultado en la base elegida.

Validación de entrada
- El editor sólo acepta caracteres válidos según la base seleccionada (p. ej. en base 12 sólo 0-9 y A,B).
- Sólo se permite un punto decimal y un signo negativo inicial.

Personalización y mejoras futuras
- Cambiar el número máximo de dígitos fraccionarios de salida.
- Mejorar la interfaz con resaltado de pasos y avance paso-a-paso.
- Detección y representación de fracciones periódicas.

Licencia
Este proyecto es un ejemplo educativo; si deseas reutilizarlo, puedes hacerlo modificando según tus necesidades.

=======
# conversorSistemasNumericos

