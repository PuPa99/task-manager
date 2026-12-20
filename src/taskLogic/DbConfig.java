package taskLogic;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConfig {
    private static final String FILE = "db.properties";

    public static String get(String key) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(FILE)) {
            props.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать " + FILE, e);
        }
        String value = props.getProperty(key);
        if (value == null) {
            throw new RuntimeException("В " + FILE + " не указан ключ: " + key);
        }
        return value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(), user(), password());
    }

    public static String url() { return get("db.url"); }
    public static String user() { return get("db.user"); }
    public static String password() { return get("db.password"); }
}