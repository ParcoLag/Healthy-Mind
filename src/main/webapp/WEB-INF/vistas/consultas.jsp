<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.ConsultaMensaje" %>
<% String tituloPagina = "Consultas"; %>
<%@ include file="cabecera.jsp" %>
<%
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
<h1 class="h4 fw-bold">Consultas</h1>
<p class="text-secondary">Escríbele a los profesionales de HealthyMind. Te responderán aquí cuando puedan.</p>

<div class="alert alert-warning d-flex gap-2 align-items-start">
    <i class="bi bi-exclamation-triangle-fill"></i>
    <div>Este espacio <strong>no es un servicio de urgencias</strong> y las respuestas no son inmediatas.
        Si estás en peligro o piensas en hacerte daño, llama ya a la línea de emergencias <strong>123</strong>
        o acude al servicio de urgencias más cercano.</div>
</div>

<div class="card tarjeta mb-3"><div class="card-body">
    <% if (mensajes.isEmpty()) { %>
        <p class="text-secondary mb-0">Aún no has enviado consultas. Escribe tu primer mensaje abajo.</p>
    <% } else { %>
    <div class="hilo" id="hilo">
        <% for (ConsultaMensaje m : mensajes) {
               boolean propia = m.getIdAutor() == usuarioSesion.getIdUsuario(); %>
        <div class="burbuja <%= propia ? "propia" : "ajena" %>">
            <% if (!propia) { %><span class="quien"><%= HtmlUtil.escapar(m.getAutor()) %></span><br><% } %>
            <%= HtmlUtil.escapar(m.getMensaje()).replace("\n", "<br>") %>
            <small><%= formato.format(m.getFecha()) %></small>
        </div>
        <% } %>
    </div>
    <% } %>
</div></div>

<div class="card tarjeta"><div class="card-body">
    <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>
    <form action="<%= ctx %>/consultas" method="post">
        <label for="mensaje" class="form-label">Tu consulta</label>
        <textarea class="form-control mb-2" id="mensaje" name="mensaje" rows="3" minlength="2" maxlength="1000"
                  required><%= HtmlUtil.escapar(mensajeEscrito) %></textarea>
        <button type="submit" class="btn btn-primary"><i class="bi bi-send me-1"></i>Enviar consulta</button>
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
<%@ include file="pie.jsp" %>
