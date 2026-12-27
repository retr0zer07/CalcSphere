# CalcSphere

Calculadora Android nativa, rápida y personalizable construida con Kotlin y Jetpack Compose.

## Funciones

- Calculadora con operaciones, paréntesis, porcentajes y sumatoria acumulada.
- Historial local de hasta 100 resultados.
- Conversión de divisas mediante tasas manuales y sin conexión.
- IVA: añadir o desglosar.
- Conversión entre binario, octal, decimal y hexadecimal.
- Conversión de área, volumen, masa, longitud, tiempo, temperatura, fuerza,
  energía, potencia, presión, velocidad y tamaño de datos.
- Búsqueda global y menú lateral.
- Herramienta inicial configurable, precisión decimal, separadores, notación
  científica, tema oscuro, color de acento y pantalla siempre encendida.
- Sin anuncios, permisos de red, telemetría ni servicios externos.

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

Para generar una versión de publicación, configura tu almacén de claves y ejecuta:

```powershell
.\gradlew.bat assembleRelease
```

## Publicación en GitHub

Cada tag con formato `v*` ejecuta el workflow de release, crea una publicación
de GitHub y adjunta automáticamente el APK de depuración. El workflow de CI
valida las pruebas y el ensamblado con cada push o pull request.

## Privacidad

CalcSphere guarda historial, preferencias y tasa manual en almacenamiento
privado de la app. No recopila datos personales y no requiere Internet.

## Licencia

[MIT](LICENSE)