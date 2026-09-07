package infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Arma la conexión JDBC
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "/config/db.properties.local";
    private static Properties properties;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }

    private static synchronized Properties loadProperties() {
        if(properties != null) {
            return properties;
        }

        Properties props = new Properties();
        try(InputStream in = DatabaseConnection.class.getResourceAsStream(CONFIG_FILE)) {
            if(in == null) {
                throw new IllegalStateException("No se encontró " + CONFIG_FILE + " en el classpath (src/main/resources).");
            }

            props.load(in);
        } catch(IOException e) {
            throw new IllegalStateException("Error leyendo " + CONFIG_FILE, e);
        }

        properties = props;
        return properties;
    }
}