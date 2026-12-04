package implementaciones;

import excepciones.BaseDatosException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL =
            "jdbc:mysql://localhost:3306/calculadora_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "calc_user";
    private static final String CONTRASENA = "1234"; // Cambia por tu contraseña de MySQL

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC de MySQL no encontrado: " + e.getMessage());
        }
    }

    public static Connection obtenerConexion() throws BaseDatosException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        } catch (SQLException e) {
            throw new BaseDatosException("Error conectando a MySQL (calculadora_db): " + e.getMessage());
        }
    }
}
