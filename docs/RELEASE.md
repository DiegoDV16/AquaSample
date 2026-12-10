# APK firmada · AquaSample 1.0.25

**Equipo:** Diego Andrés Soto Barría · Vicente Javier Hernández Pardo

## Archivo entregado

| Dato | Valor |
|---|---|
| Archivo | `dist/AquaSample-1.0.25-release.apk` |
| Tamaño | 22.916.583 bytes |
| `versionName` | 1.0.25 |
| `versionCode` | 26 |
| SHA-256 | `7f2009a868fb6432f340c291bbc4a88275f53e93bb261ca8693f9c7eabdceb48` |

El hash también está en `dist/AquaSample-1.0.25-release.apk.sha256`.

## Firma

- Esquema: **APK Signature Scheme v2**.
- Clave: RSA de 2048 bits.
- Keystore externo: no se versiona.
- `keystore.properties` está en `.gitignore`.

## Contenido de esta versión

- Backend Render por defecto: `https://aquasample-backend.onrender.com/`.
- Migración automática de URLs antiguas a Render.
- Tarjetas de centro con fondo de mar difuminado (PR #13).
- Corrección de conflicto de IDs en sincronización.
- Diagnóstico de conexión y errores visibles.
- Sesión persistente y JWT cifrado.
- 87 pruebas unitarias Android + 6 backend + 6 instrumentadas.

## Verificar el APK

```powershell
Get-FileHash dist\AquaSample-1.0.25-release.apk -Algorithm SHA256
```

Debe coincidir con:

```text
7f2009a868fb6432f340c291bbc4a88275f53e93bb261ca8693f9c7eabdceb48
```

## Instalar

```powershell
adb install -r dist\AquaSample-1.0.25-release.apk
```

O copiar el APK al teléfono y permitir la instalación desde orígenes desconocidos.

## Generar de nuevo

Requisitos: JDK 21+, Android SDK y el keystore externo configurado en
`keystore.properties` (fuera del repositorio).

```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat :app:assembleRelease
```

El APK se genera en:

```text
app/build/outputs/apk/release/app-release.apk
```

## Verificación de firma

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\37.0.0\apksigner.bat" `
  verify --verbose --print-certs dist\AquaSample-1.0.25-release.apk
```

Debe indicar `Verified using v2 scheme: true`.
