<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% String tituloPagina = "Inicio"; %>
<%@ include file="cabecera.jsp" %>
<%
    int completadas = (Integer) request.getAttribute("completadas");
    int logros = (Integer) request.getAttribute("logros");
    int racha = (Integer) request.getAttribute("racha");
    String primerNombre = usuarioSesion.getNombre().trim().split("\\s+")[0];
    String categoria = usuarioSesion.getCategoriaEdad() == null ? "" : usuarioSesion.getCategoriaEdad().replace("_", " ").toLowerCase();
%>
<section class="card tarjeta bienvenida mb-4"><div class="card-body p-4">
    <div class="etiqueta">BIENVENIDO A HEALTHYMIND</div>
    <h1 class="fw-bold">Hola, <%= HtmlUtil.escapar(primerNombre) %> 👋</h1>
    <p class="mb-0">Encuentra actividades para cuidar tu bienestar y avanzar a tu propio ritmo.
        Tu categoría: <strong><%= HtmlUtil.escapar(categoria) %></strong>.</p>
</div></section>

<h2 class="h5 fw-bold">Tu progreso</h2>
<p class="text-secondary">Un pequeño paso también cuenta.</p>
<div class="row g-3">
    <div class="col-md-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Actividades</div><div class="h2 fw-bold mb-0"><%= completadas %></div>
        <small class="text-secondary">completadas</small></div></div></div>
    <div class="col-md-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Logros</div><div class="h2 fw-bold mb-0"><%= logros %></div>
        <small class="text-secondary">desbloqueados</small></div></div></div>
    <div class="col-md-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Racha</div><div class="h2 fw-bold mb-0">🔥 <%= racha %></div>
        <small class="text-secondary">días seguidos</small></div></div></div>
</div>
<a class="btn btn-primary mt-4" href="<%= ctx %>/actividades">Ver actividades</a>
<%@ include file="pie.jsp" %>
