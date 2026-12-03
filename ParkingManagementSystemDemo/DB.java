import java.sql.*;

public class DB {
    private static final String URL = "jdbc:mysql://localhost:3306/parking";
    private static final String USER = "root";
    private static final String PASSWORD = "8074"; // Change to your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
