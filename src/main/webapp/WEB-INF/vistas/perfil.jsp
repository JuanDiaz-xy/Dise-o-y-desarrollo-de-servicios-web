<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.edu.sena.login.modelo.Usuario,co.edu.sena.login.util.HtmlUtil,co.edu.sena.login.util.CsrfUtil" %>
<% Usuario usuario = (Usuario) session.getAttribute("usuarioAutenticado"); %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mi perfil | Servicios Web SENA</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body class="body-panel">
<header class="barra-superior">
    <div class="marca marca-oscura"><span class="marca-icono">SW</span> Servicios Web</div>
    <a href="<%= request.getContextPath() %>/panel">Volver al panel</a>
</header>
<main class="panel-contenido">
    <div class="etiqueta-panel">CUENTA · PERFIL</div>
    <h1>Datos personales</h1>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alerta alerta-error"><%= HtmlUtil.escape(String.valueOf(request.getAttribute("error"))) %></div>
    <% } %>
    <% if (request.getAttribute("exito") != null) { %>
        <div class="alerta alerta-exito"><%= HtmlUtil.escape(String.valueOf(request.getAttribute("exito"))) %></div>
    <% } %>
    <div class="perfil-grid">
        <form method="post" action="<%= request.getContextPath() %>/perfil" class="form-seccion">
            <input type="hidden" name="csrfToken" value="<%= CsrfUtil.token(request) %>">
            <input type="hidden" name="accion" value="actualizar">
            <label for="nombre">Nombre</label>
            <input id="nombre" name="nombre" value="<%= HtmlUtil.escape(usuario.getNombre()) %>" maxlength="100" required>
            <label for="usuario">Usuario</label>
            <input id="usuario" name="usuario" value="<%= HtmlUtil.escape(usuario.getUsuario()) %>" maxlength="30" required>
            <label for="correo">Correo</label>
            <input id="correo" name="correo" type="email" value="<%= HtmlUtil.escape(usuario.getCorreo()) %>" maxlength="150" required>
            <button class="boton" type="submit">Guardar datos <span>→</span></button>
        </form>
        <form method="post" action="<%= request.getContextPath() %>/perfil" class="form-seccion">
            <input type="hidden" name="csrfToken" value="<%= CsrfUtil.token(request) %>">
            <input type="hidden" name="accion" value="contrasena">
            <label for="contrasenaActual">Contraseña actual</label>
            <input id="contrasenaActual" name="contrasenaActual" type="password" minlength="10" maxlength="72" required>
            <label for="contrasenaNueva">Contraseña nueva</label>
            <input id="contrasenaNueva" name="contrasenaNueva" type="password" minlength="10" maxlength="72" required>
            <label for="confirmarContrasena">Confirmar contraseña nueva</label>
            <input id="confirmarContrasena" name="confirmarContrasena" type="password" minlength="10" maxlength="72" required>
            <button class="boton" type="submit">Cambiar contraseña <span>→</span></button>
        </form>
    </div>
</main>
</body>
</html>
