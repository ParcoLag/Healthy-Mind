<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="healthymind.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String correo = (String) request.getAttribute("correo");
    boolean registrado = "1".equals(request.getParameter("registrado"));
    boolean salio = "1".equals(request.getParameter("salio"));
    boolean eliminada = "1".equals(request.getParameter("eliminada"));
    boolean restablecida = "1".equals(request.getParameter("restablecida"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind - Iniciar sesión</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body class="pagina-publica">
<main class="container py-5" style="max-width: 440px;">
    <div class="text-center mb-3">
        <div class="logo-icono mb-2">♥</div>
        <div class="marca fs-2">HEALTHY<span>MIND</span></div>
        <p class="text-secondary">Tu espacio para cuidar tu bienestar.</p>
    </div>
    <div class="card tarjeta"><div class="card-body p-4">
        <h1 class="h4 fw-bold">Iniciar sesión</h1>
        <p class="text-secondary">Ingresa a tu cuenta para continuar.</p>

        <% if (registrado) { %><div class="alert alert-success">Cuenta creada. Ya puedes iniciar sesión.</div><% } %>
        <% if (salio) { %><div class="alert alert-info">Cerraste tu sesión.</div><% } %>
        <% if (eliminada) { %><div class="alert alert-info">Tu cuenta fue eliminada.</div><% } %>
        <% if (restablecida) { %><div class="alert alert-success">Tu contraseña se actualizó. Ya puedes iniciar sesión.</div><% } %>
        <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>

        <form action="<%= ctx %>/login" method="post">
            <div class="mb-3">
                <label for="correo" class="form-label fw-semibold">Correo electrónico</label>
                <input type="email" class="form-control" id="correo" name="correo"
                       value="<%= HtmlUtil.escapar(correo) %>" required>
            </div>
            <div class="mb-3">
                <label for="contrasena" class="form-label fw-semibold">Contraseña</label>
                <input type="password" class="form-control" id="contrasena" name="contrasena" required>
            </div>
            <button type="submit" class="btn btn-primary w-100">Iniciar sesión</button>
        </form>
        <p class="text-center small mt-3 mb-0"><a href="<%= ctx %>/recuperar">¿Olvidaste tu contraseña?</a></p>
        <p class="text-center small mt-3 mb-0"><a href="<%= ctx %>/registro">¿No tienes una cuenta? Regístrate</a></p>
    </div></div>
</main>
</body>
</html>
