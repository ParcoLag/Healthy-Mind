# HealthyMind - Módulo de usuarios

Módulo web de HealthyMind (plataforma de bienestar emocional y mental) para registrar, consultar y eliminar usuarios.

- **Framework de interfaz:** Bootstrap 5.3.3 (CDN, requiere internet)
- **Lenguaje y servidor:** Java 21, Servlets y JSP (Jakarta), Jetty
- **Almacenamiento de datos:** MySQL (JDBC)
- **Control de versiones:** Git y GitHub
- **Estándar de codificación:** ver `ESTANDAR_CODIFICACION.md`

## Cómo ejecutarlo

1. Crear la base de datos con el script `healthymind.sql`.
2. En la terminal, dentro del proyecto:
   ```
   $env:DB_CLAVE="clave_de_mysql"
   mvn jetty:run
   ```
3. Abrir en el navegador `http://localhost:8080/`.

## Funciones del módulo

| Página | Ruta | Método |
|---|---|---|
| Inicio | `/index.jsp` | GET |
| Formulario de registro | `/registro.html` | GET |
| Guardar usuario | `/registrar` | POST |
| Lista de usuarios | `/listar` | GET |
| Eliminar usuario | `/eliminar?id=N` | GET |
