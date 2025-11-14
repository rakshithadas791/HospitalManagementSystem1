
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientModule {
    
    public boolean addPatient(String firstName, String lastName, String dob, String gender, 
                            String contact, String address, String emergencyContact, String bloodType) {
        String sql = "INSERT INTO patients (first_name, last_name, date_of_birth, gender, contact_number, address, emergency_contact, blood_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, dob);
            stmt.setString(4, gender);
            stmt.setString(5, contact);
            stmt.setString(6, address);
            stmt.setString(7, emergencyContact);
            stmt.setString(8, bloodType);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<String[]> getAllPatients() {
        List<String[]> patients = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY patient_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] patient = new String[9];
                patient[0] = String.valueOf(rs.getInt("patient_id"));
                patient[1] = rs.getString("first_name");
                patient[2] = rs.getString("last_name");
                patient[3] = rs.getString("date_of_birth");
                patient[4] = rs.getString("gender");
                patient[5] = rs.getString("contact_number");
                patient[6] = rs.getString("address");
                patient[7] = rs.getString("emergency_contact");
                patient[8] = rs.getString("blood_type");
                patients.add(patient);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
    
    public boolean deletePatient(int patientId) {
        String sql = "DELETE FROM patients WHERE patient_id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}