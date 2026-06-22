package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionSQL {
    private static Connection conexion = null;
    private static final String URL = "jdbc:sqlite:restaurante.db";

    public static Connection conectar() {
        if (conexion == null) {
            try {
                // ESTA LÍNEA ES LA MAGIA: Obliga a Java a cargar el .jar
                Class.forName("org.sqlite.JDBC");
                
                conexion = DriverManager.getConnection(URL);
                System.out.println("[SQL] Conexión con SQLite establecida exitosamente.");
            } catch (ClassNotFoundException e) {
                System.out.println("[SQL ERROR] VS Code sigue sin leer la carpeta lib. Asegúrate de que el .jar esté ahí.");
            } catch (SQLException e) {
                System.out.println("[SQL ERROR] " + e.getMessage());
            }
        }
        return conexion;
    }
}