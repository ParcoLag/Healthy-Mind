<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, healthymind.modelo.Usuario, healthymind.util.HtmlUtil" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind - Usuarios</title>
    <%-- Framework Bootstrap 5 (estilos) --%>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <%@ include file="encabezado.jsp" %>

    <main class="container">
        <h1 class="h3 fw-bold mb-3">Lista de usuarios</h1>

        <%-- Lista enviada por el servlet ListarUsuariosServlet (método GET) --%>
        <%
            List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
        %>

        <% if (usuarios == null || usuarios.isEmpty()) { %>
            <div class="alert alert-info">No hay usuarios registrados.</div>
        <% } else { %>
            <div class="table-responsive card shadow-sm">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Id</th><th>Nombre</th><th>Edad</th><th>Correo</th>
                            <th>Nacionalidad</th><th>Teléfono</th><th>Tipo</th><th>Acción</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% for (Usuario u : usuarios) { %>
                        <tr>
                            <td><%= u.getIdUsuario() %></td>
                            <td><%= HtmlUtil.escapar(u.getNombre()) %></td>
                            <td><%= u.getEdad() %></td>
                            <td><%= HtmlUtil.escapar(u.getCorreo()) %></td>
                            <td><%= HtmlUtil.escapar(u.getNacionalidad()) %></td>
                            <td><%= HtmlUtil.escapar(u.getTelefono()) %></td>
                            <td><span class="badge text-bg-primary"><%= HtmlUtil.escapar(u.getTipoUsuario()) %></span></td>
                            <td>
                                <a class="btn btn-sm btn-outline-danger"
                                   href="eliminar?id=<%= u.getIdUsuario() %>"
                                   onclick="return confirm('¿Eliminar este usuario?');">Eliminar</a>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </main>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
