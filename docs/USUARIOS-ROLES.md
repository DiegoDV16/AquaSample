# Usuarios, roles y vistas

Documento de referencia para la defensa y para probar la app.

## Usuarios demo

| Rol | Nombre | Correo | Contraseña | ID |
|---|---|---|---|---|
| Operador | Francisca Rojas Soto | `operador@aquasample.cl` | `operador123` | `USR-001` |
| Analista | Mateo Cárdenas Muñoz | `analista@aquasample.cl` | `analista123` | `USR-002` |
| Administrador | Administrador Sistema | `admin@aquasample.cl` | `admin123` | `USR-ADMIN` |

Son cuentas ficticias. El administrador puede crear más desde **Personal**.
Las contraseñas del backend se guardan con BCrypt; las locales con PBKDF2.

## Permisos

| Acción | Operador | Analista | Admin |
|---|---|---|---|
| Crear muestra | ✅ | ❌ | ❌ |
| Ver historial y detalle | ✅ | ✅ | ✅ |
| Editar muestra | ✅ | ✅ | ✅ |
| Validar muestra | ❌ | ✅ | ✅ |
| Eliminar muestra | ❌ | ✅ | ✅ |
| Gestionar personal | ❌ | ❌ | ✅ |
| Gestionar catálogos | ❌ | ❌ | ✅ |
| Exportar PDF/CSV | ✅ | ✅ | ✅ |
| Exportar/importar respaldo | ✅ | ✅ | ✅ |

## Vistas

| Vista | Ruta | Operador | Analista | Admin |
|---|---|---|---|---|
| Login | — | ✅ | ✅ | ✅ |
| Inicio / Dashboard | `home` | ✅ | ✅ | ✅ |
| Muestras / Historial | `samples` | ✅ | ✅ | ✅ |
| Nueva muestra | `samples/new` | ✅ | ❌ | ❌ |
| Detalle | `muestra/{id}` | ✅ | ✅ | ✅ |
| Personal | `team` | ❌ | ❌ | ✅ |
| Catálogos | `admin/catalogos` | ❌ | ❌ | ✅ |
| Perfil | `profile` | ✅ | ✅ | ✅ |

La barra inferior muestra:

- **Operador:** Inicio · Muestras · Perfil.
- **Analista:** Inicio · Muestras · Perfil.
- **Admin:** Inicio · Muestras · Personal · Perfil.

## Flujo de una muestra

1. **Ubicación:** centro, tren, línea y tramo.
2. **Conteo y calibre:** conteo obligatorio; calibre opcional.
3. **Evidencia:** al menos una foto, observaciones y etiquetas.
4. Guardado local en Room con estado de sincronización pendiente.
5. WorkManager sube fotos y muestra al backend.
6. La muestra nace `PENDIENTE` de validación.
7. Analista/admin la valida → `VALIDADO`.

## Dos significados de “pendiente”

| Texto | Significado |
|---|---|
| “X muestras sin sincronizar” | Aún no se subieron al backend |
| Chip `PENDIENTE` | Ya está en el backend, espera validación |

Una muestra sincronizada puede seguir `PENDIENTE` hasta que la validen.

## Seguridad

- Usar solo datos ficticios.
- No mostrar tokens, contraseñas, `.jks` ni datos reales de ALDEMAR.
- El token se guarda cifrado con Android Keystore.
- Un 401 limpia sesión y token.
