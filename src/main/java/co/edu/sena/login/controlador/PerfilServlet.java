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
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/perfil")
public class PerfilServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(PerfilServlet.class.getName());
    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store");
        CsrfUtil.token(req);
        req.getRequestDispatcher("/WEB-INF/vistas/perfil.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!CsrfUtil.valido(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario caducado; actualiza la página.");
            return;
        }
        Usuario usuario = (Usuario) req.getSession(false).getAttribute("usuarioAutenticado");
        String accion = req.getParameter("accion");
        if ("actualizar".equals(accion)) actualizar(req, resp, usuario);
        else if ("contrasena".equals(accion)) cambiarContrasena(req, resp, usuario);
        else resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
    }

    private void actualizar(HttpServletRequest req, HttpServletResponse resp, Usuario usuario)
            throws ServletException, IOException {
        String nombre = normalizar(req.getParameter("nombre"));
        String nombreUsuario = normalizar(req.getParameter("usuario"));
        String correo = normalizar(req.getParameter("correo"));
        String error = ValidadorUsuario.validarPerfil(nombre, nombreUsuario, correo);
        if (error != null) { mostrar(req, resp, error, null); return; }
        try {
            dao.actualizarPerfil(usuario.getId(), nombre, nombreUsuario, correo);
            Usuario actualizado = dao.buscarPorId(usuario.getId());
            req.getSession(false).setAttribute("usuarioAutenticado", actualizado);
            mostrar(req, resp, null, "Datos personales actualizados.");
        } catch (SQLException ex) {
            mensajeSql(req, resp, ex, "No se pudo actualizar el perfil.");
        }
    }

    private void cambiarContrasena(HttpServletRequest req, HttpServletResponse resp, Usuario usuario)
            throws ServletException, IOException {
        String actual = req.getParameter("contrasenaActual");
        String nueva = req.getParameter("contrasenaNueva");
        String confirmar = req.getParameter("confirmarContrasena");
        String error = ValidadorUsuario.validarCambioContrasena(actual, nueva, confirmar);
        if (error != null) { mostrar(req, resp, error, null); return; }
        try {
            UsuarioDAO.RegistroAutenticacion registro =
                    dao.buscarPorUsuario(usuario.getUsuario());
            if (registro == null || !BCrypt.checkpw(actual, registro.hashContrasena())) {
                mostrar(req, resp, "La contraseña actual no es correcta.", null);
                return;
            }
            dao.actualizarContrasena(usuario.getId(), BCrypt.hashpw(nueva, BCrypt.gensalt(12)));
            mostrar(req, resp, null, "Contraseña actualizada.");
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error al cambiar contraseña", ex);
            mostrar(req, resp, "No se pudo cambiar la contraseña.", null);
        }
    }

    private void mensajeSql(HttpServletRequest req, HttpServletResponse resp, SQLException ex,
                            String fallback) throws ServletException, IOException {
        if ("23000".equals(ex.getSQLState())) {
            mostrar(req, resp, "El usuario o correo ya está registrado.", null);
        } else {
            LOGGER.log(Level.SEVERE, "Error SQL de perfil", ex);
            mostrar(req, resp, fallback, null);
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp, String error, String exito)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("exito", exito);
        req.getRequestDispatcher("/WEB-INF/vistas/perfil.jsp").forward(req, resp);
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
