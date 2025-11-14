package GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentPanel extends JPanel {
    private JComboBox<String> patientCombo, doctorCombo;
    private JTextField dateField, timeField;
    private JTextArea descriptionArea;
    private JTable appointmentTable;
    private DefaultTableModel tableModel;
    private AppointmentModule appointmentModule;
    
    // Lists to store IDs for combobox selection
    private List<Integer> patientIds = new ArrayList<>();
    private List<Integer> doctorIds = new ArrayList<>();
    
    public AppointmentPanel() {
        appointmentModule = new AppointmentModule();
        initializeComponents();
        loadPatientAndDoctorData();
        loadAppointmentData();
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
        panel.setBorder(BorderFactory.createTitledBorder("Schedule Appointment"));
        
        // Patient selection
        panel.add(new JLabel("Patient:"));
        patientCombo = new JComboBox<>();
        panel.add(patientCombo);
        
        // Doctor selection
        panel.add(new JLabel("Doctor:"));
        doctorCombo = new JComboBox<>();
        panel.add(doctorCombo);
        
        // Date and time
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField();
        panel.add(dateField);
        
        panel.add(new JLabel("Time (HH:MM:SS):"));
        timeField = new JTextField();
        panel.add(timeField);
        
        panel.add(new JLabel("Description:"));
        descriptionArea = new JTextArea(3, 20);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        panel.add(descScroll);
        
        // Buttons
        JButton scheduleButton = new JButton("Schedule Appointment");
        scheduleButton.addActionListener(new ScheduleAppointmentListener());
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(scheduleButton);
        buttonPanel.add(clearButton);
        
        panel.add(new JLabel());
        panel.add(buttonPanel);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Appointment ID", "Patient", "Doctor", "Specialization", "Date", "Time", "Status", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        appointmentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(appointmentTable);
        
        // Action buttons
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadAppointmentData());
        
        JButton updateStatusButton = new JButton("Update Status");
        updateStatusButton.addActionListener(new UpdateStatusListener());
        
        JButton deleteButton = new JButton("Delete Appointment");
        deleteButton.addActionListener(new DeleteAppointmentListener());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(updateStatusButton);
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
             ResultSet rs = stmt.executeQuery("SELECT doctor_id, first_name, last_name, specialization FROM doctors")) {
            
            doctorCombo.removeAllItems();
            doctorIds.clear();
            doctorCombo.addItem("Select Doctor");
            
            while (rs.next()) {
                int id = rs.getInt("doctor_id");
                String name = rs.getString("first_name") + " " + rs.getString("last_name") + " - " + rs.getString("specialization");
                doctorIds.add(id);
                doctorCombo.addItem(name);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadAppointmentData() {
        tableModel.setRowCount(0);
        List<String[]> appointments = appointmentModule.getAllAppointments();
        for (String[] appointment : appointments) {
            tableModel.addRow(appointment);
        }
    }
    
    private void clearForm() {
        patientCombo.setSelectedIndex(0);
        doctorCombo.setSelectedIndex(0);
        dateField.setText("");
        timeField.setText("");
        descriptionArea.setText("");
    }
    
    private class ScheduleAppointmentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int patientIndex = patientCombo.getSelectedIndex();
            int doctorIndex = doctorCombo.getSelectedIndex();
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (patientIndex <= 0 || doctorIndex <= 0 || date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, 
                    "Please fill in all required fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int patientId = patientIds.get(patientIndex - 1);
            int doctorId = doctorIds.get(doctorIndex - 1);
            
            boolean success = appointmentModule.scheduleAppointment(patientId, doctorId, date, time, description);
            
            if (success) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, "Appointment scheduled successfully!");
                clearForm();
                loadAppointmentData();
            } else {
                JOptionPane.showMessageDialog(AppointmentPanel.this, 
                    "Failed to schedule appointment", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class UpdateStatusListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, 
                    "Please select an appointment to update", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int appointmentId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            String[] statusOptions = {"Scheduled", "Completed", "Cancelled", "No-Show"};
            
            String newStatus = (String) JOptionPane.showInputDialog(
                AppointmentPanel.this,
                "Select new status:",
                "Update Appointment Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statusOptions,
                statusOptions[0]
            );
            
            if (newStatus != null) {
                updateAppointmentStatus(appointmentId, newStatus);
            }
        }
        
        private void updateAppointmentStatus(int appointmentId, String status) {
            String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, status);
                stmt.setInt(2, appointmentId);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(AppointmentPanel.this, "Appointment status updated successfully!");
                    loadAppointmentData();
                } else {
                    JOptionPane.showMessageDialog(AppointmentPanel.this, 
                        "Failed to update appointment status", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(AppointmentPanel.this, 
                    "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class DeleteAppointmentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = appointmentTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, 
                    "Please select an appointment to delete", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int appointmentId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(
                AppointmentPanel.this,
                "Are you sure you want to delete this appointment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                deleteAppointment(appointmentId);
            }
        }
        
        private void deleteAppointment(int appointmentId) {
            String sql = "DELETE FROM appointments WHERE appointment_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, appointmentId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(AppointmentPanel.this, "Appointment deleted successfully!");
                    loadAppointmentData();
                } else {
                    JOptionPane.showMessageDialog(AppointmentPanel.this, 
                        "Failed to delete appointment", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(AppointmentPanel.this, 
                    "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}