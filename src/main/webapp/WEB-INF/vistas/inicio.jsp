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
<section class="card tarjeta bienvenida mb-4">
    <img class="ilustracion" src="<%= ctx %>/img/ilustraciones/bienvenida.png" alt="" onerror="this.remove()">
    <div class="card-body p-4 p-md-5">
        <div class="etiqueta">BIENVENIDO A HEALTHYMIND</div>
        <h1 class="display-6 fw-bold">Hola, <%= HtmlUtil.escapar(primerNombre) %></h1>
        <p class="mb-0">Encuentra actividades para cuidar tu bienestar y avanzar a tu propio ritmo.
            Tu categoría: <strong><%= HtmlUtil.escapar(categoria) %></strong>.</p>
    </div>
</section>

<h2 class="h5 fw-bold">Tu progreso</h2>
<p class="text-secondary">Un pequeño paso también cuenta.</p>
<div class="row g-3 mb-4">
    <div class="col-md-4"><div class="card tarjeta"><div class="card-body d-flex align-items-center gap-3">
        <span class="icono-circulo"><i class="bi bi-check2-circle"></i></span>
        <div><div class="h3 fw-bold mb-0"><%= completadas %></div>
        <small class="text-secondary">actividades completadas</small></div></div></div></div>
    <div class="col-md-4"><div class="card tarjeta tarjeta-azul"><div class="card-body d-flex align-items-center gap-3">
        <span class="icono-circulo azul"><i class="bi bi-trophy"></i></span>
        <div><div class="h3 fw-bold mb-0"><%= logros %></div>
        <small class="text-secondary">logros desbloqueados</small></div></div></div></div>
    <div class="col-md-4"><div class="card tarjeta"><div class="card-body d-flex align-items-center gap-3">
        <span class="icono-circulo"><i class="bi bi-fire"></i></span>
        <div><div class="h3 fw-bold mb-0"><%= racha %></div>
        <small class="text-secondary">días seguidos</small></div></div></div></div>
</div>

<h2 class="h5 fw-bold">¿Qué quieres hacer hoy?</h2>
<div class="row g-3">
    <div class="col-6 col-md-3"><a class="atajo atajo-verde" href="<%= ctx %>/actividades"><i class="bi bi-controller"></i>Actividades</a></div>
    <div class="col-6 col-md-3"><a class="atajo atajo-azul" href="<%= ctx %>/foro"><i class="bi bi-chat-heart"></i>Foro</a></div>
    <div class="col-6 col-md-3"><a class="atajo atajo-verde-claro" href="<%= ctx %>/progreso"><i class="bi bi-graph-up-arrow"></i>Mi progreso</a></div>
    <div class="col-6 col-md-3"><a class="atajo atajo-azul-oscuro" href="<%= ctx %>/perfil"><i class="bi bi-person-circle"></i>Mi perfil</a></div>
</div>
<%@ include file="pie.jsp" %>
