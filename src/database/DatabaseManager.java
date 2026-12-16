import java.awt.GraphicsEnvironment;
import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class DatabaseManager {
    private static String resolveDatabaseUrl() {
        String dbPath = System.getenv("PARKPULSE_DB");
        if (dbPath == null || dbPath.trim().isEmpty()) {
            dbPath = "parking.db";
        }
        return "jdbc:sqlite:" + dbPath.trim();
    }

    public static Connection getConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(resolveDatabaseUrl());
        } catch (Exception e) {
            String msg = "SQLite JDBC driver not found or connection failed.\n" +
                         "Please add the sqlite-jdbc jar to the application's classpath.\n" +
                         "Download from: https://github.com/xerial/sqlite-jdbc/releases";
            if (!GraphicsEnvironment.isHeadless()) {
                try {
                    JOptionPane.showMessageDialog(null, msg, "Database Driver Missing", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ignore) {
                    System.err.println(msg);
                }
            } else {
                System.err.println(msg);
            }
            return null;
        }
    }
}
