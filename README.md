# HealthyMind

Plataforma web de bienestar mental y emocional. Los usuarios practican actividades (juegos de memoria y respiración guiada), ven su progreso, participan en un foro y reciben retroalimentación de profesionales. Los administradores gestionan usuarios y moderan el foro.

Proyecto del programa Análisis y Desarrollo de Software, SENA (Ficha 3186698).
Aprendiz: Luis David González Ortiz.

## Tecnologías

- Java 21, Maven, Servlets y JSP (Jakarta Servlet 6)
- Servidor Jetty 12 (plugin de Maven)
- MySQL 8.0.16 o superior, acceso con JDBC
- Bootstrap 5.3.3 (por CDN, requiere internet)
- Gson para las respuestas JSON
- Git y GitHub

## Requisitos

- JDK 21
- Maven 3.9 o superior
- MySQL 8.0.16 o superior en `localhost:3306`

## Instalación y ejecución

1. Crear la base de datos con el script `database/healthymind_completo.sql` (MySQL Workbench: abrir el archivo y ejecutar todo). El script borra y recrea la base `healthymind`, con sus 20 tablas y los datos de prueba. Si ya tienes la base creada con datos y solo te faltan partes, ejecuta en orden los scripts de fase que no hayas corrido: `fase6_recuperacion.sql`, `fase7_consultas.sql`, `fase8_evaluaciones.sql` y `fase9_restricciones_unique.sql`.
2. Abrir una terminal en la carpeta del proyecto (donde está `pom.xml`) y ejecutar, con la clave de tu MySQL:

   ```
   $env:DB_CLAVE="tu_clave_de_mysql"
   mvn jetty:run
   ```

   En Linux o macOS: `export DB_CLAVE="tu_clave_de_mysql"` y luego `mvn jetty:run`.
3. Abrir `http://localhost:8080/` en el navegador.

La contraseña de la base de datos no está en el código: se lee de la variable de entorno `DB_CLAVE`. El usuario de conexión es `root` (se cambia en `ConexionBD.java`).

Para mostrar la recuperación de contraseña en una demostración, define también `RECUPERACION_DEMO` en `true` antes de arrancar (`$env:RECUPERACION_DEMO="true"`). Así el enlace de restablecimiento aparece en pantalla; sin esa variable solo se escribe en la consola del servidor.

## Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@correo.com | Admin123 |
| Profesional | ana@correo.com | Clave123 |
| Paciente | carlos@correo.com | Clave123 |

## Funciones por rol

**Paciente**
- Registrarse e iniciar sesión; la categoría de edad (joven, adulto, adulto mayor) se calcula con la edad o se elige, y se guarda para censo y estadísticas.
- Recuperar la contraseña con un enlace temporal (versión de demostración, sin envío de correo).
- Editar sus datos (pide la contraseña actual) y eliminar su cuenta.
- Ver el catálogo de actividades y jugar Memoria de parejas (6 parejas para todos) y Respiración guiada.
- Ver su progreso: racha de días, comparación con la sesión anterior, historial, logros y retroalimentación del profesional.
- Recibir notificaciones (logros, récords, comentarios en sus temas, retroalimentación).
- Crear temas y comentar en el foro.

**Profesional**
- Todo lo del paciente, más el panel de pacientes: lista con búsqueda, resultados de cada paciente y envío de retroalimentación general o ligada a una sesión.

**Administrador**
- Panel de usuarios: buscar, filtrar por rol, cambiar el rol y eliminar usuarios (no permite quitar al último administrador ni modificar la propia cuenta).
- Moderación del foro: cerrar y reabrir temas, eliminar temas y comentarios de cualquier usuario.

## Rutas principales

