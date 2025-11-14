import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreatmentModule {
    
    // Add a new treatment record
    public boolean addTreatment(int patientId, int doctorId, String treatmentName, String description,
                               String treatmentDate, String diagnosis, String medication, 
                               boolean followUpRequired, String followUpDate) {
        String sql = "INSERT INTO treatments (patient_id, doctor_id, treatment_name, description, " +
                    "treatment_date, diagnosis, medication_prescribed, follow_up_required, follow_up_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            stmt.setInt(2, doctorId);
            stmt.setString(3, treatmentName);
            stmt.setString(4, description);
            stmt.setString(5, treatmentDate);
            stmt.setString(6, diagnosis);
            stmt.setString(7, medication);
            stmt.setBoolean(8, followUpRequired);
            stmt.setString(9, followUpRequired && !followUpDate.isEmpty() ? followUpDate : null);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all treatment records
    public List<String[]> getAllTreatments() {
        List<String[]> treatments = new ArrayList<>();
        String sql = "SELECT t.*, p.first_name as patient_first, p.last_name as patient_last, " +
                    "d.first_name as doctor_first, d.last_name as doctor_last " +
                    "FROM treatments t " +
                    "JOIN patients p ON t.patient_id = p.patient_id " +
                    "JOIN doctors d ON t.doctor_id = d.doctor_id " +
                    "ORDER BY t.treatment_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] treatment = new String[11];
                treatment[0] = String.valueOf(rs.getInt("treatment_id"));
                treatment[1] = String.valueOf(rs.getInt("patient_id"));
                treatment[2] = rs.getString("patient_first") + " " + rs.getString("patient_last");
                treatment[3] = String.valueOf(rs.getInt("doctor_id"));
                treatment[4] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                treatment[5] = rs.getString("treatment_name");
                treatment[6] = rs.getString("description");
                treatment[7] = rs.getString("treatment_date");
                treatment[8] = rs.getString("diagnosis");
                treatment[9] = rs.getString("medication_prescribed");
                treatment[10] = rs.getBoolean("follow_up_required") ? 
                    "Yes - " + rs.getString("follow_up_date") : "No";
                treatments.add(treatment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return treatments;
    }
    
    // Get treatments by patient ID
    public List<String[]> getTreatmentsByPatient(int patientId) {
        List<String[]> treatments = new ArrayList<>();
        String sql = "SELECT t.*, d.first_name as doctor_first, d.last_name as doctor_last, d.specialization " +
                    "FROM treatments t " +
                    "JOIN doctors d ON t.doctor_id = d.doctor_id " +
                    "WHERE t.patient_id = ? " +
                    "ORDER BY t.treatment_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] treatment = new String[9];
                treatment[0] = String.valueOf(rs.getInt("treatment_id"));
                treatment[1] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                treatment[2] = rs.getString("specialization");
                treatment[3] = rs.getString("treatment_name");
                treatment[4] = rs.getString("treatment_date");
                treatment[5] = rs.getString("diagnosis");
                treatment[6] = rs.getString("medication_prescribed");
                treatment[7] = rs.getString("description");
                treatment[8] = rs.getBoolean("follow_up_required") ? 
                    "Yes - " + rs.getString("follow_up_date") : "No";
                treatments.add(treatment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return treatments;
    }
    
    // Get treatments by doctor ID
    public List<String[]> getTreatmentsByDoctor(int doctorId) {
        List<String[]> treatments = new ArrayList<>();
        String sql = "SELECT t.*, p.first_name as patient_first, p.last_name as patient_last " +
                    "FROM treatments t " +
                    "JOIN patients p ON t.patient_id = p.patient_id " +
                    "WHERE t.doctor_id = ? " +
                    "ORDER BY t.treatment_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] treatment = new String[9];
                treatment[0] = String.valueOf(rs.getInt("treatment_id"));
                treatment[1] = rs.getString("patient_first") + " " + rs.getString("patient_last");
                treatment[2] = rs.getString("treatment_name");
                treatment[3] = rs.getString("treatment_date");
                treatment[4] = rs.getString("diagnosis");
                treatment[5] = rs.getString("medication_prescribed");
                treatment[6] = rs.getString("description");
                treatment[7] = rs.getBoolean("follow_up_required") ? 
                    "Yes - " + rs.getString("follow_up_date") : "No";
                treatment[8] = rs.getString("created_at");
                treatments.add(treatment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return treatments;
    }
    
    // Update treatment record
    public boolean updateTreatment(int treatmentId, String treatmentName, String description,
                                  String treatmentDate, String diagnosis, String medication,
                                  boolean followUpRequired, String followUpDate) {
        String sql = "UPDATE treatments SET treatment_name = ?, description = ?, treatment_date = ?, " +
                    "diagnosis = ?, medication_prescribed = ?, follow_up_required = ?, follow_up_date = ? " +
                    "WHERE treatment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, treatmentName);
            stmt.setString(2, description);
            stmt.setString(3, treatmentDate);
            stmt.setString(4, diagnosis);
            stmt.setString(5, medication);
            stmt.setBoolean(6, followUpRequired);
            stmt.setString(7, followUpRequired && !followUpDate.isEmpty() ? followUpDate : null);
            stmt.setInt(8, treatmentId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete treatment record
    public boolean deleteTreatment(int treatmentId) {
        String sql = "DELETE FROM treatments WHERE treatment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, treatmentId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get treatment by ID
    public String[] getTreatmentById(int treatmentId) {
        String sql = "SELECT t.*, p.first_name as patient_first, p.last_name as patient_last, " +
                    "d.first_name as doctor_first, d.last_name as doctor_last " +
                    "FROM treatments t " +
                    "JOIN patients p ON t.patient_id = p.patient_id " +
                    "JOIN doctors d ON t.doctor_id = d.doctor_id " +
                    "WHERE t.treatment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, treatmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String[] treatment = new String[12];
                treatment[0] = String.valueOf(rs.getInt("treatment_id"));
                treatment[1] = String.valueOf(rs.getInt("patient_id"));
                treatment[2] = rs.getString("patient_first") + " " + rs.getString("patient_last");
                treatment[3] = String.valueOf(rs.getInt("doctor_id"));
                treatment[4] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                treatment[5] = rs.getString("treatment_name");
                treatment[6] = rs.getString("description");
                treatment[7] = rs.getString("treatment_date");
                treatment[8] = rs.getString("diagnosis");
                treatment[9] = rs.getString("medication_prescribed");
                treatment[10] = String.valueOf(rs.getBoolean("follow_up_required"));
                treatment[11] = rs.getString("follow_up_date");
                return treatment;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Get treatment statistics
    public String[] getTreatmentStatistics() {
        String[] stats = new String[4];
        String sql1 = "SELECT COUNT(*) as total_treatments FROM treatments";
        String sql2 = "SELECT COUNT(*) as treatments_today FROM treatments WHERE treatment_date = CURDATE()";
        String sql3 = "SELECT COUNT(*) as follow_up_required FROM treatments WHERE follow_up_required = true";
        String sql4 = "SELECT COUNT(DISTINCT patient_id) as unique_patients FROM treatments";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Total treatments
            ResultSet rs1 = stmt.executeQuery(sql1);
            if (rs1.next()) stats[0] = String.valueOf(rs1.getInt("total_treatments"));
            
            // Today's treatments
            ResultSet rs2 = stmt.executeQuery(sql2);
            if (rs2.next()) stats[1] = String.valueOf(rs2.getInt("treatments_today"));
            
            // Follow-up required
            ResultSet rs3 = stmt.executeQuery(sql3);
            if (rs3.next()) stats[2] = String.valueOf(rs3.getInt("follow_up_required"));
            
            // Unique patients
            ResultSet rs4 = stmt.executeQuery(sql4);
            if (rs4.next()) stats[3] = String.valueOf(rs4.getInt("unique_patients"));
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }
    
    // Search treatments by patient name or treatment name
    public List<String[]> searchTreatments(String searchTerm) {
        List<String[]> treatments = new ArrayList<>();
        String sql = "SELECT t.*, p.first_name as patient_first, p.last_name as patient_last, " +
                    "d.first_name as doctor_first, d.last_name as doctor_last " +
                    "FROM treatments t " +
                    "JOIN patients p ON t.patient_id = p.patient_id " +
                    "JOIN doctors d ON t.doctor_id = d.doctor_id " +
                    "WHERE p.first_name LIKE ? OR p.last_name LIKE ? OR t.treatment_name LIKE ? OR t.diagnosis LIKE ? " +
                    "ORDER BY t.treatment_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            stmt.setString(4, likeTerm);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] treatment = new String[8];
                treatment[0] = String.valueOf(rs.getInt("treatment_id"));
                treatment[1] = rs.getString("patient_first") + " " + rs.getString("patient_last");
                treatment[2] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                treatment[3] = rs.getString("treatment_name");
                treatment[4] = rs.getString("treatment_date");
                treatment[5] = rs.getString("diagnosis");
                treatment[6] = rs.getString("medication_prescribed");
                treatment[7] = rs.getBoolean("follow_up_required") ? 
                    "Yes - " + rs.getString("follow_up_date") : "No";
                treatments.add(treatment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return treatments;
    }
}