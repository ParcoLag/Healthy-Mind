<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.*" %>
<% String tituloPagina = "Resultados del paciente"; %>
<%@ include file="cabecera.jsp" %>
<%!
    private String conSaltos(String texto) {
        return HtmlUtil.escapar(texto).replace("\n", "<br>");
    }
%>
<%
    Usuario paciente = (Usuario) request.getAttribute("paciente");
    int racha = (Integer) request.getAttribute("racha");
    int totalSesiones = (Integer) request.getAttribute("totalSesiones");
    int logrosDesbloqueados = (Integer) request.getAttribute("logrosDesbloqueados");
    List<Comparativa> comparativas = (List<Comparativa>) request.getAttribute("comparativas");
    List<SesionJuego> historial = (List<SesionJuego>) request.getAttribute("historial");
    List<Retroalimentacion> retros = (List<Retroalimentacion>) request.getAttribute("retroalimentaciones");
    String error = (String) request.getAttribute("error");
    String mensajeEscrito = (String) request.getAttribute("mensajeEscrito");
    boolean guardado = "1".equals(request.getParameter("ok"));
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<a class="volver" href="<%= ctx %>/profesional/pacientes"><i class="bi bi-arrow-left"></i>Volver a pacientes</a>
<h1 class="h4 fw-bold mt-2 mb-0"><%= HtmlUtil.escapar(paciente.getNombre()) %></h1>
<p class="text-secondary"><%= HtmlUtil.escapar(paciente.getCorreo()) %> · <%= paciente.getEdad() %> años ·
    <%= HtmlUtil.escapar(paciente.getCategoriaEdad() == null ? "" : paciente.getCategoriaEdad().replace("_", " ")) %></p>

<div class="row g-3 mb-4">
    <div class="col-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Sesiones</div><div class="h2 fw-bold mb-0"><%= totalSesiones %></div></div></div></div>
    <div class="col-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Racha</div><div class="h2 fw-bold mb-0">🔥 <%= racha %></div></div></div></div>
    <div class="col-4"><div class="card tarjeta"><div class="card-body">
        <div class="text-secondary">Logros</div><div class="h2 fw-bold mb-0"><%= logrosDesbloqueados %></div></div></div></div>
</div>

<%
    ActividadPaciente act = (ActividadPaciente) request.getAttribute("resumen");
    List<ResultadoEvaluacion> evaluaciones = (List<ResultadoEvaluacion>) request.getAttribute("ultimasEvaluaciones");
%>
<h2 class="h5 fw-bold">Resumen de actividad en HealthyMind</h2>
<div class="card tarjeta mb-4"><div class="card-body">
    <div class="row g-3">
        <div class="col-6 col-md-4"><div class="text-secondary small">Actividades</div>
            <div class="fw-bold"><%= act.getActividadesCompletadas() %> completadas · <%= act.getActividadesEnProgreso() %> en progreso</div></div>
        <div class="col-6 col-md-4"><div class="text-secondary small">Juegos</div>
            <div class="fw-bold"><%= act.getSesionesJuego() %> sesiones<%= act.getUltimaSesion() == null ? "" : " · última " + formato.format(act.getUltimaSesion()) %></div></div>
        <div class="col-6 col-md-4"><div class="text-secondary small">Foro</div>
            <div class="fw-bold"><%= act.getTemasForo() %> temas · <%= act.getComentariosForo() %> comentarios</div></div>
        <div class="col-6 col-md-4"><div class="text-secondary small">Consultas enviadas</div>
            <div class="fw-bold"><%= act.getMensajesConsulta() %><%= act.getUltimaConsulta() == null ? "" : " · última " + formato.format(act.getUltimaConsulta()) %></div></div>
        <div class="col-6 col-md-4"><div class="text-secondary small">Retroalimentación recibida</div>
            <div class="fw-bold"><%= act.getRetroalimentaciones() %></div></div>
        <div class="col-6 col-md-4"><div class="text-secondary small">Evaluaciones realizadas</div>
            <div class="fw-bold"><%= act.getEvaluaciones() %><%= act.getUltimaEvaluacion() == null ? "" : " · última " + formato.format(act.getUltimaEvaluacion()) %></div></div>
    </div>
    <hr>
    <a class="btn btn-sm btn-outline-primary" href="<%= ctx %>/profesional/consultas?paciente=<%= paciente.getIdUsuario() %>"><i class="bi bi-chat-dots me-1"></i>Ver o responder consultas</a>
</div></div>

