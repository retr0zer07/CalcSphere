# CalcSphere

<p align="center">
  <img src="docs/calcsphere-cover.png" alt="Logo de CalcSphere" width="900">
</p>

Calculadora Android nativa, rápida y personalizable construida con Kotlin y Jetpack Compose.

## Funciones

- Calculadora con operaciones, paréntesis, porcentajes y teclado táctil.
- Display editable con cursor para insertar o borrar en cualquier posición.
- Historial independiente por módulo, de hasta 100 resultados en cada uno, además
  de los fijados. Cada resultado admite un título y el borrado pide confirmación.
- Conversión de 161 divisas, con buscador y la tasa diaria más reciente.
- IVA: añadir o desglosar.
- Conversión entre binario, octal, decimal y hexadecimal.
- Conversión de área, volumen, masa, longitud, tiempo, temperatura, fuerza,
  energía, potencia, presión, velocidad y tamaño de datos.
- Búsqueda de categorías dentro de Unidades y menú lateral visual.
- Herramienta inicial configurable, precisión decimal, separadores, notación
  científica, tema oscuro, cuatro paletas de color y pantalla siempre encendida.
- Diseño violeta inicial con teclado anclado abajo, iconos Material y tarjetas redondeadas.
- Sin anuncios ni telemetría. Solo Divisas usa Internet para solicitar tasas.

## Requisitos

- Android Studio Ladybug o posterior.
- JDK 17.
- Android SDK 35.

## Compilar

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```

El APK queda en `app\build\outputs\apk\debug\`.

## Prototipo visual

La propuesta interactiva de interfaz está en `design\index.html`. Se puede abrir
directamente en un navegador moderno, sin instalar dependencias ni iniciar un
servidor. Android seguirá usando la interfaz anterior hasta que se apruebe este
prototipo y se implemente sobre Compose.

Para generar una versión de publicación, configura tu almacén de claves y ejecuta:

```powershell
.\gradlew.bat assembleRelease
```

## Publicación en GitHub

Cada tag con formato `v*` ejecuta el workflow de release, crea una publicación
de GitHub y adjunta automáticamente el APK de depuración. El workflow de CI
valida las pruebas y el ensamblado con cada push o pull request.

## Privacidad

CalcSphere guarda cada historial y las preferencias en almacenamiento privado
de la app. En Divisas se descarga la tabla completa de tasas de Frankfurter; las
monedas elegidas, el importe, los cálculos y el historial no se envían.

## Licencia

[MIT](LICENSE)