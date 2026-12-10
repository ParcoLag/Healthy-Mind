# API REST de HealthyMind

Documentación de los servicios web del proyecto. Todos responden JSON (UTF-8) y viven bajo la ruta `/api/`.

Base local: `http://localhost:8080`

## 1. Convenciones

- Los cuerpos de las peticiones POST y PUT deben enviarse como JSON con la cabecera `Content-Type: application/json`. Si no, responde 415.
- Tamaño máximo del cuerpo: 20 000 caracteres (413 si se supera).
- La autenticación usa la sesión del servidor: se llama a `POST /api/login` y se reutiliza la cookie `JSESSIONID` que devuelve. La sesión vence a los 30 minutos sin actividad.
- Los errores siempre tienen la forma `{ "error": "mensaje" }`. Los mensajes de éxito sin datos tienen la forma `{ "mensaje": "texto" }`.
- Las contraseñas nunca se devuelven. En la base se guardan con PBKDF2.

### Códigos de estado

| Código | Significado |
|---|---|
| 200 | Consulta, actualización o eliminación correcta |
| 201 | Recurso creado |
| 400 | Datos faltantes o inválidos (validaciones) |
| 401 | No hay sesión: llamar a `/api/login` |
| 403 | Hay sesión pero el rol o la cuenta no permiten la acción |
| 404 | El recurso o la ruta no existe |
| 409 | Conflicto con el estado actual (correo repetido, actividad ya iniciada, tema cerrado, último administrador) |
| 413 | Cuerpo demasiado grande |
| 415 | El contenido no es `application/json` |
| 500 | Error interno o de base de datos |

