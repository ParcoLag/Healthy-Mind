# Manual técnico - HealthyMind

## 1. Arquitectura

Aplicación web por capas, con el patrón MVC sobre Servlets y JSP.

| Capa | Paquete o carpeta | Función |
|---|---|---|
| Vista | `WEB-INF/vistas/*.jsp`, `css/`, `js/` | Páginas HTML con Bootstrap y scripts de los juegos |
| Controlador | `healthymind.servlet` | Recibe la petición, valida, llama a DAO o servicio y elige la vista |
| Filtro | `healthymind.filtro` | `AutenticacionFilter` aplica sesión y roles a todas las rutas |
| Servicio | `healthymind.servicio` | `JuegoServicio`: puntaje, racha y logros |
| Acceso a datos | `healthymind.dao` | Consultas SQL con `PreparedStatement` |
| Modelo | `healthymind.modelo` | Clases con los datos |
| Utilidades | `healthymind.util`, `healthymind.seguridad`, `healthymind.conexion` | Escape de HTML, sesión, hash de contraseñas, conexión JDBC |

Flujo típico: navegador, filtro de autenticación, servlet, DAO, MySQL, y de vuelta el servlet reenvía a un JSP que genera el HTML. Las vistas están dentro de `WEB-INF`, por lo que solo se alcanzan a través de un servlet.

## 2. Configuración

- Conexión: `ConexionBD` usa `jdbc:mysql://localhost:3306/healthymind`, usuario `root` y la contraseña de la variable de entorno `DB_CLAVE`.
- Dependencias (`pom.xml`): Gson 2.13.1, mysql-connector-j 8.4.0 y jakarta.servlet-api 6.0.0 (provided).
- Servidor de desarrollo: `jetty-ee10-maven-plugin` 12.0.16 con contexto `/` en el puerto 8080.
- Empaquetado: `mvn package` genera `target/healthymind.war`.

## 3. Base de datos

Script: `database/healthymind_completo.sql` (MySQL 8.0.16 o superior, por las restricciones CHECK). Para una base ya creada, `database/fase6_recuperacion.sql` agrega la tabla de recuperación.

| Tabla | Contenido | Relaciones |
|---|---|---|
| `rango` | Niveles de usuario | Referenciada por `usuario` (SET NULL) |
| `usuario` | Datos, rol (`tipo_usuario`), categoría de edad y hash de contraseña | Correo único |
| `categoria` | Categorías de actividad | |
| `actividad` | Actividades del catálogo (estado ACTIVA o INACTIVA) | Pertenece a una categoría |
| `usuario_actividad` | Estado de cada usuario en cada actividad (EN_PROGRESO o COMPLETADA) | Usuario y actividad (CASCADE) |
| `sesion_juego` | Cada partida: puntaje, duración, detalle y fecha | Usuario y actividad (CASCADE) |
| `logro` | Catálogo de logros | |
| `usuario_logro` | Logros desbloqueados | Única por usuario y logro (CASCADE) |
| `notificacion` | Mensajes por usuario y estado de lectura | Usuario (CASCADE) |
| `foro` | Temas, estado ABIERTO o CERRADO | Autor (CASCADE) |
| `comentario` | Comentarios de un tema | Usuario y tema (CASCADE) |
| `retroalimentacion` | Mensajes del profesional al paciente, opcionalmente ligados a una sesión | Profesional y paciente (CASCADE), sesión (SET NULL) |
| `recuperacion_clave` | Enlaces de recuperación de contraseña: hash del token, vencimiento y si se usó | Usuario (CASCADE) |
| `pqr` | Peticiones, quejas y reclamos (tabla del modelo, sin pantalla en esta versión) | Usuario (CASCADE) |

Restricciones CHECK: edad entre 1 y 120, tipo de usuario, categoría de edad, estados de foro, actividad, usuario_actividad y pqr, tiempo de actividad mayor que 0, puntaje y duración de sesión.

Al eliminar un usuario sus datos asociados se borran por las claves foráneas con `ON DELETE CASCADE`.

## 4. Seguridad

- **Contraseñas:** `PasswordUtil` guarda `pbkdf2_sha256$600000$sal$hash`. La verificación compara el hash recalculado.
- **Sesión:** al iniciar sesión se crea una sesión nueva y se cambia su identificador (`changeSessionId`) para evitar la fijación de sesión. Dura 30 minutos de inactividad. En la sesión no se guarda el hash.
- **Autorización:** `AutenticacionFilter` (`@WebFilter("/*")`):
  - rutas públicas: `/`, `/login`, `/registro`, `/recuperar`, `/restablecer`, `/css/`, `/js/`, `/prueba-api.html` y `/api/` (la API valida sesión y rol por su cuenta);
  - sin sesión redirige a `/login`;
  - `/admin/` y las rutas heredadas `/listar` y `/eliminar` exigen rol ADMINISTRADOR (403 si no);
  - `/profesional/` exige PROFESIONAL o ADMINISTRADOR.
  Además, cada servlet revisa los permisos finos: autor o administrador para borrar, solo administrador para cerrar temas, etc.
- **Inyección SQL:** todas las consultas usan parámetros `?`.
- **XSS:** todo texto de usuario que se imprime pasa por `HtmlUtil.escapar()`; el JavaScript de los juegos usa `textContent`.
- **Puntajes:** el navegador envía solo intentos, ciclos y duración; el servidor valida rangos y calcula el puntaje.
- **Secretos:** la contraseña de MySQL se lee de `DB_CLAVE` y no está en el repositorio.

