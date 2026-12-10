# AquaSample · Backend

API REST en Spring Boot para registrar, consultar y validar muestras de choritos.
Es el complemento del cliente Android del repositorio y está desplegada en Render.

## Estado actual

| Dato | Valor |
|---|---|
| Framework | Spring Boot 3.5.16 |
| Java | 21 |
| Persistencia | H2 en archivo + Flyway |
| Seguridad | JWT + BCrypt |
| Documentación | springdoc-openapi / Swagger UI |
| Tests | 6 |
| Deploy | https://aquasample-backend.onrender.com/ |
| Health | https://aquasample-backend.onrender.com/api/health |

## Ejecutar localmente

```powershell
# Desde la raíz del repositorio
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat -p backend run
```

| Recurso | URL |
|---|---|
| API | `http://localhost:8080/api/muestras` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| Health | `http://localhost:8080/api/health` |
| H2 Console | `http://localhost:8080/h2-console` |

H2 local: JDBC `jdbc:h2:file:./data/aquasample`, usuario `sa`, sin contraseña.
La consola está deshabilitada en el perfil `prod` de Render.

## Autenticación

```http
POST /api/auth/login
Content-Type: application/json

{"email":"admin@aquasample.cl","password":"admin123"}
```

Respuesta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "id": "USR-003",
  "email": "admin@aquasample.cl",
  "nombre": "Andrea",
  "rolId": 3,
  "expiresInMs": 28800000
}
```

Enviar en las demás rutas:

```http
Authorization: Bearer <token>
```

- `/api/auth/login` y `/api/health` son públicos.
- El resto de `/api/**` exige JWT.
- El secreto se configura con `AQUASAMPLE_JWT_SECRET` (32+ caracteres).
- Un 401 indica token ausente, inválido o expirado.

## Roles

| Rol | ID | Puede |
|---|---|---|
| Operador | 1 | Crear/editar muestras, subir fotos, consultar catálogos |
| Analista | 2 | Todo lo anterior + validar y eliminar muestras |
| Administrador | 3 | Todo + gestionar usuarios y catálogos |

La API responde **403** si el rol no alcanza o el usuario está inactivo.

## Endpoints

### Muestras

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| GET | `/api/muestras` | Lista, incluidos tombstones | JWT |
| GET | `/api/muestras/{id}` | Muestra por ID (`#` como `%23`) | JWT |
| POST | `/api/muestras` | Crea una muestra (201) | JWT |
| PUT | `/api/muestras/{id}` | Actualiza una muestra | JWT |
| PATCH | `/api/muestras/{id}/estado?estado=VALIDADO` | Cambia estado | Analista/Admin |
| DELETE | `/api/muestras/{id}` | Borrado lógico | Analista/Admin |

Estados: `PENDIENTE`, `COMPLETADO`, `VALIDADO`, `RECHAZADO`.
Una muestra nueva nace `PENDIENTE` hasta que el analista la valide.

### Fotos

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/fotos` | Multipart `file`, máximo 10 MB |
| GET | `/api/fotos/{archivo}` | Descarga la imagen con JWT |

Formatos: JPG, JPEG, PNG y WebP. En Render Free el filesystem es efímero.

### Centros

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/centros` | Lista |
| GET | `/api/centros/{id}` | Detalle |
| POST | `/api/centros` | Crea |
| PUT | `/api/centros/{id}` | Actualiza |
| DELETE | `/api/centros/{id}` | Baja lógica |

### Tramos

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/tramos` | Lista |
| GET | `/api/tramos/{id}` | Detalle |
| POST | `/api/tramos` | Crea |
| PUT | `/api/tramos/{id}` | Actualiza |
| DELETE | `/api/tramos/{id}` | Baja lógica |

> Centros y tramos exigen JWT, pero el backend no restringe la mutación por rol;
> la app solo muestra **Catálogos** al administrador. La gestión de usuarios sí
> está limitada a `ADMIN` con `@PreAuthorize`.

### Usuarios

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| GET | `/api/usuarios` | Lista | JWT |
| GET | `/api/usuarios/{id}` | Detalle | JWT |
| POST | `/api/usuarios` | Crea | Admin |
| PATCH | `/api/usuarios/{id}/estado` | Activa/desactiva | Admin |

## Modelo de muestra

Los campos `calibreMatrix`, `fotos` y `tags` se guardan como JSON textual, igual
que en Room. `calibreMatrix` puede venir vacío: el calibre es opcional.

```json
{
  "id": "#M-0009",
  "centroId": 1,
  "operadorId": "USR-001",
  "concesion": "Concesión Dalcahue #104",
  "tren": "Tren 01",
  "linea": "Línea L-09",
  "tramoLongitudCm": "150",
  "conteoManual": 30,
  "calibreMatrix": "[34.0,35.0]",
  "averageCalibre": 34.5,
  "photoCount": 1,
  "fotos": "[\"/api/fotos/uuid.jpg\"]",
  "observaciones": "Muestra de prueba",
  "tags": "[]",
  "estado": "PENDIENTE",
  "sincronizado": false,
  "operatorAlias": "Francisca Rojas"
}
```

## Persistencia y migraciones

- H2 en archivo (`AQUASAMPLE_DB_URL` configurable).
- Flyway con baseline para bases existentes y esquema idempotente.
- `ddl-auto=validate`: Hibernate no crea tablas.
- Datos demo: 3 centros, 3 usuarios y 8 muestras si las tablas están vacías.
- Fotos en `AQUASAMPLE_UPLOAD_DIR` (por defecto `uploads/`).

## Tests

```powershell
.\gradlew.bat -p backend test
```

Incluye:

- `JwtServiceTest`: emisión, validación, expiración y rechazo de tokens.
- `MuestraServiceTest`: creación, duplicados, actualización y estado.

Resultado actual: **6/6 en verde**.

## Docker y Render

```powershell
docker build -t aquasample-backend .
docker run -p 8080:8080 -e AQUASAMPLE_JWT_SECRET=change-me aquasample-backend
```

Render usa el `Dockerfile` y `render.yaml` de la raíz; ver
[`docs/RENDER.md`](../docs/RENDER.md).

## Limitaciones

- Plan Free: cold start de 30–60 s y sin disco persistente.
- H2 y fotos se pierden en cada redeploy sin volumen.
- No hay rate limiting ni refresh tokens.
- No hay CI/CD más allá del auto-deploy de Render.
