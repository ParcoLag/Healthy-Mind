<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, healthymind.modelo.Actividad" %>
<% String tituloPagina = "Actividades"; %>
<%@ include file="cabecera.jsp" %>
<%
    List<Actividad> actividades = (List<Actividad>) request.getAttribute("actividades");
%>
<%!
    // Actividades que tienen juego propio dentro de la aplicación
    private String urlJuego(String titulo) {
        if ("Memoria de parejas".equals(titulo)) { return "/juegos/memoria"; }
        if ("Respiracion guiada".equals(titulo)) { return "/juegos/respiracion"; }
        return null;
    }
%>
<h1 class="h4 fw-bold">Actividades</h1>
<p class="text-secondary">Elige una actividad y avanza a tu ritmo.</p>

<% if (actividades.isEmpty()) { %>
    <div class="alert alert-info">Todavía no hay actividades disponibles.</div>
<% } %>

<div class="row g-3">
<% for (Actividad a : actividades) {
       String estado = a.getEstadoUsuario();
       String urlJuego = urlJuego(a.getTitulo()); %>
    <div class="col-md-6 col-lg-4">
        <div class="card tarjeta h-100"><div class="card-body d-flex flex-column">
            <div class="etiqueta"><%= HtmlUtil.escapar(a.getCategoria().toUpperCase()) %></div>
            <h2 class="h5 fw-bold"><%= HtmlUtil.escapar(a.getTitulo()) %></h2>
            <p class="text-secondary flex-grow-1"><%= HtmlUtil.escapar(a.getDescripcion()) %></p>
            <div class="d-flex justify-content-between align-items-center">
                <small class="text-secondary"><%= (int) a.getTiempo() %> min</small>
                <% if (urlJuego != null) { %>
                    <% if ("COMPLETADA".equals(estado)) { %><span class="badge text-bg-success me-2">Completada</span><% } %>
                    <a class="btn btn-sm btn-primary" href="<%= ctx + urlJuego %>">Jugar</a>
                <% } else if ("COMPLETADA".equals(estado)) { %>
                    <span class="badge text-bg-success">Completada</span>
                <% } else if ("EN_PROGRESO".equals(estado)) { %>
                    <form action="<%= ctx %>/actividades" method="post" class="m-0">
                        <input type="hidden" name="accion" value="completar">
                        <input type="hidden" name="id" value="<%= a.getIdActividad() %>">
                        <button class="btn btn-sm btn-outline-primary" type="submit">Marcar completada</button>
                    </form>
                <% } else { %>
                    <form action="<%= ctx %>/actividades" method="post" class="m-0">
                        <input type="hidden" name="accion" value="comenzar">
                        <input type="hidden" name="id" value="<%= a.getIdActividad() %>">
                        <button class="btn btn-sm btn-primary" type="submit">Comenzar</button>
                    </form>
                <% } %>
            </div>
        </div></div>
    </div>
<% } %>
</div>
<%@ include file="pie.jsp" %>
