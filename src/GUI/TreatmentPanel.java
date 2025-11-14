package GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreatmentPanel extends JPanel {
    private JComboBox<String> patientCombo, doctorCombo;
    private JTextField treatmentNameField, treatmentDateField;
    private JTextArea diagnosisArea, medicationArea, descriptionArea;
    private JCheckBox followUpCheck;
    private JTextField followUpDateField;
    private JTable treatmentTable;
    private DefaultTableModel tableModel;
    
    private List<Integer> patientIds = new ArrayList<>();
    private List<Integer> doctorIds = new ArrayList<>();
    
    public TreatmentPanel() {
        initializeComponents();
        loadPatientAndDoctorData();
        loadTreatmentData();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Form Panel
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.NORTH);
        
        // Table Panel
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Treatment Record"));
        
        // Patient and Doctor selection
        panel.add(new JLabel("Patient:"));
        patientCombo = new JComboBox<>();
        panel.add(patientCombo);
        
        panel.add(new JLabel("Doctor:"));
        doctorCombo = new JComboBox<>();
        panel.add(doctorCombo);
        
        // Treatment details
        panel.add(new JLabel("Treatment Name:"));
        treatmentNameField = new JTextField();
        panel.add(treatmentNameField);
        
        panel.add(new JLabel("Treatment Date (YYYY-MM-DD):"));
        treatmentDateField = new JTextField();
        panel.add(treatmentDateField);
        
        panel.add(new JLabel("Diagnosis:"));
        diagnosisArea = new JTextArea(2, 20);
        JScrollPane diagnosisScroll = new JScrollPane(diagnosisArea);
        panel.add(diagnosisScroll);
        
        panel.add(new JLabel("Medication Prescribed:"));
        medicationArea = new JTextArea(2, 20);
        JScrollPane medicationScroll = new JScrollPane(medicationArea);
        panel.add(medicationScroll);
        
        panel.add(new JLabel("Treatment Description:"));
        descriptionArea = new JTextArea(3, 20);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        panel.add(descriptionScroll);
        
        // Follow-up
        panel.add(new JLabel("Follow-up Required:"));
        followUpCheck = new JCheckBox();
        panel.add(followUpCheck);
        
        panel.add(new JLabel("Follow-up Date (YYYY-MM-DD):"));
        followUpDateField = new JTextField();
        panel.add(followUpDateField);
        
        // Buttons
        JButton addButton = new JButton("Add Treatment Record");
        addButton.addActionListener(new AddTreatmentListener());
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        
        panel.add(new JLabel());
        panel.add(buttonPanel);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Treatment ID", "Patient", "Doctor", "Treatment Name", "Treatment Date", "Diagnosis", "Medication", "Follow-up"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        treatmentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(treatmentTable);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadTreatmentData());
        
        JButton deleteButton = new JButton("Delete Treatment");
        deleteButton.addActionListener(new DeleteTreatmentListener());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadPatientAndDoctorData() {
        // Load patients
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT patient_id, first_name, last_name FROM patients")) {
            
            patientCombo.removeAllItems();
            patientIds.clear();
            patientCombo.addItem("Select Patient");
            
            while (rs.next()) {
                int id = rs.getInt("patient_id");
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                patientIds.add(id);
                patientCombo.addItem(name);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Load doctors
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT doctor_id, first_name, last_name FROM doctors")) {
            
            doctorCombo.removeAllItems();
            doctorIds.clear();
            doctorCombo.addItem("Select Doctor");
            
            while (rs.next()) {
                int id = rs.getInt("doctor_id");
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                doctorIds.add(id);
                doctorCombo.addItem(name);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadTreatmentData() {
        tableModel.setRowCount(0);
        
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
                String[] treatment = new String[8];
                treatment[0] = String.valueOf(rs.getInt("treatment_id"));
                treatment[1] = rs.getString("patient_first") + " " + rs.getString("patient_last");
                treatment[2] = rs.getString("doctor_first") + " " + rs.getString("doctor_last");
                treatment[3] = rs.getString("treatment_name");
                treatment[4] = rs.getString("treatment_date");
                treatment[5] = rs.getString("diagnosis");
                treatment[6] = rs.getString("medication_prescribed");
                treatment[7] = rs.getBoolean("follow_up_required") ? "Yes - " + rs.getString("follow_up_date") : "No";
                tableModel.addRow(treatment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void clearForm() {
        patientCombo.setSelectedIndex(0);
        doctorCombo.setSelectedIndex(0);
        treatmentNameField.setText("");
        treatmentDateField.setText("");
        diagnosisArea.setText("");
        medicationArea.setText("");
        descriptionArea.setText("");
        followUpCheck.setSelected(false);
        followUpDateField.setText("");
    }
    
    private class AddTreatmentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int patientIndex = patientCombo.getSelectedIndex();
            int doctorIndex = doctorCombo.getSelectedIndex();
            String treatmentName = treatmentNameField.getText().trim();
            String treatmentDate = treatmentDateField.getText().trim();
            String diagnosis = diagnosisArea.getText().trim();
            String medication = medicationArea.getText().trim();
            String description = descriptionArea.getText().trim();
            boolean followUpRequired = followUpCheck.isSelected();
            String followUpDate = followUpDateField.getText().trim();
            
            if (patientIndex <= 0 || doctorIndex <= 0 || treatmentName.isEmpty() || treatmentDate.isEmpty()) {
                JOptionPane.showMessageDialog(TreatmentPanel.this, 
                    "Please fill in all required fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int patientId = patientIds.get(patientIndex - 1);
            int doctorId = doctorIds.get(doctorIndex - 1);
            
            boolean success = addTreatmentRecord(patientId, doctorId, treatmentName, description, 
                                               treatmentDate, diagnosis, medication, followUpRequired, followUpDate);
            
            if (success) {
                JOptionPane.showMessageDialog(TreatmentPanel.this, "Treatment record added successfully!");
                clearForm();
                loadTreatmentData();
            } else {
                JOptionPane.showMessageDialog(TreatmentPanel.this, 
                    "Failed to add treatment record", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private boolean addTreatmentRecord(int patientId, int doctorId, String treatmentName, String description,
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
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                return false;
            }
        }
    }
    
    private class DeleteTreatmentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = treatmentTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(TreatmentPanel.this, 
                    "Please select a treatment record to delete", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int treatmentId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(
                TreatmentPanel.this,
                "Are you sure you want to delete this treatment record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                deleteTreatmentRecord(treatmentId);
            }
        }
        
        private void deleteTreatmentRecord(int treatmentId) {
            String sql = "DELETE FROM treatments WHERE treatment_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, treatmentId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(TreatmentPanel.this, "Treatment record deleted successfully!");
                    loadTreatmentData();
                } else {
                    JOptionPane.showMessageDialog(TreatmentPanel.this, 
                        "Failed to delete treatment record", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(TreatmentPanel.this, 
                    "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}