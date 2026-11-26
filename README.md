# MiBotiquín CLP

Billetera de boletas y códigos de retiro para Chile.
Aplicación Android 100% Kotlin + Jetpack Compose (Material 3), MVVM + Repository.

## Características
- Registro de **recetas** con 1 a N medicamentos; cada línea incluye presentación, ciclo de retiro, día de corte y su boleta (foto, código y fecha).
- Lectura offline de boletas y envases con ML Kit (modelos empaquetados): códigos de barras, fechas, montos CLP y sugerencia de medicamento contrastada con `assets/diccionario_predictor.json`.
- Aprendizaje local código de barras → medicamento (Room), sin servicios externos.
- Modo Caja con código ZXing a pantalla completa, brillo al 100% y zoom de la boleta.
- Alarmas exactas con notificación preventiva (3 días antes) y el día del retiro, reprogramadas tras reiniciar.
- Respaldo/importación ZIP (base de datos + fotos) mediante SAF.
- AdMob solo con IDs de prueba oficiales de Google y toggle Pro (sin anuncios) en DataStore.

## Compilación
Requiere JDK 17, Android SDK con plataforma `android-37.0` y Build-Tools `36.0.0`/`37.0.0`.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

> `local.properties` no se versiona. Gradle Wrapper 9.6.0 + AGP 9.5.2 (Kotlin integrado en AGP).

## GitHub Actions
- **APK** (`.github/workflows/apk.yml`): lint, tests y APK debug como artifact en cada push a `main`.
- **Verificar** (`.github/workflows/verificar.yml`): verificación + AAB firmado de release al ejecutarlo manualmente (`Run workflow`).

Para el AAB firmado configura estos secretos en el repositorio:

| Secreto | Descripción |
| --- | --- |
| `UPLOAD_KEYSTORE_BASE64` | Keystore de upload en Base64 |
| `UPLOAD_STORE_PASSWORD` | Password del keystore |
| `UPLOAD_KEY_ALIAS` | Alias de la clave |
| `UPLOAD_KEY_PASSWORD` | Password de la clave |

Si los secretos no existen, el workflow avisa y omite el AAB (la app solo usa IDs de prueba de AdMob).

## Aviso legal
Esta aplicación es una herramienta personal de organización de compras y recordatorios; no constituye consejo médico ni reemplaza la receta emitida por un profesional de la salud.
