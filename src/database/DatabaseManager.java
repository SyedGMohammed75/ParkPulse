import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:parking.db";

    public static Connection getConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            // Show a clear message to the user so they know how to fix classpath
            String msg = "SQLite JDBC driver not found or connection failed.\n" +
                         "Please add the sqlite-jdbc jar to the application's classpath.\n" +
                         "Download from: https://github.com/xerial/sqlite-jdbc/releases";
            try {
                JOptionPane.showMessageDialog(null, msg, "Database Driver Missing", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ignore) {
                // If UI not available, fallback to console output
                System.err.println(msg);
            }
            // Return null so callers can decide to use an in-memory fallback
            return null;
        }
    }
}
