<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="healthymind.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String token = (String) request.getAttribute("token");
    boolean tokenValido = Boolean.TRUE.equals(request.getAttribute("tokenValido"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind - Nueva contraseña</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body class="pagina-publica">
<main class="container py-5" style="max-width: 440px;">
    <div class="text-center mb-3">
        <div class="logo-icono mb-2">♥</div>
        <div class="marca fs-2">HEALTHY<span>MIND</span></div>
    </div>
    <div class="card tarjeta"><div class="card-body p-4">
        <h1 class="h4 fw-bold">Nueva contraseña</h1>

        <% if (!tokenValido) { %>
            <div class="alert alert-danger">
                <%= error != null ? HtmlUtil.escapar(error) : "El enlace no es válido, ya fue usado o venció." %>
            </div>
            <a class="btn btn-primary w-100" href="<%= ctx %>/recuperar">Solicitar un enlace nuevo</a>
        <% } else { %>
            <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>
            <form action="<%= ctx %>/restablecer" method="post">
                <input type="hidden" name="token" value="<%= HtmlUtil.escapar(token) %>">
                <div class="mb-3">
                    <label for="nueva" class="form-label fw-semibold">Contraseña nueva</label>
                    <input type="password" class="form-control" id="nueva" name="nueva" minlength="8" required>
                    <div class="form-text">Mínimo 8 caracteres.</div>
                </div>
                <div class="mb-3">
                    <label for="confirmar" class="form-label fw-semibold">Confirmar contraseña</label>
                    <input type="password" class="form-control" id="confirmar" name="confirmar" minlength="8" required>
                </div>
                <button type="submit" class="btn btn-primary w-100">Guardar contraseña</button>
            </form>
        <% } %>
        <p class="text-center small mt-3 mb-0"><a href="<%= ctx %>/login">Volver a iniciar sesión</a></p>
    </div></div>
</main>
</body>
</html>
