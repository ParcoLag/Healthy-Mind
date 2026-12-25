# Estándar de codificación - HealthyMind

Proyecto: HealthyMind (SENA, Análisis y Desarrollo de Software)
Aprendiz: Luis David González Ortiz - Ficha 3186698

Se adopta como estándar las **convenciones de código de Java** (Oracle / Google Java Style, versión simplificada) y buenas prácticas básicas de HTML, JSP y SQL.

## 1. Nombres (Java)

| Elemento | Regla | Ejemplo |
|---|---|---|
| Paquetes | minúsculas, sin guiones | `healthymind.dao` |
| Clases | PascalCase, sustantivos | `UsuarioDAO`, `RegistroServlet` |
| Métodos | camelCase, empiezan con verbo | `insertar()`, `listar()`, `obtenerConexion()` |
| Variables | camelCase, nombres que explican su uso | `usuarioDAO`, `nombre` |
| Constantes | MAYÚSCULAS con guion bajo | `TIPO_POR_DEFECTO` |
| Servlets | terminan en `Servlet` | `ListarUsuariosServlet` |

## 2. Estructura del proyecto (capas)

- `healthymind.conexion`: conexión a la base de datos (JDBC).
- `healthymind.modelo`: clases que representan los datos (Usuario).
- `healthymind.dao`: acceso a la base de datos (consultas SQL).
- `healthymind.servlet`: controladores que reciben las peticiones web.
- `healthymind.servicio`: reglas de negocio que usan varios DAO (puntajes, rachas, logros y evaluaciones).
- `healthymind.filtro`: filtro de autenticación y de roles que se aplica a todas las rutas.
- `healthymind.principal`: clase de arranque del servidor.
- `healthymind.seguridad` y `healthymind.util`: utilidades (hash de contraseñas, escape de HTML, tokens y respuestas de la API).
- `src/main/webapp`: páginas HTML y JSP con Bootstrap.

## 3. Formato

- Sangría de 4 espacios; una instrucción por línea.
- Llaves `{ }` siempre, aunque el bloque tenga una sola línea.
- Los `import` van ordenados y sin usar los que no se necesitan.
- Una clase por archivo, y el nombre del archivo es igual al de la clase.

## 4. Comentarios

- El código fuente se entrega sin comentarios dentro de los archivos: los nombres de clases, métodos y variables deben explicar lo que hacen.
- La documentación vive fuera del código: `README.md`, `docs/MANUAL_TECNICO.md`, `docs/MANUAL_USUARIO.md` y `docs/PLAN_DE_PRUEBAS.md`.
- Los scripts SQL conservan su encabezado de descripción.

## 5. Seguridad y buenas prácticas

- La contraseña de la base de datos no se escribe en el código: se lee de la variable de entorno `DB_CLAVE`.
- Las contraseñas de los usuarios se guardan con hash (PBKDF2), nunca en texto plano.
- Los datos que se muestran en las páginas pasan por `HtmlUtil.escapar()` para evitar inyección de código.
- Consultas SQL con `PreparedStatement` (parámetros `?`), nunca concatenando texto.

## 6. HTML, CSS y JSP

- Etiquetas en minúsculas, atributos entre comillas y `lang="es"`.
- Framework de interfaz: **Bootstrap 5.3.3**.
- Cada campo de formulario tiene su `<label>` asociado con `for` e `id`.

## 7. Versionamiento (Git)

- Mensajes de commit en español, cortos y en tiempo presente: "Agregar formulario con Bootstrap".
- Un commit por cambio lógico.