## 5. Reglas de negocio

### Categoría de edad
Joven si la edad es menor de 26, adulto de 26 a 59 y adulto mayor desde 60. El usuario puede elegir otra al registrarse o editar su perfil. La categoría se guarda como dato de trazabilidad para censos y estadísticas; no cambia el comportamiento de los juegos.

### Puntaje de Memoria de parejas
- Parejas: 6 para todos los usuarios (constante `JuegoServicio.PARES`).
- `errores = intentos - parejas`
- `tiempoExtra = max(0, duracion - parejas * 5)`
- `puntaje = max(0, 1000 - errores * 25 - tiempoExtra * 2)`
- Se rechaza una partida con menos intentos que parejas, más de 300 intentos o duración fuera de 1 a 3600 segundos.

### Puntaje de Respiración guiada
- `puntaje = ciclos * 100`, con 1 a 20 ciclos.
- Se exige una duración mínima de 10 segundos por ciclo (el ciclo real dura 14).

### Racha
Días consecutivos con al menos una sesión. Cuenta desde hoy, o desde ayer si hoy todavía no se ha jugado.

### Logros
| Logro | Condición |
|---|---|
| Primer paso | Terminar una sesión |
| Constancia | Racha de 3 días o más |
| Mente ágil | 800 puntos o más en memoria |
| Respira hondo | 3 ciclos o más en una sesión |
| Superación | Superar el mejor puntaje anterior del mismo juego |
| Explorador | Haber jugado los dos juegos |

Cada logro nuevo genera una notificación. `INSERT IGNORE` sobre la clave única evita duplicados.

### Recuperación de contraseña
- `/recuperar` pide el correo. Si existe la cuenta, genera un token aleatorio de 32 bytes (`SecureRandom`), guarda solo su hash SHA-256 en `recuperacion_clave` con 15 minutos de vigencia e invalida los enlaces anteriores de esa cuenta.
- La respuesta es la misma exista o no el correo.
- El enlace `/restablecer?token=...` solo funciona una vez y mientras no venza. Al cambiar la contraseña se marca como usado y se notifica al usuario.
- Versión de demostración: no se envía correo. El enlace se escribe en la consola del servidor y, solo si la variable de entorno `RECUPERACION_DEMO` vale `true`, también se muestra en pantalla.
- Para producción se reemplaza esa salida por el envío de un correo con el enlace (ver mejoras).

### Foro
Cualquier usuario crea temas y comenta. Pueden eliminar un comentario su autor o un administrador, y un tema su autor o un administrador. Solo un administrador cierra o reabre. Un tema cerrado rechaza comentarios en el servidor. Al comentar en un tema ajeno se notifica al autor.

### Roles
El rol lo asigna solo el administrador desde `/admin/usuarios`. El registro siempre crea pacientes. No se puede eliminar ni degradar al último administrador, ni modificar la propia cuenta desde el panel.

## 6. API REST

La API vive bajo `/api/` y está documentada servicio por servicio en `docs/API.md`. Resumen:

- `ApiSesionServlet`: `POST /api/login` y `POST /api/logout`.
- `UsuariosApiServlet`: GET, POST, PUT y DELETE sobre `/api/usuarios` y `/api/usuarios/{id}`.
- `ActividadesApiServlet`: GET y las acciones POST `comenzar` y `completar`.
- `ForosApiServlet`: GET, crear tema y comentar.
- `ApiUtil` reúne la lectura del JSON, las validaciones comunes y las respuestas de error.

La autenticación usa la sesión HTTP. El filtro deja pasar todas las rutas `/api/` y cada servicio valida por su cuenta la sesión y el rol, para responder JSON con 401 o 403 en lugar de redirigir al login. Los cuerpos deben ser JSON, lo que impide que un formulario de otro sitio modifique datos con la sesión de la persona.

Otro servicio JSON usado por las pantallas:

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/juegos/guardar` | Recibe `juego`, `intentos` o `ciclos`, y `duracion`; responde JSON con puntaje, récord, racha y logros nuevos |

## 7. Despliegue

1. Crear la base con `database/healthymind_completo.sql`.
2. Definir `DB_CLAVE` en el servidor.
3. Desarrollo: `mvn jetty:run`. Producción: `mvn package` y desplegar `target/healthymind.war` en un contenedor compatible con Jakarta Servlet 6 (Jetty 12 o Tomcat 10.1).
4. Para otro servidor de base de datos o usuario, cambiar la constante `URL` y `USUARIO` en `ConexionBD`.

## 8. Limitaciones conocidas y mejoras

- No hay tokens CSRF en los formularios.
- Cada profesional ve a todos los pacientes; no hay asignación entre ambos.
- La recuperación de contraseña es de demostración: sin `RECUPERACION_DEMO` el enlace solo sale por consola, y con ella quien conozca un correo registrado puede restablecer esa cuenta. No debe activarse en producción.
- Pendiente: enviar el enlace por correo real y pedir confirmación del correo al crear la cuenta (requiere servidor SMTP y credenciales en variables de entorno).
- Bootstrap se carga desde un CDN, por lo que se necesita internet.
- No hay pruebas automatizadas; las pruebas son manuales (ver `PLAN_DE_PRUEBAS.md`).
- La tabla `pqr` existe en el modelo pero no tiene pantallas.
