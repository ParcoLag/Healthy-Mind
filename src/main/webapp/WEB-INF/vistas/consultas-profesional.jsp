<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.ConsultaMensaje, healthymind.modelo.ResumenConsulta" %>
<% String tituloPagina = "Consultas"; %>
<%@ include file="cabecera.jsp" %>
<%
    Usuario paciente = (Usuario) request.getAttribute("paciente");
    List<ResumenConsulta> conversaciones = (List<ResumenConsulta>) request.getAttribute("conversaciones");
    List<ConsultaMensaje> mensajes = (List<ConsultaMensaje>) request.getAttribute("mensajes");
    String error = (String) request.getAttribute("error");
    String mensajeEscrito = (String) request.getAttribute("mensajeEscrito");
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<style>
    .hilo { display: flex; flex-direction: column; gap: .7rem; max-height: 55vh; overflow-y: auto; padding: .25rem; }
    .burbuja { max-width: 78%; padding: .65rem .9rem; border-radius: 1.1rem; line-height: 1.4; word-wrap: break-word; }
    .burbuja small { display: block; opacity: .75; font-size: .72rem; margin-top: .25rem; }
    .burbuja.propia { align-self: flex-end; background: #1f6f5c; color: #fff; border-bottom-right-radius: .3rem; }
    .burbuja.ajena { align-self: flex-start; background: #e6f0fb; color: #1d3f63; border-bottom-left-radius: .3rem; }
    .burbuja .quien { font-weight: 800; font-size: .8rem; }
</style>
<% if (paciente == null) { %>
<h1 class="h4 fw-bold">Consultas de pacientes</h1>
<p class="text-secondary">Responde las consultas que envían los pacientes. Las que tienen mensajes nuevos aparecen primero.</p>
<% if (conversaciones.isEmpty()) { %>
    <div class="card tarjeta"><div class="card-body text-secondary">Todavía no hay consultas de pacientes.</div></div>
<% } else { %>
<div class="card tarjeta"><div class="table-responsive">
<table class="table align-middle mb-0">
    <thead><tr><th>Paciente</th><th>Último mensaje</th><th>Fecha</th><th class="text-center">Nuevos</th><th></th></tr></thead>
    <tbody>
    <% for (ResumenConsulta r : conversaciones) {
           String ultimo = r.getUltimoMensaje() == null ? "" : r.getUltimoMensaje();
           if (ultimo.length() > 70) { ultimo = ultimo.substring(0, 70) + "..."; } %>
        <tr>
            <td class="fw-bold"><%= HtmlUtil.escapar(r.getNombre()) %></td>
            <td class="text-secondary"><%= HtmlUtil.escapar(ultimo) %></td>
            <td><%= formato.format(r.getUltimaFecha()) %></td>
            <td class="text-center"><% if (r.getNoLeidos() > 0) { %><span class="badge text-bg-danger"><%= r.getNoLeidos() %></span><% } else { %>-<% } %></td>
            <td class="text-end"><a class="btn btn-sm btn-outline-primary" href="<%= ctx %>/profesional/consultas?paciente=<%= r.getIdPaciente() %>">Abrir</a></td>
        </tr>
    <% } %>
    </tbody>
</table>
</div></div>
<% } %>
<% } else { %>
<a class="volver" href="<%= ctx %>/profesional/consultas"><i class="bi bi-arrow-left"></i>Volver a consultas</a>
<h1 class="h4 fw-bold mt-2 mb-0"><%= HtmlUtil.escapar(paciente.getNombre()) %></h1>
<p class="text-secondary"><%= HtmlUtil.escapar(paciente.getCorreo()) %> ·
    <a href="<%= ctx %>/profesional/paciente?id=<%= paciente.getIdUsuario() %>">Ver resultados del paciente</a></p>

<div class="card tarjeta mb-3"><div class="card-body">
    <% if (mensajes.isEmpty()) { %>
        <p class="text-secondary mb-0">Este paciente aún no ha enviado consultas.</p>
    <% } else { %>
    <div class="hilo" id="hilo">
        <% for (ConsultaMensaje m : mensajes) {
               boolean delPaciente = m.getIdAutor() == paciente.getIdUsuario(); %>
        <div class="burbuja <%= delPaciente ? "ajena" : "propia" %>">
            <span class="quien"><%= HtmlUtil.escapar(m.getAutor()) %></span><br>
            <%= HtmlUtil.escapar(m.getMensaje()).replace("\n", "<br>") %>
            <small><%= formato.format(m.getFecha()) %></small>
        </div>
        <% } %>
    </div>
    <% } %>
</div></div>

<div class="card tarjeta"><div class="card-body">
    <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>
    <form action="<%= ctx %>/profesional/consultas?paciente=<%= paciente.getIdUsuario() %>" method="post">
        <label for="mensaje" class="form-label">Tu respuesta</label>
        <textarea class="form-control mb-2" id="mensaje" name="mensaje" rows="3" minlength="2" maxlength="1000"
                  required><%= HtmlUtil.escapar(mensajeEscrito) %></textarea>
        <button type="submit" class="btn btn-primary"><i class="bi bi-send me-1"></i>Responder</button>
    </form>
</div></div>
<script>
    var hilo = document.getElementById("hilo");
    if (hilo) { hilo.scrollTop = hilo.scrollHeight; }
    setInterval(function () {
        var caja = document.getElementById("mensaje");
        if (caja && caja.value.trim() === "" && document.activeElement !== caja) { location.reload(); }
    }, 20000);
</script>
<% } %>
<%@ include file="pie.jsp" %>
