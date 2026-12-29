import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB_config {
    private static final String URL = "jdbc:mysql://localhost:3306/softengin23_24";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "W45@jqr#8CX";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}

