package conexion;

import dao.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/luzescena?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago&characterEncoding=UTF-8&connectTimeout=5000";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "LuzEscena2026";

    private ConexionBD(){

    }

    public static Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a MySQL. Revise que MySQL80 esté iniciado.", e);
        }
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                throw new PersistenciaException("No se pudo cerrar la conexión con MySQL.", e);
            }
        }
    }

    public static boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion.isValid(2);
        } catch (SQLException | PersistenciaException e) {
            return false;
        }
    }
}
