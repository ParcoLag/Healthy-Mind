<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map, java.util.HashMap, healthymind.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    Map<String, String> datos = (Map<String, String>) request.getAttribute("datos");
    if (datos == null) { datos = new HashMap<>(); }
    String categoria = datos.getOrDefault("categoria", "");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind - Crear cuenta</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body class="pagina-publica">
<main class="container py-5" style="max-width: 560px;">
    <div class="text-center mb-3">
        <div class="marca fs-2">HEALTHY<span>MIND</span></div>
    </div>
    <div class="card tarjeta"><div class="card-body p-4">
        <h1 class="h4 fw-bold mb-3">Crear cuenta</h1>
        <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>

        <form action="<%= ctx %>/registro" method="post">
            <div class="mb-3">
                <label for="nombre" class="form-label">Nombre completo</label>
                <input type="text" class="form-control" id="nombre" name="nombre" maxlength="100"
                       value="<%= HtmlUtil.escapar(datos.get("nombre")) %>" required>
            </div>
            <div class="row">
                <div class="col-4 mb-3">
                    <label for="edad" class="form-label">Edad</label>
                    <input type="number" class="form-control" id="edad" name="edad" min="1" max="120"
                           value="<%= HtmlUtil.escapar(datos.get("edad")) %>" required>
                </div>
                <div class="col-8 mb-3">
                    <label for="categoria" class="form-label">Categoría de edad</label>
                    <select class="form-select" id="categoria" name="categoria">
                        <option value="">Según mi edad</option>
                        <option value="JOVEN" <%= "JOVEN".equals(categoria) ? "selected" : "" %>>Joven (hasta 25)</option>
                        <option value="ADULTO" <%= "ADULTO".equals(categoria) ? "selected" : "" %>>Adulto (26 a 59)</option>
                        <option value="ADULTO_MAYOR" <%= "ADULTO_MAYOR".equals(categoria) ? "selected" : "" %>>Adulto mayor (60 o más)</option>
                    </select>
                </div>
            </div>
            <div class="mb-3">
                <label for="correo" class="form-label">Correo electrónico</label>
                <input type="email" class="form-control" id="correo" name="correo" maxlength="150"
                       value="<%= HtmlUtil.escapar(datos.get("correo")) %>" required>
            </div>
            <div class="row">
                <div class="col-6 mb-3">
                    <label for="contrasena" class="form-label">Contraseña (mínimo 8)</label>
                    <input type="password" class="form-control" id="contrasena" name="contrasena" minlength="8" required>
                </div>
                <div class="col-6 mb-3">
                    <label for="confirmar" class="form-label">Confirmar contraseña</label>
                    <input type="password" class="form-control" id="confirmar" name="confirmar" minlength="8" required>
                </div>
            </div>
            <div class="row">
                <div class="col-6 mb-3">
                    <label for="nacionalidad" class="form-label">Nacionalidad</label>
                    <input type="text" class="form-control" id="nacionalidad" name="nacionalidad"
                           value="<%= HtmlUtil.escapar(datos.get("nacionalidad")) %>">
                </div>
                <div class="col-6 mb-3">
                    <label for="telefono" class="form-label">Teléfono</label>
                    <input type="text" class="form-control" id="telefono" name="telefono"
                           value="<%= HtmlUtil.escapar(datos.get("telefono")) %>">
                </div>
            </div>
            <button type="submit" class="btn btn-primary w-100">Crear cuenta</button>
        </form>
        <p class="text-center small mt-3 mb-0"><a href="<%= ctx %>/login">¿Ya tienes cuenta? Inicia sesión</a></p>
    </div></div>
</main>
</body>
</html>
