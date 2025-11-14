package GUI;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PatientPanel extends JPanel {
    private JTextField firstNameField, lastNameField, dobField, contactField, emergencyField, bloodTypeField;
    private JTextArea addressArea;
    private JComboBox<String> genderCombo;
    private JTable patientTable;
    private DefaultTableModel tableModel;
    private PatientModule patientModule;
    
    public PatientPanel() {
        patientModule = new PatientModule();
        initializeComponents();
        loadPatientData();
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
        panel.setBorder(BorderFactory.createTitledBorder("Patient Information"));
        
        // Form fields
        panel.add(new JLabel("First Name:"));
        firstNameField = new JTextField();
        panel.add(firstNameField);
        
        panel.add(new JLabel("Last Name:"));
        lastNameField = new JTextField();
        panel.add(lastNameField);
        
        panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        dobField = new JTextField();
        panel.add(dobField);
        
        panel.add(new JLabel("Gender:"));
        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        panel.add(genderCombo);
        
        panel.add(new JLabel("Contact Number:"));
        contactField = new JTextField();
        panel.add(contactField);
        
        panel.add(new JLabel("Emergency Contact:"));
        emergencyField = new JTextField();
        panel.add(emergencyField);
        
        panel.add(new JLabel("Blood Type:"));
        bloodTypeField = new JTextField();
        panel.add(bloodTypeField);
        
        panel.add(new JLabel("Address:"));
        addressArea = new JTextArea(3, 20);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        panel.add(addressScroll);
        
        // Buttons
        JButton addButton = new JButton("Add Patient");
        addButton.addActionListener(new AddPatientListener());
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        
        panel.add(new JLabel()); // Empty cell for alignment
        panel.add(buttonPanel);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Table model
        String[] columns = {"ID", "First Name", "Last Name", "DOB", "Gender", "Contact", "Emergency", "Blood Type", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        patientTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(patientTable);
        
        // Action buttons for table
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadPatientData());
        
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(new DeletePatientListener());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadPatientData() {
        tableModel.setRowCount(0); // Clear existing data
        
        java.util.List<String[]> patients = patientModule.getAllPatients();
        for (String[] patient : patients) {
            tableModel.addRow(patient);
        }
    }
    
    private void clearForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        dobField.setText("");
        contactField.setText("");
        emergencyField.setText("");
        bloodTypeField.setText("");
        addressArea.setText("");
        genderCombo.setSelectedIndex(0);
    }
    
    private class AddPatientListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String dob = dobField.getText().trim();
            String gender = (String) genderCombo.getSelectedItem();
            String contact = contactField.getText().trim();
            String emergency = emergencyField.getText().trim();
            String bloodType = bloodTypeField.getText().trim();
            String address = addressArea.getText().trim();
            
            // Validation
            if (firstName.isEmpty() || lastName.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(PatientPanel.this, 
                    "Please fill in all required fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean success = patientModule.addPatient(firstName, lastName, dob, gender, 
                                                     contact, address, emergency, bloodType);
            
            if (success) {
                JOptionPane.showMessageDialog(PatientPanel.this, "Patient added successfully!");
                clearForm();
                loadPatientData();
            } else {
                JOptionPane.showMessageDialog(PatientPanel.this, 
                    "Failed to add patient", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class DeletePatientListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = patientTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(PatientPanel.this, 
                    "Please select a patient to delete", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int patientId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            int confirm = JOptionPane.showConfirmDialog(PatientPanel.this, 
                "Are you sure you want to delete this patient?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = patientModule.deletePatient(patientId);
                if (success) {
                    JOptionPane.showMessageDialog(PatientPanel.this, "Patient deleted successfully!");
                    loadPatientData();
                } else {
                    JOptionPane.showMessageDialog(PatientPanel.this, 
                        "Failed to delete patient", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}