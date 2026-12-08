package co.edu.sena.login.dao;

import co.edu.sena.login.modelo.Usuario;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioDAOConcurrencyTest {
    private static final UsuarioDAO DAO = new UsuarioDAO();

    @BeforeAll
    static void requiereBaseSintetica() {
        Assumptions.assumeTrue(System.getenv("DB_URL") != null,
                "Prueba concurrente requiere DB_URL sintética");
    }

    @Test
    void nuncaDesactivaLosDosAdministradoresEnParalelo() throws Exception {
        prepareSinteticos();
        UsuarioDAO.RegistroAutenticacion a = DAO.buscarPorUsuario("sint_admin_a");
        UsuarioDAO.RegistroAutenticacion b = DAO.buscarPorUsuario("sint_admin_b");
        assertTrue(a != null && b != null);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Callable<Boolean>> operaciones = new ArrayList<>();
        operaciones.add(() -> DAO.actualizarUsuarioProtegido(a.usuario().getId(),
                "Admin Sintético A", "sint_admin_a", "admin-a@example.test",
                "USUARIO", false));
        operaciones.add(() -> DAO.actualizarUsuarioProtegido(b.usuario().getId(),
                "Admin Sintético B", "sint_admin_b", "admin-b@example.test",
                "USUARIO", false));

        List<Future<Boolean>> resultados = executor.invokeAll(operaciones).stream().toList();
        int exitos = 0;
        for (Future<Boolean> resultado : resultados) {
            if (resultado.get()) exitos++;
        }
        executor.shutdown();

        assertEquals(1, exitos);
        assertEquals(1, DAO.contarAdministradoresActivos());
        restoreSinteticos();
    }

    private void prepareSinteticos() throws SQLException {
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement limpieza = conexion.prepareStatement(
                     "DELETE FROM usuarios WHERE usuario LIKE 'sint_%'");
             PreparedStatement crearA = conexion.prepareStatement(
                     "INSERT INTO usuarios(nombre,usuario,correo,password_hash,rol,activo) "
                     + "VALUES ('Admin Sintético A','sint_admin_a','admin-a@example.test','synthetic','ADMIN',1)");
             PreparedStatement crearB = conexion.prepareStatement(
                     "INSERT INTO usuarios(nombre,usuario,correo,password_hash,rol,activo) "
                     + "VALUES ('Admin Sintético B','sint_admin_b','admin-b@example.test','synthetic','ADMIN',1)")) {
            limpieza.executeUpdate();
            crearA.executeUpdate();
            crearB.executeUpdate();
        }
    }

    private void restoreSinteticos() throws SQLException {
        try (Connection conexion = ConexionDAO.getConexion();
             PreparedStatement limpieza = conexion.prepareStatement(
                     "DELETE FROM usuarios WHERE usuario LIKE 'sint_%'");
             PreparedStatement crearAdmin = conexion.prepareStatement(
                     "INSERT INTO usuarios(nombre,usuario,correo,password_hash,rol,activo) "
                     + "VALUES ('Admin Sintético','sint_admin','admin@example.test','synthetic','ADMIN',1)")) {
            limpieza.executeUpdate();
            crearAdmin.executeUpdate();
        }
    }
}
