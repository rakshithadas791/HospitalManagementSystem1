import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null) {
                System.out.println("✅ Connection works!");
                conn.close();
            } else {
                System.out.println("❌ Connection failed - returned null!");
            }
        } catch (Exception e) {
            System.out.println("❌ Connection failed with error: " + e.getMessage());
        }
    }
}