<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="healthymind.modelo.Usuario, healthymind.util.HtmlUtil" %>
<%
    Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
    String ctx = request.getContextPath();
    int noLeidas = new healthymind.dao.NotificacionDAO().contarNoLeidas(usuarioSesion.getIdUsuario());
    String iniciales = usuarioSesion.getNombre().trim().isEmpty() ? "?"
            : usuarioSesion.getNombre().trim().substring(0, 1).toUpperCase();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind - <%= tituloPagina %></title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body>
<nav class="navbar navbar-expand-md bg-white border-bottom">
    <div class="container">
        <a class="navbar-brand marca" href="<%= ctx %>/inicio">HEALTHY<span>MIND</span></a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menu"
                aria-controls="menu" aria-expanded="false" aria-label="Abrir menú">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="menu">
            <ul class="navbar-nav me-auto">
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/inicio">Inicio</a></li>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/actividades">Actividades</a></li>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/progreso">Mi progreso</a></li>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/foro">Foro</a></li>
                <% if (usuarioSesion.esProfesional() || usuarioSesion.esAdministrador()) { %>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/profesional/pacientes">Pacientes</a></li>
                <% } %>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/perfil">Mi perfil</a></li>
                <% if (usuarioSesion.esAdministrador()) { %>
                <li class="nav-item"><a class="nav-link" href="<%= ctx %>/admin/usuarios">Usuarios</a></li>
                <% } %>
            </ul>
            <a class="btn btn-light btn-sm position-relative me-2" href="<%= ctx %>/notificaciones" title="Notificaciones">🔔<% if (noLeidas > 0) { %><span class="badge text-bg-danger ms-1"><%= noLeidas %></span><% } %></a>
            <span class="me-2 small text-secondary"><%= HtmlUtil.escapar(usuarioSesion.getNombre()) %>
                <span class="badge text-bg-light border"><%= HtmlUtil.escapar(usuarioSesion.getTipoUsuario()) %></span></span>
            <a class="avatar me-3 text-decoration-none" href="<%= ctx %>/perfil" title="Mi perfil"><%= HtmlUtil.escapar(iniciales) %></a>
            <a class="btn btn-outline-secondary btn-sm" href="<%= ctx %>/logout">Cerrar sesión</a>
        </div>
    </div>
</nav>
<main class="container py-4">
