package infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

import org.sqlite.SQLiteConfig;

import core.exception.PersistenceException;

/**
 * Arma la conexión JDBC
 */
public final class DatabaseConnection {

    private static final String PATH_PROPERTY = "dailyme.db";
    private static final String SCHEMA_FILE = "/sql/schema.sql";
    private static final int SCHEMA_VERSION = 1;
    private static Path initializedPath;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        initialize();

        return open(initializedPath);
    }


    /** Instala la base en el primer arranque y la verifica. Repetir la llamada no hace nada. */
    public static synchronized void initialize() {
        Path path = databasePath();
        if(path.equals(initializedPath)) {
            return;
        }

        try {
            Files.createDirectories(path.getParent());

            try(Connection connection = open(path)) {
                migrate(connection);
                verify(connection);
            }
        } catch(IOException | SQLException e) {
            throw new PersistenceException("The database could not be prepared in " + path, e);
        }

        initializedPath = path;
    }

    public static Path databasePath() {
        String custom = System.getProperty(PATH_PROPERTY);
        if(custom != null && !custom.isBlank()) {
            return Path.of(custom).toAbsolutePath();
        }

        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        String home = System.getProperty("user.home");
        Path base;

        if(os.startsWith("windows")) {
            String appData = System.getenv("APPDATA");
            base = appData != null ? Path.of(appData) : Path.of(home, "AppData", "Roaming");
        } else if(os.startsWith("mac")) {
            base = Path.of(home, "Library", "Application Support");
        }   else    {
            String xdg = System.getenv("XDG_DATA_HOME");
            base = xdg != null && !xdg.isBlank() ? Path.of(xdg) : Path.of(home, ".local", "share");
        }

        return base.resolve("DailyMe").resolve("dailyme.db").toAbsolutePath();
    }

    private static Connection open(Path path) throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setBusyTimeout(5000);

        return config.createConnection("jdbc:sqlite:" + path);
    }

    private static void migrate(Connection connection) throws SQLException, IOException {
        try(Statement stmt = connection.createStatement()) {
            int version;
            try(ResultSet rs = stmt.executeQuery("PRAGMA user_version")) {
                version = rs.getInt(1);
            }

            if(version > SCHEMA_VERSION) {
                throw new IllegalStateException("The database was created by a newer version of DailyMe");
            }

            if(version == SCHEMA_VERSION) {
                return;
            }

            connection.setAutoCommit(false);
            for(String sql : readSchema().split(";")) {
                if(!sql.isBlank()) {
                    stmt.execute(sql);
                }
            }

            stmt.execute("PRAGMA user_version = " + SCHEMA_VERSION);
            connection.commit();
            connection.setAutoCommit(true);
        }
    }

    private static void verify(Connection connection) throws SQLException {
        try(Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("PRAGMA quick_check")) {
            String result = rs.getString(1);

            if(!"ok".equals(result)) {
                throw new SQLException("The database is corrupted: " + result);
            }
        }
    }

    private static String readSchema() throws IOException {
        try(InputStream in = DatabaseConnection.class.getResourceAsStream(SCHEMA_FILE)) {
            if(in == null) {
                throw new IOException("File not found: " + SCHEMA_FILE);
            }

            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().filter(line -> !line.strip().startsWith("--"))
                        .reduce("", (a, b) -> a + b + "\n");
        }
    }
}