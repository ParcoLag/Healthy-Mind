# Guía de revisión del proyecto HealthyMind

Aprendiz: Luis David González Ortiz · Programa: Análisis y Desarrollo de Software · Ficha 3186698
Repositorio: ver el archivo `enlace repositorio.txt` (https://github.com/ParcoLag/Healthy-Mind)

## 1. Tecnología

Este proyecto **no usa PHP ni Laravel**. Está desarrollado en:

- Java 21 con Servlets y JSP (Jakarta Servlet 6.0)
- Maven (`pom.xml`) y servidor Jetty (`mvn jetty:run`)
- MySQL 8 con JDBC (mysql-connector-j 8.4.0)
- Gson para JSON, Bootstrap 5 para la interfaz

El código fuente completo está en la carpeta `src/`.

## 2. Patrón MVC: dónde está cada capa

| Capa | Carpeta | Contenido |
|---|---|---|
| Modelo | `src/main/java/healthymind/modelo` | 17 clases: Usuario, Actividad, Foro, Comentario, Logro, SesionJuego, ResultadoEvaluacion, ConsultaMensaje, etc. |
| Acceso a datos (DAO) | `src/main/java/healthymind/dao` | 12 clases con consultas JDBC (`PreparedStatement`) |
| Lógica de negocio | `src/main/java/healthymind/servicio` | `JuegoServicio` (puntajes, rachas y logros) y `EvaluacionServicio` (puntaje y nivel de las evaluaciones) |
| Controlador | `src/main/java/healthymind/servlet` | 31 servlets (`LoginServlet`, `RegistroServlet`, `ForoServlet`, `ActividadesServlet`, etc.) |
| Vista | `src/main/webapp/WEB-INF/vistas` | 23 páginas JSP (`login.jsp`, `registro.jsp`, `inicio.jsp`, `foro.jsp`, etc.) |
| Seguridad y utilidades | `filtro`, `seguridad`, `util`, `conexion` | Filtro de autenticación por roles, hash de contraseñas PBKDF2, conexión a la base |

Flujo de una petición: el navegador envía el formulario o la URL, el filtro valida la sesión y el rol, el **servlet** (controlador) llama a los **DAO** y servicios (modelo), y reenvía el resultado a una **JSP** (vista).

Ejemplo verificable, inicio de sesión:
`login.jsp` (vista, formulario POST) → `LoginServlet` (controlador, `doGet` y `doPost`) → `UsuarioDAO.buscarPorCorreo` (DAO) → `Usuario` (modelo) → redirección a `inicio.jsp`.

## 3. Lista de chequeo de GA7-AA2-EV02

| Indicador | Dónde verificarlo |
|---|---|
| Formularios HTML con servlets | `login.jsp` → `LoginServlet`; `registro.jsp` → `RegistroServlet`; `perfil.jsp` → `PerfilServlet`; `foro.jsp` → `ForoServlet`; `recuperar.jsp` → `RecuperarServlet`. En total hay formularios en 12 JSP |
| Métodos GET y POST | `doGet` muestra la pantalla y `doPost` procesa el formulario (22 servlets con `doGet` y 17 con `doPost`). Parámetros por GET: `/foro/ver?id=`, `/restablecer?token=` |
| Elementos de JSP | Directivas `<%@ page %>` e `<%@ include %>` (`cabecera.jsp` y `pie.jsp` incluidos en las vistas), expresiones `<%= %>` y scriptlets |
| Versionamiento | Repositorio de GitHub con historial de commits por fase |

## 4. Módulos codificados y probados

- Código: `src/`
- Estándar de codificación: `ESTANDAR_CODIFICACION.md`
- Pruebas: `docs/PLAN_DE_PRUEBAS.md` (64 casos) y la colección automática de Postman en `docs/postman` (19 peticiones, 29 verificaciones, todas aprobadas)
- API REST: `docs/API.md`
- Manuales: `docs/MANUAL_USUARIO.md` y `docs/MANUAL_TECNICO.md`
- Base de datos: `database/healthymind_completo.sql`

## 5. Cómo ejecutarlo

1. Crear la base de datos ejecutando `database/healthymind_completo.sql` en MySQL 8.
2. En una terminal, dentro de esta carpeta:
   `$env:DB_CLAVE="clave_de_mysql"; mvn jetty:run`
3. Abrir http://localhost:8080/login

Cuentas de prueba: admin@correo.com / Admin123 (administrador), ana@correo.com / Clave123 (profesional), carlos@correo.com / Clave123 (paciente).

La contraseña de la base de datos no está en el código: se lee de la variable de entorno `DB_CLAVE`.
