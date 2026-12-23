<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.text.SimpleDateFormat, healthymind.modelo.ResultadoEvaluacion" %>
<% String tituloPagina = "Resultado de la evaluación"; %>
<%@ include file="cabecera.jsp" %>
<%
    ResultadoEvaluacion resultado = (ResultadoEvaluacion) request.getAttribute("resultado");
    String explicacion = (String) request.getAttribute("explicacion");
    boolean requiereAtencion = (Boolean) request.getAttribute("requiereAtencion");
    boolean esDelUsuario = (Boolean) request.getAttribute("esDelUsuario");
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<% if (esDelUsuario) { %>
<a class="volver" href="<%= ctx %>/evaluaciones"><i class="bi bi-arrow-left"></i>Volver a evaluaciones</a>
<% } else { %>
<a class="volver" href="<%= ctx %>/profesional/paciente?id=<%= resultado.getIdUsuario() %>"><i class="bi bi-arrow-left"></i>Volver al paciente</a>
<% } %>
<h1 class="h4 fw-bold mt-2"><%= HtmlUtil.escapar(resultado.getNombreTest()) %></h1>
<p class="text-secondary"><%= formato.format(resultado.getFecha()) %></p>

<% if (resultado.isAlerta()) { %>
<div class="alert alert-danger">
    <h2 class="h6 fw-bold"><i class="bi bi-heart-pulse-fill me-1"></i>
        <%= esDelUsuario ? "Gracias por contarlo. No estás solo(a)." : "Alerta de riesgo: el paciente marcó pensamientos de hacerse daño." %></h2>
    <% if (esDelUsuario) { %>
    <p class="mb-2">Marcaste que has tenido pensamientos de hacerte daño o de que estarías mejor sin vivir. Eso merece atención.
        Por favor habla hoy con alguien de confianza o con un profesional de la salud.</p>
    <p class="mb-0">Si estás en peligro o sientes que puedes hacerte daño ahora mismo, llama a la línea de emergencias
        <strong>123</strong> o acude al servicio de urgencias más cercano.</p>
    <% } else { %>
    <p class="mb-0">Se recomienda contactar al paciente lo antes posible y valorar el riesgo.</p>
    <% } %>
</div>
<% } %>

<div class="card tarjeta mb-3"><div class="card-body p-4">
    <div class="text-secondary">Puntaje</div>
    <div class="display-5 fw-bold"><%= resultado.getPuntaje() %> <span class="fs-5 text-secondary">de <%= resultado.getPuntajeMax() %></span></div>
    <p class="mt-2 mb-1">Nivel: <span class="badge <%= requiereAtencion ? "text-bg-warning" : "text-bg-success" %> fs-6"><%= HtmlUtil.escapar(resultado.getNivel()) %></span></p>
    <p class="mb-0"><%= HtmlUtil.escapar(explicacion) %></p>
</div></div>

<div class="alert alert-secondary">
    <i class="bi bi-info-circle me-1"></i>Este resultado <strong>no es un diagnóstico</strong>. Solo un profesional de la salud
    puede interpretarlo junto con tu historia personal.
</div>

<% if (esDelUsuario) { %>
<a class="btn btn-primary" href="<%= ctx %>/consultas"><i class="bi bi-chat-dots me-1"></i>Hablar con un profesional</a>
<a class="btn btn-outline-primary" href="<%= ctx %>/evaluaciones">Ver mis evaluaciones</a>
<% } else { %>
<a class="btn btn-primary" href="<%= ctx %>/profesional/consultas?paciente=<%= resultado.getIdUsuario() %>"><i class="bi bi-chat-dots me-1"></i>Escribirle al paciente</a>
<% } %>
<%@ include file="pie.jsp" %>
