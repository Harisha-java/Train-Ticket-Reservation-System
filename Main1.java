import java.sql.Connection;
import java.sql.DriverManager;
public class Main1 {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/train_reservation";
        String username = "root";
        String password = System.getenv("DB_PASSWORD");
        try {
            Connection con = DriverManager.getConnection(
                url, username, password
            );
            System.out.println("MySQL Connected Successfully!");
            con.close();
        } catch (Exception e) {
            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
