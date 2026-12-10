# Changelog de AquaSample

Historial de versiones relevantes del APK y del backend.

## 1.0.28 — 10/12/2026

- Calibre **opcional**: se puede guardar sin mediciones.
- PDF/CSV muestran “Sin calibre” o “—” cuando no hay promedio.
- Se actualizan README, API, backend, diseño, sync y verificación.

## 1.0.27 — 10/12/2026

- Corrige el cierre al **exportar respaldo**.
- `FileProvider` incluye `cache/respaldos/`.
- Si compartir falla, se muestra un aviso en vez de cerrar la app.

## 1.0.26 — 10/12/2026

- PDF de muestra incluye **todas las fotos**, una página por evidencia.
- PDF consolidado agrega anexo fotográfico.
- Encabezado “Foto X/N” en cada página.

## 1.0.25 — 10/12/2026

- Integra el PR #13 del compañero: tarjetas de centro con fondo de mar.
- Incluye `bg_mar_1` a `bg_mar_4`.
- Release firmada con Render por defecto.

## 1.0.24 — 25/11/2026

- La app apunta por defecto a `https://aquasample-backend.onrender.com/`.
- Migración automática desde localhost, IP LAN, túneles `trycloudflare` y Serveo.
- Botón **Probar conexión** valida health + sesión.

## 1.0.23 — 23/11/2026

- Resuelve colisiones de ID: si el ID pertenece a otra muestra, se reasigna uno libre.
- Evita sobrescribir muestras demo del backend.

## 1.0.22 — 23/11/2026

- “Probar conexión” guarda la URL si health y sesión son válidos.
- Guarda y sincroniza con un solo paso.

## 1.0.21 — 23/11/2026

- Diagnóstico visible de sincronización.
- Aviso si la URL es localhost.
- Motivo del fallo debajo de la tarjeta de pendientes.

## 1.0.20 — 23/11/2026

- Pruebas de ViewModels de historial y detalle con repositorios falsos.
- Cobertura por capa y reporte actualizado.

## 1.0.19 — 23/11/2026

- JWT cifrado con Android Keystore.
- Contraseñas locales PBKDF2-HMAC-SHA256.

## 1.0.18 — 23/11/2026

- Sesión persistente entre cierres.
- Cierre automático y aviso ante 401.

## 1.0.17 — 23/11/2026

- Índice de condición en detalle y PDF.
- Ensayo de modificación en vivo.

## 1.0.16 — 23/11/2026

- Backend con JWT y BCrypt.
- Flyway, roles y Swagger.
