import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DBConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/train_reservation";
    private static final String USERNAME = "root";
    private static final String PASSWORD = System.getenv("DB_PASSWORD");
    public static Connection getConnection() {
        try {
            Connection con = DriverManager.getConnection(
                    URL, USERNAME, PASSWORD);
            return con;
        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
            return null;
        }

}
}