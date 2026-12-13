package cl.estadiasur.estadiasur.util;
//static funciona una sola vez, leera db.properties y guarda los valores
//try. todo recurso abierto se cierra automaticamente al salir del bloque
//constructor privado, driver manager busca el driver sql declarado en pom y abre la conexion(connection es el canal entre java y sql)
//cerrar libera la conexion, cada conexion consume recurso por eso siempre se cierra
import cl.estadiasur.estadiasur.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final String ARCHIVO_CONFIG = "/db.properties";
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el archivo " + ARCHIVO_CONFIG);
            }
            CONFIG.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la configuración de la base de datos", e);
        }
    }

    private ConexionBD() { }

    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(
                    CONFIG.getProperty("db.url"),
                    CONFIG.getProperty("db.user"),
                    CONFIG.getProperty("db.password"));
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a la base de datos.", e);
        }
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}