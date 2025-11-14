package GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingPanel extends JPanel {
    private JComboBox<String> patientCombo, appointmentCombo, treatmentCombo, paymentStatusCombo, paymentMethodCombo;
    private JTextField billDateField, consultationFeeField, medicationField, treatmentField, otherChargesField;
    private JLabel totalAmountLabel;
    private JTable billingTable;
    private DefaultTableModel tableModel;
    
    private List<Integer> patientIds = new ArrayList<>();
    private List<Integer> appointmentIds = new ArrayList<>();
    private List<Integer> treatmentIds = new ArrayList<>();
    
    public BillingPanel() {
        initializeComponents();
        loadPatientData();
        loadBillingData();
        setupCalculations();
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
        panel.setBorder(BorderFactory.createTitledBorder("Billing Information"));
        
        // Patient and related records selection
        panel.add(new JLabel("Patient:"));
        patientCombo = new JComboBox<>();
        patientCombo.addActionListener(e -> loadPatientAppointmentsAndTreatments());
        panel.add(patientCombo);
        
        panel.add(new JLabel("Appointment (Optional):"));
        appointmentCombo = new JComboBox<>();
        panel.add(appointmentCombo);
        
        panel.add(new JLabel("Treatment (Optional):"));
        treatmentCombo = new JComboBox<>();
        panel.add(treatmentCombo);
        
        // Billing details
        panel.add(new JLabel("Bill Date (YYYY-MM-DD):"));
        billDateField = new JTextField();
        panel.add(billDateField);
        
        panel.add(new JLabel("Consultation Fee:"));
        consultationFeeField = new JTextField("0.00");
        panel.add(consultationFeeField);
        
        panel.add(new JLabel("Medication Charges:"));
        medicationField = new JTextField("0.00");
        panel.add(medicationField);
        
        panel.add(new JLabel("Treatment Charges:"));
        treatmentField = new JTextField("0.00");
        panel.add(treatmentField);
        
        panel.add(new JLabel("Other Charges:"));
        otherChargesField = new JTextField("0.00");
        panel.add(otherChargesField);
        
        panel.add(new JLabel("Total Amount:"));
        totalAmountLabel = new JLabel("0.00");
        totalAmountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(totalAmountLabel);
        
        // Payment information
        panel.add(new JLabel("Payment Status:"));
        paymentStatusCombo = new JComboBox<>(new String[]{"Pending", "Paid", "Partial"});
        panel.add(paymentStatusCombo);
        
        panel.add(new JLabel("Payment Method:"));
        paymentMethodCombo = new JComboBox<>(new String[]{"Cash", "Credit Card", "Debit Card", "Insurance", "Online Transfer"});
        panel.add(paymentMethodCombo);
        
        // Buttons
        JButton generateButton = new JButton("Generate Bill");
        generateButton.addActionListener(new GenerateBillListener());
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());
        
        JButton calculateButton = new JButton("Calculate Total");
        calculateButton.addActionListener(e -> calculateTotal());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(generateButton);
        buttonPanel.add(calculateButton);
        buttonPanel.add(clearButton);
        
        panel.add(new JLabel());
        panel.add(buttonPanel);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Bill ID", "Patient", "Bill Date", "Consultation", "Medication", "Treatment", "Other", "Total", "Status", "Payment Method"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        billingTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(billingTable);
        
        // Action buttons
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBillingData());
        
        JButton updatePaymentButton = new JButton("Update Payment");
        updatePaymentButton.addActionListener(new UpdatePaymentListener());
        
        JButton deleteButton = new JButton("Delete Bill");
        deleteButton.addActionListener(new DeleteBillListener());
        
        JButton printButton = new JButton("Print Bill");
        printButton.addActionListener(new PrintBillListener());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(updatePaymentButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(printButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void setupCalculations() {
        // Add document listeners to auto-calculate total when values change
        javax.swing.event.DocumentListener docListener = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calculateTotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calculateTotal(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calculateTotal(); }
        };
        
        consultationFeeField.getDocument().addDocumentListener(docListener);
        medicationField.getDocument().addDocumentListener(docListener);
        treatmentField.getDocument().addDocumentListener(docListener);
        otherChargesField.getDocument().addDocumentListener(docListener);
    }
    
    private void calculateTotal() {
        try {
            double consultation = Double.parseDouble(consultationFeeField.getText().isEmpty() ? "0" : consultationFeeField.getText());
            double medication = Double.parseDouble(medicationField.getText().isEmpty() ? "0" : medicationField.getText());
            double treatment = Double.parseDouble(treatmentField.getText().isEmpty() ? "0" : treatmentField.getText());
            double other = Double.parseDouble(otherChargesField.getText().isEmpty() ? "0" : otherChargesField.getText());
            
            double total = consultation + medication + treatment + other;
            totalAmountLabel.setText(String.format("%.2f", total));
            
        } catch (NumberFormatException e) {
            totalAmountLabel.setText("0.00");
        }
    }
    
    private void loadPatientData() {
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
    }
    
    private void loadPatientAppointmentsAndTreatments() {
        int patientIndex = patientCombo.getSelectedIndex();
        if (patientIndex <= 0) return;
        
        int patientId = patientIds.get(patientIndex - 1);
        
        // Load patient's appointments
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT appointment_id, appointment_date FROM appointments WHERE patient_id = ? AND status != 'Cancelled'")) {
            
            appointmentCombo.removeAllItems();
            appointmentIds.clear();
            appointmentCombo.addItem("No Appointment");
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("appointment_id");
                String date = rs.getString("appointment_date");
                appointmentIds.add(id);
                appointmentCombo.addItem("Appt #" + id + " - " + date);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Load patient's treatments
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT treatment_id, treatment_name, treatment_date FROM treatments WHERE patient_id = ?")) {
            
            treatmentCombo.removeAllItems();
            treatmentIds.clear();
            treatmentCombo.addItem("No Treatment");
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("treatment_id");
                String name = rs.getString("treatment_name");
                String date = rs.getString("treatment_date");
                treatmentIds.add(id);
                treatmentCombo.addItem("Treatment #" + id + " - " + name + " (" + date + ")");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadBillingData() {
        tableModel.setRowCount(0);
        
        String sql = "SELECT b.*, p.first_name, p.last_name " +
                    "FROM billing b " +
                    "JOIN patients p ON b.patient_id = p.patient_id " +
                    "ORDER BY b.bill_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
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
                tableModel.addRow(bill);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void clearForm() {
        patientCombo.setSelectedIndex(0);
        billDateField.setText("");
        consultationFeeField.setText("0.00");
        medicationField.setText("0.00");
        treatmentField.setText("0.00");
        otherChargesField.setText("0.00");
        paymentStatusCombo.setSelectedIndex(0);
        paymentMethodCombo.setSelectedIndex(0);
        calculateTotal();
    }
    
    private class GenerateBillListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int patientIndex = patientCombo.getSelectedIndex();
            int appointmentIndex = appointmentCombo.getSelectedIndex();
            int treatmentIndex = treatmentCombo.getSelectedIndex();
            String billDate = billDateField.getText().trim();
            
            if (patientIndex <= 0 || billDate.isEmpty()) {
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Please select a patient and enter bill date", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                int patientId = patientIds.get(patientIndex - 1);
                Integer appointmentId = appointmentIndex > 0 ? appointmentIds.get(appointmentIndex - 1) : null;
                Integer treatmentId = treatmentIndex > 0 ? treatmentIds.get(treatmentIndex - 1) : null;
                
                double consultation = Double.parseDouble(consultationFeeField.getText());
                double medication = Double.parseDouble(medicationField.getText());
                double treatmentCharge = Double.parseDouble(treatmentField.getText());
                double other = Double.parseDouble(otherChargesField.getText());
                double total = Double.parseDouble(totalAmountLabel.getText());
                
                String paymentStatus = (String) paymentStatusCombo.getSelectedItem();
                String paymentMethod = (String) paymentMethodCombo.getSelectedItem();
                
                boolean success = generateBill(patientId, appointmentId, treatmentId, billDate,
                                             consultation, medication, treatmentCharge, other, total,
                                             paymentStatus, paymentMethod);
                
                if (success) {
                    JOptionPane.showMessageDialog(BillingPanel.this, "Bill generated successfully!");
                    clearForm();
                    loadBillingData();
                } else {
                    JOptionPane.showMessageDialog(BillingPanel.this, 
                        "Failed to generate bill", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Please enter valid numbers for all charge fields", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private boolean generateBill(int patientId, Integer appointmentId, Integer treatmentId, String billDate,
                                   double consultation, double medication, double treatmentCharge, double other, double total,
                                   String paymentStatus, String paymentMethod) {
            String sql = "INSERT INTO billing (patient_id, appointment_id, treatment_id, bill_date, " +
                        "consultation_fee, medication_charges, treatment_charges, other_charges, total_amount, " +
                        "payment_status, payment_method) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, patientId);
                if (appointmentId != null) stmt.setInt(2, appointmentId); else stmt.setNull(2, Types.INTEGER);
                if (treatmentId != null) stmt.setInt(3, treatmentId); else stmt.setNull(3, Types.INTEGER);
                stmt.setString(4, billDate);
                stmt.setDouble(5, consultation);
                stmt.setDouble(6, medication);
                stmt.setDouble(7, treatmentCharge);
                stmt.setDouble(8, other);
                stmt.setDouble(9, total);
                stmt.setString(10, paymentStatus);
                stmt.setString(11, paymentMethod);
                
                int rowsAffected = stmt.executeUpdate();
                return rowsAffected > 0;
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                return false;
            }
        }
    }
    
    private class UpdatePaymentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = billingTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Please select a bill to update payment", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int billId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            String currentStatus = tableModel.getValueAt(selectedRow, 8).toString();
            
            // Create payment update dialog
            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Pending", "Paid", "Partial"});
            statusCombo.setSelectedItem(currentStatus);
            
            JComboBox<String> methodCombo = new JComboBox<>(new String[]{"Cash", "Credit Card", "Debit Card", "Insurance", "Online Transfer"});
            
            JTextField paymentDateField = new JTextField();
            
            panel.add(new JLabel("New Payment Status:"));
            panel.add(statusCombo);
            panel.add(new JLabel("Payment Method:"));
            panel.add(methodCombo);
            panel.add(new JLabel("Payment Date (YYYY-MM-DD):"));
            panel.add(paymentDateField);
            
            int result = JOptionPane.showConfirmDialog(
                BillingPanel.this,
                panel,
                "Update Payment Information",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            
            if (result == JOptionPane.OK_OPTION) {
                updatePaymentInfo(billId, (String) statusCombo.getSelectedItem(), 
                               (String) methodCombo.getSelectedItem(), paymentDateField.getText().trim());
            }
        }
        
        private void updatePaymentInfo(int billId, String status, String method, String paymentDate) {
            String sql = "UPDATE billing SET payment_status = ?, payment_method = ?, " +
                        "payment_date = ? WHERE bill_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, status);
                stmt.setString(2, method);
                stmt.setString(3, paymentDate.isEmpty() ? null : paymentDate);
                stmt.setInt(4, billId);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(BillingPanel.this, "Payment information updated successfully!");
                    loadBillingData();
                } else {
                    JOptionPane.showMessageDialog(BillingPanel.this, 
                        "Failed to update payment information", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class DeleteBillListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = billingTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Please select a bill to delete", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int billId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(
                BillingPanel.this,
                "Are you sure you want to delete this bill?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                deleteBill(billId);
            }
        }
        
        private void deleteBill(int billId) {
            String sql = "DELETE FROM billing WHERE bill_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, billId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(BillingPanel.this, "Bill deleted successfully!");
                    loadBillingData();
                } else {
                    JOptionPane.showMessageDialog(BillingPanel.this, 
                        "Failed to delete bill", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class PrintBillListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = billingTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(BillingPanel.this, 
                    "Please select a bill to print", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Simple print dialog - in real application, you would generate a proper report
            StringBuilder billContent = new StringBuilder();
            billContent.append("=== HOSPITAL BILL ===\n\n");
            
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                billContent.append(tableModel.getColumnName(i)).append(": ")
                          .append(tableModel.getValueAt(selectedRow, i)).append("\n");
            }
            
            billContent.append("\n=== END OF BILL ===");
            
            JTextArea textArea = new JTextArea(billContent.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(BillingPanel.this, scrollPane, "Bill Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}