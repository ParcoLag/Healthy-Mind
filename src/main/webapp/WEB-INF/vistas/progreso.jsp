<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.*" %>
<% String tituloPagina = "Mi progreso"; %>
<%@ include file="cabecera.jsp" %>
<%
    int racha = (Integer) request.getAttribute("racha");
    int totalSesiones = (Integer) request.getAttribute("totalSesiones");
    List<Comparativa> comparativas = (List<Comparativa>) request.getAttribute("comparativas");
    List<SesionJuego> historial = (List<SesionJuego>) request.getAttribute("historial");
    List<Logro> logros = (List<Logro>) request.getAttribute("logros");
    List<Retroalimentacion> retros = (List<Retroalimentacion>) request.getAttribute("retroalimentaciones");
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<h1 class="h4 fw-bold mb-3">Mi progreso</h1>

<div class="row g-3 mb-4">
    <div class="col-6 col-md-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Racha</div>
        <div class="h2 fw-bold mb-0">🔥 <%= racha %></div><small class="text-secondary">días seguidos</small>
    </div></div></div>
    <div class="col-6 col-md-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Sesiones</div>
        <div class="h2 fw-bold mb-0"><%= totalSesiones %></div><small class="text-secondary">jugadas en total</small>
    </div></div></div>
</div>

<h2 class="h5 fw-bold">Comparar mis sesiones</h2>
<div class="row g-3 mb-4">
<% for (Comparativa c : comparativas) { %>
    <div class="col-md-6"><div class="card tarjeta h-100"><div class="card-body">
        <div class="etiqueta"><%= HtmlUtil.escapar(c.getJuego().toUpperCase()) %></div>
        <% if (c.getTotal() == 0) { %>
            <p class="text-secondary mb-0">Aún no has jugado.</p>
        <% } else { %>
            <p class="mb-1">Última sesión: <strong><%= c.getUltimo() %></strong> puntos</p>
            <% if (c.getAnterior() != null) {
                   int dif = c.getUltimo() - c.getAnterior(); %>
                <p class="mb-1">Sesión anterior: <strong><%= c.getAnterior() %></strong>
                    <span class="badge <%= dif >= 0 ? "text-bg-success" : "text-bg-secondary" %>">
                        <%= dif > 0 ? "+" : "" %><%= dif %></span></p>
            <% } else { %>
                <p class="mb-1 text-secondary">Juega otra vez para poder comparar.</p>
            <% } %>
            <p class="mb-0 text-secondary small">Mejor puntaje: <%= c.getMejor() %> · Sesiones: <%= c.getTotal() %></p>
        <% } %>
    </div></div></div>
<% } %>
</div>

<h2 class="h5 fw-bold">Logros</h2>
<div class="row g-3 mb-4">
<% for (Logro l : logros) { %>
    <div class="col-6 col-md-4"><div class="card tarjeta h-100 <%= l.isDesbloqueado() ? "" : "opacity-50" %>"><div class="card-body">
        <div class="fw-bold"><%= l.isDesbloqueado() ? "⭐" : "🔒" %> <%= HtmlUtil.escapar(l.getNombre()) %></div>
        <small class="text-secondary"><%= HtmlUtil.escapar(l.getDescripcion()) %></small>
    </div></div></div>
<% } %>
</div>

<h2 class="h5 fw-bold">Retroalimentación de tu profesional</h2>
<% if (retros.isEmpty()) { %>
    <p class="text-secondary mb-4">Todavía no has recibido retroalimentación.</p>
<% } else { %>
<div class="mb-4">
<% for (Retroalimentacion r : retros) { %>
    <div class="card tarjeta mb-2"><div class="card-body py-3">
        <div><strong><%= HtmlUtil.escapar(r.getProfesional()) %></strong>
            <small class="text-secondary ms-2"><%= formato.format(r.getFecha()) %></small></div>
        <% if (r.getJuego() != null) { %>
        <div class="small text-secondary">Sobre: <%= HtmlUtil.escapar(r.getJuego()) %> (<%= r.getPuntaje() %> pts)</div>
        <% } %>
        <div class="mt-1"><%= HtmlUtil.escapar(r.getMensaje()).replace("\n", "<br>") %></div>
    </div></div>
<% } %>
</div>
<% } %>

<h2 class="h5 fw-bold">Historial</h2>
<% if (historial.isEmpty()) { %>
    <div class="alert alert-info">Todavía no hay sesiones. <a href="<%= ctx %>/actividades">Elige una actividad</a>.</div>
<% } else { %>
<div class="card tarjeta"><div class="table-responsive">
<table class="table mb-0">
    <thead><tr><th>Fecha</th><th>Juego</th><th>Detalle</th><th class="text-end">Puntaje</th></tr></thead>
    <tbody>
    <% for (SesionJuego s : historial) { %>
        <tr>
            <td><%= formato.format(s.getFecha()) %></td>
            <td><%= HtmlUtil.escapar(s.getJuego()) %></td>
            <td class="text-secondary"><%= HtmlUtil.escapar(s.getDetalle()) %></td>
            <td class="text-end fw-bold"><%= s.getPuntaje() %></td>
        </tr>
    <% } %>
    </tbody>
</table></div></div>
<% } %>
<%@ include file="pie.jsp" %>
