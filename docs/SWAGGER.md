# Swagger y OpenAPI

## Backend público (Render)

| Recurso | URL |
|---|---|
| Swagger UI | https://aquasample-backend.onrender.com/swagger-ui.html |
| OpenAPI JSON | https://aquasample-backend.onrender.com/v3/api-docs |
| Health | https://aquasample-backend.onrender.com/api/health |

Render Free puede tardar 30–60 s en despertar. Abre `/api/health` antes de la
demo y espera el `200`.

## Local

```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat -p backend run
```

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| Health | `http://localhost:8080/api/health` |

El snapshot del contrato está en [`openapi.json`](openapi.json); sirve para
revisar la API sin levantar el backend.

## Autenticación

1. Ejecuta `POST /api/auth/login`:

```json
{ "email": "admin@aquasample.cl", "password": "admin123" }
```

2. Copia el `token`.
3. En `curl`:

```powershell
curl.exe -H "Authorization: Bearer TU_TOKEN" `
  https://aquasample-backend.onrender.com/api/muestras
```

Swagger UI incluye el botón **Authorize** con esquema Bearer JWT.

1. Ejecuta `POST /api/auth/login` y copia el `token`.
2. Pulsa **Authorize**.
3. Pega el token **sin** la palabra `Bearer`.
4. Pulsa **Authorize** y luego **Close**.
5. Ya puedes ejecutar `GET /api/usuarios` o cualquier ruta protegida.

También puedes usar `curl`:

## Flujo recomendado para la defensa

1. Abrir `/api/health` y mostrar `{"status":"ok"}`.
2. Abrir Swagger y mostrar las etiquetas:
   - Fotos
   - Usuarios
   - Muestras
   - Centros
   - Tramos
3. Ejecutar un `GET /api/muestras` con `curl` y token.
4. Mostrar el mismo dato en la app Android.
5. Explicar que las fotos se sirven con JWT.

## Problemas comunes

| Síntoma | Causa |
|---|---|
| 503 “Application loading” | Render dormido; esperar |
| 401 | Falta token o expiró |
| 403 | Rol insuficiente |
| 404 en `/` | La raíz no existe; usar `/swagger-ui.html` |
| Datos desaparecen | Plan Free sin disco persistente |
