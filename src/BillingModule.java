import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingModule {
    
    // Generate a new bill
    public boolean generateBill(int patientId, Integer appointmentId, Integer treatmentId, String billDate,
                              double consultationFee, double medicationCharges, double treatmentCharges,
                              double otherCharges, double totalAmount, String paymentStatus, String paymentMethod) {
        String sql = "INSERT INTO billing (patient_id, appointment_id, treatment_id, bill_date, " +
                    "consultation_fee, medication_charges, treatment_charges, other_charges, total_amount, " +
                    "payment_status, payment_method) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            if (appointmentId != null) {
                stmt.setInt(2, appointmentId);
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            if (treatmentId != null) {
                stmt.setInt(3, treatmentId);
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setString(4, billDate);
            stmt.setDouble(5, consultationFee);
            stmt.setDouble(6, medicationCharges);
            stmt.setDouble(7, treatmentCharges);
            stmt.setDouble(8, otherCharges);
            stmt.setDouble(9, totalAmount);
            stmt.setString(10, paymentStatus);
            stmt.setString(11, paymentMethod);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all bills
    public List<String[]> getAllBills() {
        List<String[]> bills = new ArrayList<>();
        String sql = "SELECT b.*, p.first_name, p.last_name " +
                    "FROM billing b " +
                    "JOIN patients p ON b.patient_id = p.patient_id " +
                    "ORDER BY b.bill_date DESC, b.bill_id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] bill = new String[14];
                bill[0] = String.valueOf(rs.getInt("bill_id"));
                bill[1] = String.valueOf(rs.getInt("patient_id"));
                bill[2] = rs.getString("first_name") + " " + rs.getString("last_name");
                bill[3] = rs.getString("appointment_id") != null ? rs.getString("appointment_id") : "N/A";
                bill[4] = rs.getString("treatment_id") != null ? rs.getString("treatment_id") : "N/A";
                bill[5] = rs.getString("bill_date");
                bill[6] = String.format("%.2f", rs.getDouble("consultation_fee"));
                bill[7] = String.format("%.2f", rs.getDouble("medication_charges"));
                bill[8] = String.format("%.2f", rs.getDouble("treatment_charges"));
                bill[9] = String.format("%.2f", rs.getDouble("other_charges"));
                bill[10] = String.format("%.2f", rs.getDouble("total_amount"));
                bill[11] = rs.getString("payment_status");
                bill[12] = rs.getString("payment_method");
                bill[13] = rs.getString("payment_date");
                bills.add(bill);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }
    
    // Get bills by patient ID
    public List<String[]> getBillsByPatient(int patientId) {
        List<String[]> bills = new ArrayList<>();
        String sql = "SELECT b.* FROM billing b WHERE b.patient_id = ? ORDER BY b.bill_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] bill = new String[10];
                bill[0] = String.valueOf(rs.getInt("bill_id"));
                bill[1] = rs.getString("bill_date");
                bill[2] = String.format("%.2f", rs.getDouble("consultation_fee"));
                bill[3] = String.format("%.2f", rs.getDouble("medication_charges"));
                bill[4] = String.format("%.2f", rs.getDouble("treatment_charges"));
                bill[5] = String.format("%.2f", rs.getDouble("other_charges"));
                bill[6] = String.format("%.2f", rs.getDouble("total_amount"));
                bill[7] = rs.getString("payment_status");
                bill[8] = rs.getString("payment_method");
                bill[9] = rs.getString("payment_date");
                bills.add(bill);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }
    
    // Update payment information
    public boolean updatePaymentInfo(int billId, String paymentStatus, String paymentMethod, String paymentDate) {
        String sql = "UPDATE billing SET payment_status = ?, payment_method = ?, payment_date = ? WHERE bill_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, paymentStatus);
            stmt.setString(2, paymentMethod);
            stmt.setString(3, paymentDate.isEmpty() ? null : paymentDate);
            stmt.setInt(4, billId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete a bill
    public boolean deleteBill(int billId) {
        String sql = "DELETE FROM billing WHERE bill_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get bill by ID
    public String[] getBillById(int billId) {
        String sql = "SELECT b.*, p.first_name, p.last_name, p.contact_number, p.address, " +
                    "a.appointment_date, a.appointment_time, " +
                    "d.first_name as doctor_first, d.last_name as doctor_last, d.specialization, " +
                    "t.treatment_name " +
                    "FROM billing b " +
                    "JOIN patients p ON b.patient_id = p.patient_id " +
                    "LEFT JOIN appointments a ON b.appointment_id = a.appointment_id " +
                    "LEFT JOIN doctors d ON a.doctor_id = d.doctor_id " +
                    "LEFT JOIN treatments t ON b.treatment_id = t.treatment_id " +
                    "WHERE b.bill_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String[] bill = new String[20];
                bill[0] = String.valueOf(rs.getInt("bill_id"));
                bill[1] = rs.getString("first_name") + " " + rs.getString("last_name");
                bill[2] = rs.getString("contact_number");
                bill[3] = rs.getString("address");
                bill[4] = rs.getString("appointment_date") != null ? 
                    rs.getString("appointment_date") + " " + rs.getString("appointment_time") : "N/A";
                bill[5] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                bill[6] = rs.getString("specialization");
                bill[7] = rs.getString("treatment_name");
                bill[8] = rs.getString("bill_date");
                bill[9] = String.format("%.2f", rs.getDouble("consultation_fee"));
                bill[10] = String.format("%.2f", rs.getDouble("medication_charges"));
                bill[11] = String.format("%.2f", rs.getDouble("treatment_charges"));
                bill[12] = String.format("%.2f", rs.getDouble("other_charges"));
                bill[13] = String.format("%.2f", rs.getDouble("total_amount"));
                bill[14] = rs.getString("payment_status");
                bill[15] = rs.getString("payment_method");
                bill[16] = rs.getString("payment_date");
                return bill;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Get billing statistics
    public String[] getBillingStatistics() {
        String[] stats = new String[6];
        String sql1 = "SELECT COUNT(*) as total_bills FROM billing";
        String sql2 = "SELECT COUNT(*) as pending_bills FROM billing WHERE payment_status = 'Pending'";
        String sql3 = "SELECT COUNT(*) as paid_bills FROM billing WHERE payment_status = 'Paid'";
        String sql4 = "SELECT SUM(total_amount) as total_revenue FROM billing WHERE payment_status = 'Paid'";
        String sql5 = "SELECT SUM(total_amount) as pending_revenue FROM billing WHERE payment_status = 'Pending'";
        String sql6 = "SELECT AVG(total_amount) as average_bill FROM billing";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Total bills
            ResultSet rs1 = stmt.executeQuery(sql1);
            if (rs1.next()) stats[0] = String.valueOf(rs1.getInt("total_bills"));
            
            // Pending bills
            ResultSet rs2 = stmt.executeQuery(sql2);
            if (rs2.next()) stats[1] = String.valueOf(rs2.getInt("pending_bills"));
            
            // Paid bills
            ResultSet rs3 = stmt.executeQuery(sql3);
            if (rs3.next()) stats[2] = String.valueOf(rs3.getInt("paid_bills"));
            
            // Total revenue
            ResultSet rs4 = stmt.executeQuery(sql4);
            if (rs4.next()) stats[3] = String.format("%.2f", rs4.getDouble("total_revenue"));
            
            // Pending revenue
            ResultSet rs5 = stmt.executeQuery(sql5);
            if (rs5.next()) stats[4] = String.format("%.2f", rs5.getDouble("pending_revenue"));
            
            // Average bill
            ResultSet rs6 = stmt.executeQuery(sql6);
            if (rs6.next()) stats[5] = String.format("%.2f", rs6.getDouble("average_bill"));
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }
    
    // Search bills by patient name or bill ID
    public List<String[]> searchBills(String searchTerm) {
        List<String[]> bills = new ArrayList<>();
        String sql = "SELECT b.*, p.first_name, p.last_name " +
                    "FROM billing b " +
                    "JOIN patients p ON b.patient_id = p.patient_id " +
                    "WHERE p.first_name LIKE ? OR p.last_name LIKE ? OR b.bill_id LIKE ? " +
                    "ORDER BY b.bill_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String[] bill = new String[10];
                bill[0] = String.valueOf(rs.getInt("bill_id"));
                bill[1] = rs.getString("first_name") + " " + rs.getString("last_name");
                bill[2] = rs.getString("bill_date");
                bill[3] = String.format("%.2f", rs.getDouble("consultation_fee"));
                bill[4] = String.format("%.2f", rs.getDouble("medication_charges"));
                bill[5] = String.format("%.2f", rs.getDouble("treatment_charges"));
                bill[6] = String.format("%.2f", rs.getDouble("other_charges"));
                bill[7] = String.format("%.2f", rs.getDouble("total_amount"));
                bill[8] = rs.getString("payment_status");
                bill[9] = rs.getString("payment_method");
                bills.add(bill);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }
    
    // Get revenue by month for charts
    public List<String[]> getRevenueByMonth() {
        List<String[]> revenueData = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(bill_date, '%Y-%m') as month, " +
                    "SUM(total_amount) as revenue, COUNT(*) as bill_count " +
                    "FROM billing " +
                    "WHERE payment_status = 'Paid' " +
                    "GROUP BY DATE_FORMAT(bill_date, '%Y-%m') " +
                    "ORDER BY month DESC " +
                    "LIMIT 12";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] data = new String[3];
                data[0] = rs.getString("month");
                data[1] = String.format("%.2f", rs.getDouble("revenue"));
                data[2] = String.valueOf(rs.getInt("bill_count"));
                revenueData.add(data);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return revenueData;
    }
    
    // Get outstanding bills (pending payments)
    public List<String[]> getOutstandingBills() {
        List<String[]> bills = new ArrayList<>();
        String sql = "SELECT b.*, p.first_name, p.last_name, p.contact_number " +
                    "FROM billing b " +
                    "JOIN patients p ON b.patient_id = p.patient_id " +
                    "WHERE b.payment_status IN ('Pending', 'Partial') " +
                    "ORDER BY b.bill_date ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] bill = new String[8];
                bill[0] = String.valueOf(rs.getInt("bill_id"));
                bill[1] = rs.getString("first_name") + " " + rs.getString("last_name");
                bill[2] = rs.getString("contact_number");
                bill[3] = rs.getString("bill_date");
                bill[4] = String.format("%.2f", rs.getDouble("total_amount"));
                bill[5] = rs.getString("payment_status");
                bill[6] = rs.getString("payment_method");
                bill[7] = String.valueOf(rs.getInt("patient_id"));
                bills.add(bill);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }
    
    // Check if appointment already has a bill
    public boolean hasAppointmentBill(int appointmentId) {
        String sql = "SELECT COUNT(*) as bill_count FROM billing WHERE appointment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("bill_count") > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Check if treatment already has a bill
    public boolean hasTreatmentBill(int treatmentId) {
        String sql = "SELECT COUNT(*) as bill_count FROM billing WHERE treatment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, treatmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("bill_count") > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}