package co.edu.sena.login.dao;

import co.edu.sena.login.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** DAO: concentra las operaciones SQL de usuarios, separado de los Servlets. */
public final class UsuarioDAO {

    /** Resultado interno de la consulta de autenticación; el hash no va a la sesión. */
    public record RegistroAutenticacion(Usuario usuario, String hashContrasena) { }

    /** Busca por usuario mediante sentencia parametrizada para evitar inyección SQL. */
    public RegistroAutenticacion buscarPorUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT id, nombre, usuario, correo, rol, activo, password_hash "
                + "FROM usuarios WHERE usuario = ? LIMIT 1";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, nombreUsuario);
            try (ResultSet resultado = statement.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                Usuario usuario = new Usuario(resultado.getLong("id"),
                        resultado.getString("nombre"), resultado.getString("usuario"),
                        resultado.getString("correo"), resultado.getString("rol"),
                        resultado.getBoolean("activo"));
                return new RegistroAutenticacion(usuario, resultado.getString("password_hash"));
            }
        }
    }

    public Usuario buscarPorId(long id) throws SQLException {
        String sql = "SELECT id, nombre, usuario, correo, rol, activo FROM usuarios WHERE id = ? LIMIT 1";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultado = statement.executeQuery()) {
                if (!resultado.next()) return null;
                return crearUsuario(resultado);
            }
        }
    }

    public java.util.List<Usuario> listar(String filtro) throws SQLException {
        String sql = "SELECT id, nombre, usuario, correo, rol, activo FROM usuarios";
        if (filtro != null && !filtro.isBlank()) {
            sql += " WHERE nombre LIKE ? OR usuario LIKE ? OR correo LIKE ?";
        }
        sql += " ORDER BY id";
        java.util.List<Usuario> usuarios = new java.util.ArrayList<>();
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            if (filtro != null && !filtro.isBlank()) {
                String termino = "%" + filtro.trim().replace("%", "\\%").replace("_", "\\_") + "%";
                statement.setString(1, termino);
                statement.setString(2, termino);
                statement.setString(3, termino);
            }
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) usuarios.add(crearUsuario(resultado));
            }
        }
        return usuarios;
    }

    public void actualizarPerfil(long id, String nombre, String usuario, String correo) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, usuario = ?, correo = ? WHERE id = ?";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, nombre);
            statement.setString(2, usuario);
            statement.setString(3, correo);
            statement.setLong(4, id);
            statement.executeUpdate();
        }
    }

    public boolean actualizarContrasena(long id, String hash) throws SQLException {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE id = ?";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, hash);
            statement.setLong(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    public void actualizarUsuario(long id, String nombre, String usuario, String correo,
                                  String rol, boolean activo) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, usuario = ?, correo = ?, rol = ?, activo = ? WHERE id = ?";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, nombre);
            statement.setString(2, usuario);
            statement.setString(3, correo);
            statement.setString(4, rol);
            statement.setBoolean(5, activo);
            statement.setLong(6, id);
            statement.executeUpdate();
        }
    }

    public int contarAdministradoresActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE rol = 'ADMIN' AND activo = 1";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            return resultado.next() ? resultado.getInt(1) : 0;
        }
    }

    private Usuario crearUsuario(ResultSet resultado) throws SQLException {
        return new Usuario(resultado.getLong("id"), resultado.getString("nombre"),
                resultado.getString("usuario"), resultado.getString("correo"),
                resultado.getString("rol"), resultado.getBoolean("activo"));
    }

    /** Crea una cuenta con rol USUARIO por defecto; nunca acepta el rol del navegador. */
    public boolean registrar(String nombre, String usuario, String correo, String hash)
            throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, usuario, correo, password_hash, rol) "
                + "VALUES (?, ?, ?, ?, 'USUARIO')";
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, nombre);
            statement.setString(2, usuario);
            statement.setString(3, correo);
            statement.setString(4, hash);
            return statement.executeUpdate() == 1;
        }
    }
}
