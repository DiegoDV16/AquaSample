# API AquaSample

Backend público en Render:

```text
https://aquasample-backend.onrender.com/
```

| Recurso | URL |
|---|---|
| Health | https://aquasample-backend.onrender.com/api/health |
| Swagger UI | https://aquasample-backend.onrender.com/swagger-ui.html |
| OpenAPI JSON | https://aquasample-backend.onrender.com/v3/api-docs |
| Base local | `http://localhost:8080` |

## Autenticación

```http
POST /api/auth/login
Content-Type: application/json

{"email":"operador@aquasample.cl","password":"operador123"}
```

Respuesta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "id": "USR-001",
  "email": "operador@aquasample.cl",
  "nombre": "Francisca",
  "rolId": 1,
  "expiresInMs": 28800000
}
```

Enviar el token en las demás rutas:

```http
Authorization: Bearer <token>
```

- `/api/auth/login` y `/api/health` son públicos.
- El resto exige JWT.
- Un **401** indica token ausente, inválido o expirado.
- El secreto se configura con `AQUASAMPLE_JWT_SECRET` (32+ caracteres).
- El token dura 8 horas; la app cierra sesión al recibir 401.

## Endpoints

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| POST | `/api/auth/login` | Login y JWT | Público |
| GET | `/api/health` | Health check | Público |
| GET | `/api/muestras` | Lista muestras, incluidos tombstones | JWT |
| GET | `/api/muestras/{id}` | Muestra por ID | JWT |
| POST | `/api/muestras` | Crea muestra | JWT |
| PUT | `/api/muestras/{id}` | Actualiza muestra | JWT |
| PATCH | `/api/muestras/{id}/estado?estado=VALIDADO` | Cambia estado | Analista/Admin |
| DELETE | `/api/muestras/{id}` | Borrado lógico | Analista/Admin |
| POST | `/api/fotos` | Sube foto multipart | JWT |
| GET | `/api/fotos/{archivo}` | Descarga foto | JWT |
| GET | `/api/centros` | Lista centros | JWT |
| GET | `/api/centros/{id}` | Detalle de centro | JWT |
| POST | `/api/centros` | Crea centro | JWT* |
| PUT | `/api/centros/{id}` | Actualiza centro | JWT* |
| DELETE | `/api/centros/{id}` | Baja lógica | JWT* |
| GET | `/api/tramos` | Lista tramos | JWT |
| GET | `/api/tramos/{id}` | Detalle de tramo | JWT |
| POST | `/api/tramos` | Crea tramo | JWT* |
| PUT | `/api/tramos/{id}` | Actualiza tramo | JWT* |
| DELETE | `/api/tramos/{id}` | Baja lógica | JWT* |
| GET | `/api/usuarios` | Lista usuarios | JWT |
| GET | `/api/usuarios/{id}` | Detalle de usuario | JWT |
| POST | `/api/usuarios` | Crea usuario | Admin |
| PATCH | `/api/usuarios/{id}/estado` | Activa/desactiva | Admin |

El ID de muestra incluye `#`, por lo que en una URL se envía como `%23`:
`/api/muestras/%23M-0001`.

## Estados de una muestra

| Estado | Significado |
|---|---|
| `PENDIENTE` | Registrada, esperando validación |
| `COMPLETADO` | Operador terminó el registro |
| `VALIDADO` | Analista/admin aprobó |
| `RECHAZADO` | Analista/admin rechazó |

`PENDIENTE` es un estado de **validación**, no de sincronización. Una muestra
puede estar sincronizada y seguir `PENDIENTE` hasta que la validen.

## Permisos

- **Operador:** crear/editar muestras, subir fotos, consultar catálogos.
- **Analista:** todo lo anterior + validar y eliminar muestras.
- **Admin:** todo + gestionar usuarios y catálogos.

\* Centros y tramos exigen JWT, pero el backend no limita la mutación por rol;
la app solo muestra **Catálogos** al administrador. La gestión de usuarios sí está
restringida a ADMIN con @PreAuthorize.

La API responde **403** si el rol no alcanza o el usuario está inactivo.

## Ejemplo con curl

```powershell
$body = '{"email":"admin@aquasample.cl","password":"admin123"}'
$body | Set-Content login.json -Encoding utf8

$login = curl.exe -s -X POST -H "Content-Type: application/json" `
  --data-binary '@login.json' `
  https://aquasample-backend.onrender.com/api/auth/login | ConvertFrom-Json

curl.exe -H "Authorization: Bearer $($login.token)" `
  https://aquasample-backend.onrender.com/api/muestras
```

## Muestra con calibre opcional

`calibreMatrix` puede ir vacío y `averageCalibre` en `0`. La app y el PDF lo
muestran como “Sin calibre”.

```json
{
  "id": "#M-0100",
  "centroId": 1,
  "tren": "Tren 01",
  "linea": "L-01",
  "tramoLongitudCm": "150",
  "conteoManual": 25,
  "calibreMatrix": "[]",
  "averageCalibre": 0,
  "fotos": "[]",
  "estado": "PENDIENTE",
  "sincronizado": false,
  "operatorAlias": "Operador"
}
```

## Códigos de error

| Código | Significado |
|---|---|
| 400 | Datos inválidos o JSON mal formado |
| 401 | Sin token, token expirado o credenciales incorrectas |
| 403 | Rol insuficiente o usuario inactivo |
| 404 | Recurso inexistente |
| 409 | ID de muestra duplicado |
| 413 | Foto mayor a 10 MB |
| 500 | Error interno |

## OpenAPI

- Contrato snapshot: [`openapi.json`](openapi.json)
- Colección Postman: [`../postman/`](../postman/)
- Guía Swagger: [`SWAGGER.md`](SWAGGER.md)
