<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map, java.util.HashMap" %>
<% String tituloPagina = "Mi perfil"; %>
<%@ include file="cabecera.jsp" %>
<%
    String error = (String) request.getAttribute("error");
    String errorEliminar = (String) request.getAttribute("errorEliminar");
    boolean guardado = "1".equals(request.getParameter("guardado"));

    // Si hubo un error se muestran los datos escritos; si no, los de la sesión
    Map<String, String> datos = (Map<String, String>) request.getAttribute("datos");
    if (datos == null) {
        datos = new HashMap<>();
        datos.put("nombre", usuarioSesion.getNombre());
        datos.put("edad", String.valueOf(usuarioSesion.getEdad()));
        datos.put("correo", usuarioSesion.getCorreo());
        datos.put("nacionalidad", usuarioSesion.getNacionalidad());
        datos.put("telefono", usuarioSesion.getTelefono());
        datos.put("categoria", usuarioSesion.getCategoriaEdad());
    }
    String categoria = datos.getOrDefault("categoria", "");
%>
<h1 class="h4 fw-bold mb-3">Mi perfil</h1>

<div class="row g-4">
<div class="col-lg-7">
<div class="card tarjeta"><div class="card-body p-4">
    <h2 class="h5 fw-bold">Mis datos</h2>
    <% if (guardado) { %><div class="alert alert-success">Tus datos se actualizaron correctamente.</div><% } %>
    <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>

    <form action="<%= ctx %>/perfil" method="post">
        <div class="mb-3">
            <label for="nombre" class="form-label">Nombre completo</label>
            <input type="text" class="form-control" id="nombre" name="nombre" maxlength="100"
                   value="<%= HtmlUtil.escapar(datos.get("nombre")) %>" required>
        </div>
        <div class="row">
            <div class="col-4 mb-3">
                <label for="edad" class="form-label">Edad</label>
                <input type="number" class="form-control" id="edad" name="edad" min="1" max="120"
                       value="<%= HtmlUtil.escapar(datos.get("edad")) %>" required>
            </div>
            <div class="col-8 mb-3">
                <label for="categoria" class="form-label">Categoría de edad</label>
                <select class="form-select" id="categoria" name="categoria">
                    <option value="">Según mi edad</option>
                    <option value="JOVEN" <%= "JOVEN".equals(categoria) ? "selected" : "" %>>Joven (hasta 25)</option>
                    <option value="ADULTO" <%= "ADULTO".equals(categoria) ? "selected" : "" %>>Adulto (26 a 59)</option>
                    <option value="ADULTO_MAYOR" <%= "ADULTO_MAYOR".equals(categoria) ? "selected" : "" %>>Adulto mayor (60 o más)</option>
                </select>
            </div>
        </div>
        <div class="mb-3">
            <label for="correo" class="form-label">Correo electrónico</label>
            <input type="email" class="form-control" id="correo" name="correo" maxlength="150"
                   value="<%= HtmlUtil.escapar(datos.get("correo")) %>" required>
        </div>
        <div class="row">
            <div class="col-6 mb-3">
                <label for="nacionalidad" class="form-label">Nacionalidad</label>
                <input type="text" class="form-control" id="nacionalidad" name="nacionalidad"
                       value="<%= HtmlUtil.escapar(datos.get("nacionalidad")) %>">
            </div>
            <div class="col-6 mb-3">
                <label for="telefono" class="form-label">Teléfono</label>
                <input type="text" class="form-control" id="telefono" name="telefono"
                       value="<%= HtmlUtil.escapar(datos.get("telefono")) %>">
            </div>
        </div>

        <hr>
        <p class="small text-secondary mb-2">Solo si quieres cambiar tu contraseña (si no, déjalo vacío):</p>
        <div class="row">
            <div class="col-6 mb-3">
                <label for="claveNueva" class="form-label">Contraseña nueva</label>
                <input type="password" class="form-control" id="claveNueva" name="claveNueva" minlength="8">
            </div>
            <div class="col-6 mb-3">
                <label for="confirmar" class="form-label">Confirmar contraseña nueva</label>
                <input type="password" class="form-control" id="confirmar" name="confirmar" minlength="8">
            </div>
        </div>

        <div class="mb-3">
            <label for="claveActual" class="form-label">Contraseña actual <span class="text-danger">*</span></label>
            <input type="password" class="form-control" id="claveActual" name="claveActual" required>
            <div class="form-text">Por seguridad, escríbela para confirmar los cambios.</div>
        </div>
        <button type="submit" class="btn btn-primary">Guardar cambios</button>
    </form>
</div></div>
</div>

<div class="col-lg-5">
<div class="card tarjeta border-danger-subtle"><div class="card-body p-4">
    <h2 class="h5 fw-bold text-danger">Eliminar mi cuenta</h2>
    <p class="small text-secondary">Se borrarán tu cuenta, tu progreso, tus logros y tus notificaciones.
        Esta acción no se puede deshacer.</p>
    <% if (errorEliminar != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(errorEliminar) %></div><% } %>
    <form action="<%= ctx %>/perfil/eliminar" method="post"
          onsubmit="return confirm('¿Seguro que quieres eliminar tu cuenta? No se puede deshacer.');">
        <div class="mb-3">
            <label for="claveEliminar" class="form-label">Escribe tu contraseña para confirmar</label>
            <input type="password" class="form-control" id="claveEliminar" name="claveEliminar" required>
        </div>
        <button type="submit" class="btn btn-outline-danger">Eliminar mi cuenta</button>
    </form>
</div></div>
</div>
</div>
<%@ include file="pie.jsp" %>
