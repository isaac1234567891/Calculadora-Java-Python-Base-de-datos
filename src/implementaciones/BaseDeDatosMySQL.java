package implementaciones;

import excepciones.AutenticacionException;
import excepciones.BaseDatosException;
import interfaces.BaseDeDatos;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import modelo.CatalogoFuncion;
import modelo.Grafico;
import modelo.Operacion;
import modelo.RecuperacionContraseña;
import modelo.RegistroUsuario;
import modelo.Usuario;

public class BaseDeDatosMySQL implements BaseDeDatos {

    public static String cifrarSHA256(String textoPlano) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(textoPlano.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error SHA-256", e);
        }
    }

    @Override
    public Boolean registrarUsuario(Usuario user, RegistroUsuario registro) throws BaseDatosException {
        String sqlUsuario = "INSERT INTO Usuarios (Nombre, Email, Contraseña) VALUES (?, ?, ?)";
        String sqlRegistro = "INSERT INTO Registros_Usuarios (id_usuario, estado_cuenta, token_activado) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            int idGenerado;
            try (PreparedStatement psUser = conn.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, user.getNombre());
                psUser.setString(2, user.getEmail());
                psUser.setString(3, user.getContraseña());
                psUser.executeUpdate();

                try (ResultSet rs = psUser.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new BaseDatosException("No se obtuvo el ID del usuario registrado.");
                    }
                    idGenerado = rs.getInt(1);
                }
            }

            user.setIdUsuario(idGenerado);
            registro.setIdUsuario(idGenerado);

            try (PreparedStatement psReg = conn.prepareStatement(sqlRegistro, Statement.RETURN_GENERATED_KEYS)) {
                psReg.setInt(1, idGenerado);
                psReg.setString(2, registro.getEstadoCuenta() != null ? registro.getEstadoCuenta() : "Activo");
                psReg.setString(3, registro.getTokenActivado() != null ? registro.getTokenActivado() : UUID.randomUUID().toString());
                psReg.executeUpdate();

                try (ResultSet rsReg = psReg.getGeneratedKeys()) {
                    if (rsReg.next()) {
                        registro.setIdRegistro(rsReg.getInt(1));
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new BaseDatosException("Error al registrar usuario en MySQL: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public Usuario validarUsuario(String email, String pass) throws AutenticacionException, BaseDatosException {
        String hashIngresado = cifrarSHA256(pass);
        String sql = "SELECT u.Id_usuario, u.Nombre, u.Email, u.Contraseña, r.estado_cuenta " +
                     "FROM Usuarios u LEFT JOIN Registros_Usuarios r ON u.Id_usuario = r.id_usuario " +
                     "WHERE u.Email = ? AND u.Contraseña = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hashIngresado);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AutenticacionException("Credenciales inválidas: correo o contraseña incorrectos.");
                }
                String estado = rs.getString("estado_cuenta");
                if ("Bloqueado".equalsIgnoreCase(estado) || "Inactivo".equalsIgnoreCase(estado)) {
                    throw new AutenticacionException("La cuenta se encuentra en estado: " + estado);
                }

                return new Usuario(
                    rs.getInt("Id_usuario"),
                    rs.getString("Nombre"),
                    rs.getString("Email"),
                    rs.getString("Contraseña")
                );
            }
        } catch (SQLException e) {
            throw new BaseDatosException("Error al validar usuario en MySQL: " + e.getMessage());
        }
    }

    @Override
    public RecuperacionContraseña crearTokenRecuperacion(String email) throws BaseDatosException {
        String sqlBuscar = "SELECT Id_usuario FROM Usuarios WHERE Email = ?";
        String sqlUpsert = "INSERT INTO Recuperacion_Contraseña (Usuario_id, Token, Expiracion, usado) VALUES (?, ?, ?, FALSE) " +
                         "ON DUPLICATE KEY UPDATE Token = VALUES(Token), Expiracion = VALUES(Expiracion), usado = FALSE";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement psBuscar = conn.prepareStatement(sqlBuscar)) {
            psBuscar.setString(1, email);
            try (ResultSet rs = psBuscar.executeQuery()) {
                if (!rs.next()) {
                    throw new BaseDatosException("No existe un usuario registrado con el correo: " + email);
                }
                int idUsuario = rs.getInt("Id_usuario");
                String token = "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Timestamp expiracion = Timestamp.from(Instant.now().plus(1, ChronoUnit.HOURS));

                try (PreparedStatement psUpsert = conn.prepareStatement(sqlUpsert, Statement.RETURN_GENERATED_KEYS)) {
                    psUpsert.setInt(1, idUsuario);
                    psUpsert.setString(2, token);
                    psUpsert.setTimestamp(3, expiracion);
                    psUpsert.executeUpdate();

                    RecuperacionContraseña rec = new RecuperacionContraseña();
                    rec.setIdUsuario(idUsuario);
                    rec.setToken(token);
                    rec.setExpiracion(expiracion);
                    rec.setUsado(false);
                    try (ResultSet keys = psUpsert.getGeneratedKeys()) {
                        if (keys.next()) {
                            rec.setIdRecuperacion(keys.getInt(1));
                        }
                    }
                    return rec;
                }
            }
        } catch (SQLException e) {
            throw new BaseDatosException("Error al generar token de recuperación: " + e.getMessage());
        }
    }

    @Override
    public Boolean RegistrarOperacion(Operacion op) throws BaseDatosException {
        String sql = "INSERT INTO Operaciones (id_usuario, id_funcion, operando_a, operando_b, resultado, estado_error) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, op.getIdUsuario());
            ps.setInt(2, op.getIdFuncion());

            if (op.getOperandoA() != null && !op.getOperandoA().isNaN() && !op.getOperandoA().isInfinite()) {
                ps.setDouble(3, op.getOperandoA());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }

            if (op.getOperandoB() != null && !op.getOperandoB().isNaN() && !op.getOperandoB().isInfinite()) {
                ps.setDouble(4, op.getOperandoB());
            } else {
                ps.setNull(4, Types.DOUBLE);
            }

            if (op.getResultado() != null && !op.getResultado().isNaN() && !op.getResultado().isInfinite()) {
                ps.setDouble(5, op.getResultado());
            } else {
                ps.setNull(5, Types.DOUBLE);
            }

            if (op.getEstadoError() != null && !op.getEstadoError().isBlank()) {
                ps.setString(6, op.getEstadoError());
            } else {
                ps.setString(6, "OK");
            }

            int filas = ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    op.setIdOperacion(rs.getInt(1));
                }
            }
            return filas > 0;
        } catch (SQLException e) {
            throw new BaseDatosException("Error al registrar operación en MySQL: " + e.getMessage());
        }
    }

    @Override
    public boolean RegistrarGrafico(Grafico a) throws BaseDatosException {
        String sql = "INSERT INTO Graficos_generados (id_operacion, ruta_archivo) VALUES (?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getIdOperacion());
            ps.setString(2, a.getRutaArchivo());
            int filas = ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setIdGrafico(rs.getInt(1));
                }
            }
            return filas > 0;
        } catch (SQLException e) {
            throw new BaseDatosException("Error al registrar gráfico en MySQL: " + e.getMessage());
        }
    }

    @Override
    public List<CatalogoFuncion> obtenerCatalogo() throws BaseDatosException {
        String sql = "SELECT id_funcion, nombre, sintaxis, descripcion, Tipo_operacion FROM Catalogo_funciones ORDER BY id_funcion ASC";
        List<CatalogoFuncion> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new CatalogoFuncion(
                    rs.getInt("id_funcion"),
                    rs.getString("nombre"),
                    rs.getString("sintaxis"),
                    rs.getString("descripcion"),
                    rs.getString("Tipo_operacion")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw new BaseDatosException("Error al consultar catálogo de funciones: " + e.getMessage());
        }
    }

    @Override
    public List<Operacion> obtenerHistorial(int userId) throws BaseDatosException {
        String sql = "SELECT id_operaciones, id_usuario, id_funcion, operando_a, operando_b, resultado, estado_error, fecha_hora " +
                     "FROM Operaciones WHERE id_usuario = ? ORDER BY fecha_hora DESC, id_operaciones DESC";
        List<Operacion> historial = new ArrayList<>();

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double opA = rs.getDouble("operando_a");
                    Double dA = rs.wasNull() ? null : opA;

                    double opB = rs.getDouble("operando_b");
                    Double dB = rs.wasNull() ? null : opB;

                    double res = rs.getDouble("resultado");
                    Double dRes = rs.wasNull() ? null : res;

                    historial.add(new Operacion(
                        rs.getInt("id_operaciones"),
                        rs.getInt("id_usuario"),
                        rs.getInt("id_funcion"),
                        dA,
                        dB,
                        dRes,
                        rs.getString("estado_error"),
                        rs.getTimestamp("fecha_hora")
                    ));
                }
            }
            return historial;
        } catch (SQLException e) {
            throw new BaseDatosException("Error al consultar historial en MySQL: " + e.getMessage());
        }
    }
}
