<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.edu.sena.login.modelo.Usuario,co.edu.sena.login.util.HtmlUtil,co.edu.sena.login.util.CsrfUtil" %>
<%@ page import="java.util.List" %>
<% Usuario usuario = (Usuario) session.getAttribute("usuarioAutenticado"); %>
<% List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios"); %>
<!doctype html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Administración | Servicios Web SENA</title>
  <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body class="body-panel">
<header class="barra-superior"><div class="marca marca-oscura"><span class="marca-icono">SW</span> Servicios Web</div>
<a href="<%= request.getContextPath() %>/panel">Volver al panel</a></header>
<main class="panel-contenido">
  <div class="etiqueta-panel">ACCESO POR ROL · ADMIN</div>
  <h1>Zona administrativa</h1>
  <p class="subtitulo">Hola, <%= HtmlUtil.escape(usuario.getNombre()) %>. Tu rol ADMIN autoriza esta sección.</p>
  <% if (request.getAttribute("error") != null) { %>
    <div class="alerta alerta-error"><%= HtmlUtil.escape(String.valueOf(request.getAttribute("error"))) %></div>
  <% } %>
  <% if (request.getAttribute("exito") != null) { %>
    <div class="alerta alerta-exito"><%= HtmlUtil.escape(String.valueOf(request.getAttribute("exito"))) %></div>
  <% } %>
  <form method="post" action="<%= request.getContextPath() %>/admin" class="busqueda">
    <input type="hidden" name="csrfToken" value="<%= CsrfUtil.token(request) %>">
    <input type="hidden" name="accion" value="buscar">
    <label for="buscar">Buscar por nombre, usuario o correo</label>
    <input id="buscar" name="buscar" value="<%= HtmlUtil.escape(String.valueOf(request.getAttribute("filtro"))) %>">
    <button class="boton boton-inline" type="submit">Buscar <span>→</span></button>
  </form>
  <div class="tabla-admin">
  <table>
    <thead><tr><th>Usuario</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Acción</th></tr></thead>
    <tbody>
    <% if (usuarios != null) for (Usuario item : usuarios) { %>
      <tr>
        <td><%= HtmlUtil.escape(item.getUsuario()) %></td>
        <td><%= HtmlUtil.escape(item.getNombre()) %></td>
        <td><%= HtmlUtil.escape(item.getCorreo()) %></td>
        <td><%= HtmlUtil.escape(item.getRol()) %></td>
        <td><%= item.isActivo() ? "Activo" : "Desactivado" %></td>
        <td>
          <details>
            <summary>Editar</summary>
            <form method="post" action="<%= request.getContextPath() %>/admin" class="form-admin">
              <input type="hidden" name="csrfToken" value="<%= CsrfUtil.token(request) %>">
              <input type="hidden" name="accion" value="guardar">
              <input type="hidden" name="id" value="<%= item.getId() %>">
              <label>Nombre<input name="nombre" value="<%= HtmlUtil.escape(item.getNombre()) %>" maxlength="100" required></label>
              <label>Usuario<input name="usuario" value="<%= HtmlUtil.escape(item.getUsuario()) %>" maxlength="30" required></label>
              <label>Correo<input name="correo" type="email" value="<%= HtmlUtil.escape(item.getCorreo()) %>" maxlength="150" required></label>
              <label>Rol<select name="rol"><option value="USUARIO" <%= "USUARIO".equals(item.getRol()) ? "selected" : "" %>>USUARIO</option><option value="ADMIN" <%= "ADMIN".equals(item.getRol()) ? "selected" : "" %>>ADMIN</option></select></label>
              <label class="check"><input type="checkbox" name="activo" <%= item.isActivo() ? "checked" : "" %>> Cuenta activa</label>
              <button class="boton" type="submit">Guardar <span>→</span></button>
            </form>
          </details>
        </td>
      </tr>
    <% } %>
    </tbody>
  </table>
  </div>
</main>
</body>
</html>
