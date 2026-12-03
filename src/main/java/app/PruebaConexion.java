package app;
import dao.PersistenciaException;
import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        System.out.println("Probando conexión con MySQL...");
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("OK -> Conectado a: " + conexion.getMetaData().getURL());
            System.out.println("OK -> Usuario: " + conexion.getMetaData().getUserName());
            System.out.println("OK -> Motor: " + conexion.getMetaData().getDatabaseProductName()
                    + " " + conexion.getMetaData().getDatabaseProductVersion());
        } catch (PersistenciaException e) {
            System.out.println("ERROR -> " + e.getMessage());
            System.out.println("Detalle técnico: " + e.getCause().getMessage());
        } catch (SQLException e) {
            System.out.println("ERROR -> No se pudo leer la conexión: " + e.getMessage());
        }
    }
}