## 2. Resumen de servicios

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/login` | Público | Inicia sesión |
| POST | `/api/logout` | Público | Cierra la sesión |
| POST | `/api/usuarios` | Público | Registra un paciente |
| GET | `/api/usuarios` | Administrador | Lista los usuarios |
| GET | `/api/usuarios/{id}` | Administrador o la misma persona | Consulta un usuario |
| PUT | `/api/usuarios/{id}` | Administrador o la misma persona | Actualiza datos (el rol solo el administrador) |
| DELETE | `/api/usuarios/{id}` | Administrador o la misma persona | Elimina un usuario |
| GET | `/api/actividades` | Con sesión | Lista actividades con el estado de la persona |
| GET | `/api/actividades/{id}` | Con sesión | Consulta una actividad |
| POST | `/api/actividades/{id}/comenzar` | Con sesión | Inicia una actividad |
| POST | `/api/actividades/{id}/completar` | Con sesión | Completa una actividad en progreso |
| GET | `/api/foros` | Con sesión | Lista los temas del foro |
| GET | `/api/foros/{id}` | Con sesión | Consulta un tema con sus comentarios |
| POST | `/api/foros` | Con sesión | Crea un tema |
| POST | `/api/foros/{id}/comentarios` | Con sesión | Comenta un tema |

## 3. Sesión

### POST /api/login

Cuerpo:

```json
{ "correo": "ana@correo.com", "contrasena": "Clave123" }
```

Validaciones: `correo` y `contrasena` obligatorios; el correo debe tener formato válido.

| Código | Resultado |
|---|---|
| 200 | Datos del usuario (sin contraseña) y `"mensaje": "Sesión iniciada."` |
| 400 | Campos faltantes o correo mal formado |
| 401 | Correo o contraseña incorrectos (mismo mensaje para ambos casos) |

### POST /api/logout

Sin cuerpo. Responde 200 `{ "mensaje": "Sesión cerrada." }`.

## 4. Usuarios

Objeto usuario:

```json
{
  "idUsuario": 3,
  "nombre": "Luis González",
  "edad": 24,
  "correo": "luis@correo.com",
  "nacionalidad": "Colombiana",
  "telefono": "3001234567",
  "tipoUsuario": "PACIENTE",
  "categoriaEdad": "JOVEN"
}
```

### POST /api/usuarios (registro)

Cuerpo: `nombre`, `edad`, `correo`, `contrasena`, `nacionalidad`, `telefono`.

Validaciones:
- Todos los campos son obligatorios y la edad debe ser un entero entre 1 y 120.
- `nombre` y `nacionalidad`: máximo 100 caracteres; `telefono`: máximo 30; `correo`: máximo 254 y formato válido.
- `contrasena`: entre 12 y 128 caracteres.
- El correo se guarda en minúsculas y no puede repetirse.
- La cuenta siempre se crea como PACIENTE, sin importar lo que se envíe.

| Código | Resultado |
|---|---|
| 201 | Usuario creado (devuelve el objeto usuario y un mensaje) |
| 400 | Validación fallida |
| 409 | Ya existe una cuenta con ese correo |
| 415 | No es `application/json` |

### GET /api/usuarios

Solo administrador. 200 con un arreglo de usuarios. 401 sin sesión, 403 si no es administrador.

### GET /api/usuarios/{id}

Administrador, o la misma persona consultando su propio `id`.

| Código | Resultado |
|---|---|
| 200 | Objeto usuario |
| 400 | `id` no numérico |
| 403 | Intenta consultar a otra persona sin ser administrador |
| 404 | El usuario no existe |

### PUT /api/usuarios/{id}

Cuerpo: `nombre`, `edad`, `nacionalidad`, `telefono` (obligatorios) y, opcional, `tipoUsuario`. El correo y la contraseña no se cambian por este servicio.

```json
{ "nombre": "Luis D. González", "edad": 25, "nacionalidad": "Colombiana", "telefono": "3001234567" }
```

Reglas adicionales:
- `tipoUsuario` (PACIENTE, PROFESIONAL o ADMINISTRADOR) solo lo puede enviar un administrador (403 si no).
- No se puede quitar el rol al único administrador (409).

| Código | Resultado |
|---|---|
| 200 | Objeto usuario actualizado |
| 400 | Validación fallida |
| 403 | Sin permiso sobre ese usuario o sobre el rol |
| 404 | El usuario no existe |
| 409 | Se intentó degradar al único administrador |

### DELETE /api/usuarios/{id}

| Código | Resultado |
|---|---|
| 200 | `{ "mensaje": "Usuario eliminado." }` (si se elimina la propia cuenta, la sesión se cierra) |
| 403 | Intenta eliminar a otra persona sin ser administrador |
| 404 | El usuario no existe |
| 409 | Es el único administrador |

## 5. Actividades

Objeto actividad:

```json
{
  "idActividad": 1,
  "titulo": "Memoria de parejas",
  "descripcion": "Encuentra todas las parejas.",
  "tiempo": 5.0,
  "categoria": "Cognitiva",
  "estadoUsuario": null
}
```

`estadoUsuario` es el estado de la persona con sesión: `null` si no la ha iniciado, `EN_PROGRESO` o `COMPLETADA`.

| Método y ruta | Resultado |
|---|---|
| GET `/api/actividades` | 200 con la lista |
| GET `/api/actividades/{id}` | 200, 400 (id no válido) o 404 |
| POST `/api/actividades/{id}/comenzar` | 201 si se inicia; 409 si ya estaba iniciada; 404 si no existe |
| POST `/api/actividades/{id}/completar` | 200 si estaba en progreso; 409 si no lo estaba; 404 si no existe |

Las acciones POST no llevan cuerpo.

## 6. Foros

Objeto tema: `idForo`, `titulo`, `descripcion`, `estado` (ABIERTO o CERRADO), `autor`, `fechaCreacion`, `totalComentarios`. El detalle (`GET /api/foros/{id}`) agrega `comentarios`, cada uno con `idComentario`, `contenido`, `autor`, `tipoAutor` y `fecha`.

### POST /api/foros

```json
{ "titulo": "Cómo manejo la ansiedad", "descripcion": "Quiero compartir lo que me ha servido." }
```

Validaciones: `titulo` de 3 a 150 caracteres; `descripcion` obligatoria, máximo 2000.

| Código | Resultado |
|---|---|
| 201 | `{ "idForo": 7, "mensaje": "Tema creado." }` |
| 400 | Validación fallida |

### POST /api/foros/{id}/comentarios

```json
{ "contenido": "Gracias por compartirlo." }
```

Validaciones: `contenido` obligatorio, máximo 1000 caracteres.

| Código | Resultado |
|---|---|
| 201 | Comentario agregado (notifica al autor del tema si es otra persona) |
| 400 | Validación fallida |
| 404 | El tema no existe |
| 409 | El tema está cerrado |

## 7. Probar con PowerShell

Con el servidor encendido, pega esto en una terminal PowerShell (guarda la sesión entre llamadas):

```powershell
$base = "http://localhost:8080"
$s = New-Object Microsoft.PowerShell.Commands.WebRequestSession
function Llamar($metodo, $ruta, $cuerpo = $null) {
  $p = @{ Uri = "$base$ruta"; Method = $metodo; WebSession = $s; UseBasicParsing = $true }
  if ($cuerpo) {
    $p.ContentType = "application/json; charset=utf-8"
    $p.Body = [System.Text.Encoding]::UTF8.GetBytes(($cuerpo | ConvertTo-Json))
  }
  try {
    $r = Invoke-WebRequest @p
    "$($r.StatusCode) $($r.Content)"
  } catch {
    "$([int]$_.Exception.Response.StatusCode) $($_.ErrorDetails.Message)"
  }
}
```

Luego prueba (cambia el `3` por un id que aparezca en la lista de usuarios; el PUT modifica los datos de esa cuenta):

```powershell
Llamar GET "/api/usuarios"
Llamar POST "/api/login" @{ correo = "admin@correo.com"; contrasena = "Admin123" }
Llamar GET "/api/usuarios"
Llamar GET "/api/usuarios/3"
Llamar PUT "/api/usuarios/3" @{ nombre = "Nombre nuevo"; edad = 30; nacionalidad = "Colombiana"; telefono = "3000000000" }
Llamar POST "/api/usuarios" @{ nombre = "Prueba"; edad = 22; correo = "prueba@correo.com"; contrasena = "ClaveDePrueba123"; nacionalidad = "Colombiana"; telefono = "3111111111" }
Llamar POST "/api/usuarios" @{ nombre = "Prueba"; edad = 22; correo = "prueba@correo.com"; contrasena = "ClaveDePrueba123"; nacionalidad = "Colombiana"; telefono = "3111111111" }
Llamar GET "/api/actividades"
Llamar POST "/api/actividades/1/comenzar"
Llamar POST "/api/actividades/1/completar"
Llamar POST "/api/foros" @{ titulo = "Tema desde la API"; descripcion = "Probando el servicio." }
Llamar GET "/api/foros"
Llamar POST "/api/foros/1/comentarios" @{ contenido = "Comentario desde la API" }
Llamar DELETE "/api/usuarios/9999"
Llamar POST "/api/logout"
```

Resultados esperados en orden: 401, 200, 200, 200, 200, 201, 409 (segundo registro con el mismo correo), 200, 201, 200, 201, 200, 201, 404 y 200.
