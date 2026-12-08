package co.edu.sena.login.controlador;

import co.edu.sena.login.dao.UsuarioDAO;
import co.edu.sena.login.modelo.Usuario;
import co.edu.sena.login.util.CsrfUtil;
import co.edu.sena.login.util.ValidadorUsuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Ruta con autorización por rol: solo accesible para ADMIN desde AuthFilter. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AdminServlet.class.getName());
    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        CsrfUtil.token(req);
        cargar(req, resp, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!CsrfUtil.valido(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario caducado; actualiza la página.");
            return;
        }
        Usuario administrador = (Usuario) req.getSession(false).getAttribute("usuarioAutenticado");
        String accion = req.getParameter("accion");
        try {
            if ("buscar".equals(accion)) cargar(req, resp, req.getParameter("buscar"));
            else if ("guardar".equals(accion)) guardar(req, resp, administrador);
            else resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error administrativo", ex);
            req.setAttribute("error", "23000".equals(ex.getSQLState())
                    ? "El usuario o correo ya está registrado."
                    : "No se pudo completar la operación administrativa.");
            cargar(req, resp, null);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, Usuario administrador)
            throws SQLException, ServletException, IOException {
        long id;
        try { id = Long.parseLong(req.getParameter("id")); }
        catch (NumberFormatException ex) {
            req.setAttribute("error", "Identificador de usuario no válido.");
            cargar(req, resp, null);
            return;
        }
        Usuario objetivo = dao.buscarPorId(id);
        if (objetivo == null) {
            req.setAttribute("error", "El usuario no existe.");
            cargar(req, resp, null);
            return;
        }
        String nombre = normalizar(req.getParameter("nombre"));
        String usuario = normalizar(req.getParameter("usuario"));
        String correo = normalizar(req.getParameter("correo"));
        String rol = normalizar(req.getParameter("rol"));
        boolean activo = "on".equals(req.getParameter("activo"));
        String error = ValidadorUsuario.validarPerfil(nombre, usuario, correo);
        if (error != null) { req.setAttribute("error", error); cargar(req, resp, null); return; }
        if (!ValidadorUsuario.rolPermitido(rol)) {
            req.setAttribute("error", "El rol seleccionado no está permitido.");
            cargar(req, resp, null);
            return;
        }
        if (objetivo.getId() == administrador.getId() && (!activo || !"ADMIN".equals(rol))) {
            req.setAttribute("error", "No puedes desactivar tu cuenta ni cambiarte a USUARIO desde la administración.");
            cargar(req, resp, null);
            return;
        }
        if ("ADMIN".equals(objetivo.getRol()) && objetivo.isActivo()
                && (!"ADMIN".equals(rol) || !activo)
                && !dao.actualizarUsuarioProtegido(id, nombre, usuario, correo, rol, activo)) {
            req.setAttribute("error", "No se puede desactivar o degradar al último administrador activo.");
            cargar(req, resp, null);
            return;
        }
        if (!("ADMIN".equals(objetivo.getRol()) && objetivo.isActivo()
                && (!"ADMIN".equals(rol) || !activo))) {
            dao.actualizarUsuario(id, nombre, usuario, correo, rol, activo);
        }
        req.setAttribute("exito", "Usuario actualizado correctamente.");
        cargar(req, resp, null);
    }

    private void cargar(HttpServletRequest req, HttpServletResponse resp, String filtro)
            throws ServletException, IOException {
        try {
            List<Usuario> usuarios = dao.listar(filtro);
            req.setAttribute("usuarios", usuarios);
            req.setAttribute("filtro", filtro == null ? "" : filtro);
            req.getRequestDispatcher("/WEB-INF/vistas/admin.jsp").forward(req, resp);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al listar usuarios", ex);
            req.setAttribute("error", "No se pudo consultar el listado de usuarios.");
            req.getRequestDispatcher("/WEB-INF/vistas/admin.jsp").forward(req, resp);
        }
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