| Ruta | Método | Descripción | Acceso |
|---|---|---|---|
| `/login`, `/logout` | GET, POST | Iniciar y cerrar sesión | Público |
| `/registro` | GET, POST | Crear cuenta | Público |
| `/recuperar`, `/restablecer` | GET, POST | Recuperar y cambiar la contraseña con un enlace temporal | Público |
| `/inicio` | GET | Resumen del usuario | Con sesión |
| `/perfil` | GET, POST | Ver y editar datos | Con sesión |
| `/perfil/eliminar` | POST | Eliminar la propia cuenta | Con sesión |
| `/actividades` | GET, POST | Catálogo y estado de actividades | Con sesión |
| `/juegos/memoria`, `/juegos/respiracion` | GET | Juegos | Con sesión |
| `/juegos/guardar` | POST | Guarda el resultado de una partida (JSON) | Con sesión |
| `/progreso` | GET | Progreso, logros e historial | Con sesión |
| `/notificaciones` | GET, POST | Ver y marcar como leídas | Con sesión |
| `/foro`, `/foro/ver?id=N` | GET, POST | Temas y comentarios | Con sesión |
| `/foro/accion` | POST | Comentar, cerrar, reabrir, eliminar | Con sesión (permisos por acción) |
| `/profesional/pacientes` | GET | Lista de pacientes | Profesional o administrador |
| `/profesional/paciente?id=N` | GET, POST | Resultados y retroalimentación | Profesional o administrador |
| `/admin/usuarios` | GET, POST | Administrar usuarios | Administrador |
| `/api/login`, `/api/logout` | POST | Iniciar y cerrar sesión por JSON | Público |
| `/api/usuarios`, `/api/usuarios/{id}` | GET, POST, PUT, DELETE | CRUD de usuarios | POST público; resto con sesión y permisos |
| `/api/actividades`, `/api/actividades/{id}/comenzar`, `/completar` | GET, POST | Consultar e iniciar o completar actividades | Con sesión |
| `/api/foros`, `/api/foros/{id}`, `/api/foros/{id}/comentarios` | GET, POST | Consultar temas, crearlos y comentar | Con sesión |

La documentación completa de la API (parámetros, validaciones, códigos de respuesta y ejemplos para probarla) está en `docs/API.md`. La página `prueba-api.html` permite probar el registro y requiere haber iniciado sesión.

## Estructura del proyecto

```
src/main/java/healthymind/
  conexion/   ConexionBD (JDBC)
  modelo/     Usuario, Actividad, Foro, Comentario, Logro, Notificacion, SesionJuego, ...
  dao/        Consultas SQL con PreparedStatement
  servicio/   JuegoServicio (puntaje, racha y logros)
  servlet/    Controladores web
  filtro/     AutenticacionFilter (sesión y roles)
  seguridad/  PasswordUtil (hash PBKDF2)
  util/       HtmlUtil, SesionUtil
src/main/webapp/
  WEB-INF/vistas/   Páginas JSP
  css/, js/         Estilos y scripts de los juegos
database/           Script SQL completo
docs/               Manuales y plan de pruebas
```

## Seguridad

- Contraseñas con hash PBKDF2-SHA256 (600000 iteraciones y sal por usuario).
- Sesión con HttpSession (30 minutos), cambio de identificador al iniciar sesión.
- Filtro que exige sesión en todas las rutas privadas y el rol correcto en las de administración y profesional.
- Consultas con `PreparedStatement`; los textos que se muestran pasan por `HtmlUtil.escapar()`.
- El puntaje de los juegos se calcula en el servidor.
- Recuperación de contraseña con token aleatorio de un solo uso, guardado como hash SHA-256 y con vencimiento de 15 minutos.

## Historias de usuario cubiertas

| HU | Descripción | Dónde |
|---|---|---|
| HU-01, HU-08 | Registro y categoría de edad | `/registro` |
| HU-02 | Inicio de sesión y recuperación de contraseña | `/login`, `/recuperar` |
| HU-03 | Editar datos con contraseña | `/perfil` |
| HU-04 | Eliminar la cuenta | `/perfil/eliminar` |
| HU-05, HU-06 | Jugar, puntaje y comparar sesiones | `/juegos/*`, `/progreso` |
| HU-07 | Foro | `/foro` |
| HU-09 | Administrar usuarios | `/admin/usuarios` |
| HU-10 | Moderar el foro | `/foro/accion` |
| HU-11 | Resultados y retroalimentación del profesional | `/profesional/*` |

## Documentación

- `docs/MANUAL_USUARIO.md`
- `docs/MANUAL_TECNICO.md`
- `docs/PLAN_DE_PRUEBAS.md`
- `ESTANDAR_CODIFICACION.md`
