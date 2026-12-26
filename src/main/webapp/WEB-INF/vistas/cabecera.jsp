<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="healthymind.modelo.Usuario, healthymind.util.HtmlUtil" %>
<%
    Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
    String ctx = request.getContextPath();
    String ruta = request.getRequestURI().substring(ctx.length());
    int noLeidas = new healthymind.dao.NotificacionDAO().contarNoLeidas(usuarioSesion.getIdUsuario());
    String iniciales = usuarioSesion.getNombre().trim().isEmpty() ? "?"
            : usuarioSesion.getNombre().trim().substring(0, 1).toUpperCase();
    boolean enInicio = ruta.startsWith("/inicio");
    boolean enActividades = ruta.startsWith("/actividades") || ruta.startsWith("/juegos");
    boolean enProgreso = ruta.startsWith("/progreso");
    boolean enForo = ruta.startsWith("/foro");
    boolean esProfesional = usuarioSesion.esProfesional();
    boolean esAdmin = usuarioSesion.esAdministrador();
    boolean enEvaluaciones = ruta.startsWith("/evaluaciones");
    boolean enConsultas = ruta.startsWith("/consultas") || ruta.startsWith("/profesional/consultas");
    boolean enPacientes = ruta.startsWith("/profesional") && !ruta.startsWith("/profesional/consultas");
    healthymind.dao.ConsultaDAO consultaDao = new healthymind.dao.ConsultaDAO();
    int consultasNuevas = esProfesional ? consultaDao.contarNoLeidasProfesional(usuarioSesion.getIdUsuario())
            : (esAdmin ? 0 : consultaDao.contarNoLeidasPaciente(usuarioSesion.getIdUsuario()));
    boolean enPerfil = ruta.startsWith("/perfil");
    boolean enUsuarios = ruta.startsWith("/admin");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>HealthyMind - <%= tituloPagina %></title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body>
<aside class="menu-lateral">
    <a class="logo" href="<%= ctx %>/inicio"><i class="bi bi-heart-pulse-fill"></i>HEALTHY<br>MIND</a>
    <nav>
        <a class="item<%= enInicio ? " activo" : "" %>" href="<%= ctx %>/inicio"><i class="bi bi-house-heart"></i>Inicio</a>
        <a class="item<%= enActividades ? " activo" : "" %>" href="<%= ctx %>/actividades"><i class="bi bi-controller"></i>Actividades</a>
        <a class="item<%= enProgreso ? " activo" : "" %>" href="<%= ctx %>/progreso"><i class="bi bi-graph-up-arrow"></i>Progreso</a>
        <a class="item<%= enForo ? " activo" : "" %>" href="<%= ctx %>/foro"><i class="bi bi-chat-heart"></i>Foro</a>
        <% if (!esAdmin) { %>
        <a class="item<%= enConsultas ? " activo" : "" %>" href="<%= ctx %><%= esProfesional ? "/profesional/consultas" : "/consultas" %>"><i class="bi bi-chat-dots"></i>Consultas<% if (consultasNuevas > 0) { %><span style="position:absolute;top:2px;right:10px;min-width:18px;height:18px;padding:0 5px;border-radius:9px;background:#fff;color:#174f42;font-size:.68rem;font-weight:800;line-height:18px;text-align:center"><%= consultasNuevas %></span><% } %></a>
        <% } %>
        <% if (!esProfesional && !esAdmin) { %>
        <a class="item<%= enEvaluaciones ? " activo" : "" %>" href="<%= ctx %>/evaluaciones"><i class="bi bi-clipboard2-pulse"></i>Evaluaciones</a>
        <% } %>
        <% if (esProfesional) { %>
        <a class="item<%= enPacientes ? " activo" : "" %>" href="<%= ctx %>/profesional/pacientes"><i class="bi bi-people"></i>Pacientes</a>
        <% } %>
        <% if (usuarioSesion.esAdministrador()) { %>
        <a class="item<%= enUsuarios ? " activo" : "" %>" href="<%= ctx %>/admin/usuarios"><i class="bi bi-shield-lock"></i>Usuarios</a>
        <% } %>
        <a class="item<%= enPerfil ? " activo" : "" %>" href="<%= ctx %>/perfil"><i class="bi bi-person-circle"></i>Perfil</a>
    </nav>
</aside>
<div class="contenido">
    <header class="barra-superior">
        <h2 class="titulo"><%= tituloPagina %></h2>
        <a class="boton-icono" href="<%= ctx %>/notificaciones" title="Notificaciones" aria-label="Notificaciones">
            <i class="bi bi-bell"></i><% if (noLeidas > 0) { %><span class="contador"><%= noLeidas %></span><% } %>
        </a>
        <a class="usuario-chip" href="<%= ctx %>/perfil" title="Mi perfil">
            <span class="avatar"><%= HtmlUtil.escapar(iniciales) %></span>
            <span class="nombre"><%= HtmlUtil.escapar(usuarioSesion.getNombre()) %>
                <small><%= HtmlUtil.escapar(usuarioSesion.getTipoUsuario()) %></small></span>
        </a>
        <a class="boton-icono" href="<%= ctx %>/logout" title="Cerrar sesión" aria-label="Cerrar sesión"><i class="bi bi-box-arrow-right"></i></a>
    </header>
<main class="area-principal">
