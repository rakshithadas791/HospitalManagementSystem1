import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorModule {
    
    public boolean addDoctor(String firstName, String lastName, String specialization, 
                           String contact, String email, String qualification, int experience, double fee) {
        String sql = "INSERT INTO doctors (first_name, last_name, specialization, contact_number, email, qualification, experience_years, consultation_fee) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, specialization);
            stmt.setString(4, contact);
            stmt.setString(5, email);
            stmt.setString(6, qualification);
            stmt.setInt(7, experience);
            stmt.setDouble(8, fee);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<String[]> getAllDoctors() {
        List<String[]> doctors = new ArrayList<>();
        String sql = "SELECT * FROM doctors ORDER BY doctor_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] doctor = new String[9];
                doctor[0] = String.valueOf(rs.getInt("doctor_id"));
                doctor[1] = rs.getString("first_name");
                doctor[2] = rs.getString("last_name");
                doctor[3] = rs.getString("specialization");
                doctor[4] = rs.getString("contact_number");
                doctor[5] = rs.getString("email");
                doctor[6] = rs.getString("qualification");
                doctor[7] = String.valueOf(rs.getInt("experience_years"));
                doctor[8] = String.valueOf(rs.getDouble("consultation_fee"));
                doctors.add(doctor);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }
}