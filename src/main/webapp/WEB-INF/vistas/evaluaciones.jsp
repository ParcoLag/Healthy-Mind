<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.EvaluacionTest, healthymind.modelo.ResultadoEvaluacion" %>
<% String tituloPagina = "Evaluaciones"; %>
<%@ include file="cabecera.jsp" %>
<%
    List<EvaluacionTest> tests = (List<EvaluacionTest>) request.getAttribute("tests");
    List<ResultadoEvaluacion> resultados = (List<ResultadoEvaluacion>) request.getAttribute("resultados");
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<h1 class="h4 fw-bold">Evaluaciones</h1>
<p class="text-secondary">Cuestionarios cortos para conocer cómo te has sentido. Te toman unos minutos.</p>

<div class="alert alert-warning d-flex gap-2 align-items-start">
    <i class="bi bi-info-circle-fill"></i>
    <div>Estos cuestionarios <strong>no son un diagnóstico</strong>. Son una orientación para que tú y tu profesional
        conozcan mejor cómo estás. Solo tú y los profesionales de HealthyMind pueden ver tus resultados.</div>
</div>

<div class="row g-3 mb-4">
<% for (EvaluacionTest t : tests) { %>
    <div class="col-md-4"><div class="card tarjeta h-100"><div class="card-body d-flex flex-column">
        <div class="icono-circulo mb-2"><i class="bi bi-clipboard2-pulse"></i></div>
        <h2 class="h6 fw-bold"><%= HtmlUtil.escapar(t.getNombre()) %></h2>
        <p class="text-secondary small flex-grow-1"><%= HtmlUtil.escapar(t.getDescripcion()) %></p>
        <p class="small mb-2"><%= t.getPreguntas().size() %> preguntas</p>
        <a class="btn btn-primary" href="<%= ctx %>/evaluaciones/test?id=<%= t.getIdTest() %>">Comenzar</a>
    </div></div></div>
<% } %>
</div>

<h2 class="h5 fw-bold">Mi historial</h2>
<% if (resultados.isEmpty()) { %>
    <div class="card tarjeta"><div class="card-body text-secondary">Aún no has respondido ninguna evaluación.</div></div>
<% } else { %>
<div class="card tarjeta"><div class="table-responsive">
<table class="table align-middle mb-0">
    <thead><tr><th>Fecha</th><th>Evaluación</th><th class="text-center">Puntaje</th><th>Nivel</th><th></th></tr></thead>
    <tbody>
    <% for (ResultadoEvaluacion r : resultados) { %>
        <tr>
            <td><%= formato.format(r.getFecha()) %></td>
            <td class="fw-bold"><%= HtmlUtil.escapar(r.getNombreTest()) %></td>
            <td class="text-center"><%= r.getPuntaje() %> / <%= r.getPuntajeMax() %></td>
            <td><%= HtmlUtil.escapar(r.getNivel()) %></td>
            <td class="text-end"><a class="btn btn-sm btn-outline-primary" href="<%= ctx %>/evaluaciones/resultado?id=<%= r.getIdResultado() %>">Ver</a></td>
        </tr>
    <% } %>
    </tbody>
</table>
</div></div>
<% } %>
<%@ include file="pie.jsp" %>
