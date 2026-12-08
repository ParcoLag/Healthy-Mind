<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind</title>
    <%-- Framework Bootstrap 5 (estilos) --%>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <%@ include file="encabezado.jsp" %>
    <main class="container">
        <div class="card shadow-sm"><div class="card-body p-4">
            <h1 class="h3 fw-bold">Módulo de usuarios</h1>
            <p class="text-secondary">Registra, consulta y elimina usuarios de HealthyMind. Los datos se guardan en MySQL.</p>
            <a href="registro.html" class="btn btn-primary">Registrar usuario</a>
            <a href="listar" class="btn btn-outline-primary">Ver usuarios</a>
        </div></div>
    </main>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
