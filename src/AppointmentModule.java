import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentModule {
    
    public boolean scheduleAppointment(int patientId, int doctorId, String date, String time, String description) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, description) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            stmt.setInt(2, doctorId);
            stmt.setString(3, date);
            stmt.setString(4, time);
            stmt.setString(5, description);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<String[]> getAllAppointments() {
        List<String[]> appointments = new ArrayList<>();
        String sql = "SELECT a.*, p.first_name as patient_first, p.last_name as patient_last, " +
                    "d.first_name as doctor_first, d.last_name as doctor_last, d.specialization " +
                    "FROM appointments a " +
                    "JOIN patients p ON a.patient_id = p.patient_id " +
                    "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                    "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] appointment = new String[8];
                appointment[0] = String.valueOf(rs.getInt("appointment_id"));
                appointment[1] = rs.getString("patient_first") + " " + rs.getString("patient_last");
                appointment[2] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                appointment[3] = rs.getString("specialization");
                appointment[4] = rs.getString("appointment_date");
                appointment[5] = rs.getString("appointment_time");
                appointment[6] = rs.getString("status");
                appointment[7] = rs.getString("description");
                appointments.add(appointment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }
}