<h2 class="h5 fw-bold">Evaluaciones (última de cada tipo)</h2>
<% if (evaluaciones.isEmpty()) { %>
    <div class="alert alert-info">Este paciente todavía no ha respondido evaluaciones.</div>
<% } else { %>
<div class="card tarjeta mb-4"><div class="table-responsive">
<table class="table align-middle mb-0">
    <thead><tr><th>Evaluación</th><th>Fecha</th><th class="text-center">Puntaje</th><th>Nivel</th><th></th></tr></thead>
    <tbody>
    <% for (ResultadoEvaluacion ev : evaluaciones) { %>
        <tr>
            <td class="fw-bold"><%= HtmlUtil.escapar(ev.getNombreTest()) %>
                <% if (ev.isAlerta()) { %><span class="badge text-bg-danger ms-1">Alerta de riesgo</span><% } %></td>
            <td><%= formato.format(ev.getFecha()) %></td>
            <td class="text-center"><%= ev.getPuntaje() %> / <%= ev.getPuntajeMax() %></td>
            <td><%= HtmlUtil.escapar(ev.getNivel()) %></td>
            <td class="text-end"><a class="btn btn-sm btn-outline-primary" href="<%= ctx %>/evaluaciones/resultado?id=<%= ev.getIdResultado() %>">Ver</a></td>
        </tr>
    <% } %>
    </tbody>
</table></div></div>
<% } %>

<h2 class="h5 fw-bold">Evolución por juego</h2>
<div class="row g-3 mb-4">
<% for (Comparativa c : comparativas) { %>
    <div class="col-md-6"><div class="card tarjeta h-100"><div class="card-body">
        <div class="etiqueta"><%= HtmlUtil.escapar(c.getJuego().toUpperCase()) %></div>
        <% if (c.getTotal() == 0) { %>
            <p class="text-secondary mb-0">Aún no ha jugado.</p>
        <% } else { %>
            <p class="mb-1">Última sesión: <strong><%= c.getUltimo() %></strong> puntos</p>
            <% if (c.getAnterior() != null) {
                   int dif = c.getUltimo() - c.getAnterior(); %>
                <p class="mb-1">Sesión anterior: <strong><%= c.getAnterior() %></strong>
                    <span class="badge <%= dif >= 0 ? "text-bg-success" : "text-bg-secondary" %>"><%= dif > 0 ? "+" : "" %><%= dif %></span></p>
            <% } %>
            <p class="mb-0 text-secondary small">Mejor puntaje: <%= c.getMejor() %> · Sesiones: <%= c.getTotal() %></p>
        <% } %>
    </div></div></div>
<% } %>
</div>

<h2 class="h5 fw-bold">Historial de sesiones</h2>
<% if (historial.isEmpty()) { %>
    <div class="alert alert-info">Este paciente todavía no tiene sesiones.</div>
<% } else { %>
<div class="card tarjeta mb-4"><div class="table-responsive">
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

<h2 class="h5 fw-bold">Retroalimentación</h2>
<div class="card tarjeta mb-3"><div class="card-body p-4">
    <% if (guardado) { %><div class="alert alert-success">La retroalimentación se envió al paciente.</div><% } %>
    <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>
    <form action="<%= ctx %>/profesional/paciente" method="post">
        <input type="hidden" name="id" value="<%= paciente.getIdUsuario() %>">
        <div class="mb-3">
            <label for="idSesion" class="form-label">Sesión a la que se refiere (opcional)</label>
            <select class="form-select" id="idSesion" name="idSesion">
                <option value="0">Comentario general</option>
                <% for (SesionJuego s : historial) { %>
                <option value="<%= s.getIdSesion() %>"><%= formato.format(s.getFecha()) %> · <%= HtmlUtil.escapar(s.getJuego()) %> · <%= s.getPuntaje() %> pts</option>
                <% } %>
            </select>
        </div>
        <div class="mb-3">
            <label for="mensaje" class="form-label">Mensaje para el paciente</label>
            <textarea class="form-control" id="mensaje" name="mensaje" rows="3" minlength="5" maxlength="1000"
                      required><%= HtmlUtil.escapar(mensajeEscrito) %></textarea>
        </div>
        <button type="submit" class="btn btn-primary">Enviar retroalimentación</button>
    </form>
</div></div>

<% if (retros.isEmpty()) { %><p class="text-secondary">Aún no hay retroalimentación para este paciente.</p><% } %>
<% for (Retroalimentacion r : retros) { %>
    <div class="card tarjeta mb-2"><div class="card-body py-3">
        <div><strong><%= HtmlUtil.escapar(r.getProfesional()) %></strong>
            <small class="text-secondary ms-2"><%= formato.format(r.getFecha()) %></small></div>
        <% if (r.getJuego() != null) { %>
        <div class="small text-secondary">Sobre: <%= HtmlUtil.escapar(r.getJuego()) %> (<%= r.getPuntaje() %> pts)</div>
        <% } %>
        <div class="mt-1"><%= conSaltos(r.getMensaje()) %></div>
    </div></div>
<% } %>
<%@ include file="pie.jsp" %>
