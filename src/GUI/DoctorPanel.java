package GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DoctorPanel extends JPanel {
    private JTextField firstNameField, lastNameField, specializationField, contactField, emailField, qualificationField, experienceField, feeField;
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private DoctorModule doctorModule;
    
    public DoctorPanel() {
        doctorModule = new DoctorModule();
        initializeComponents();
        loadDoctorData();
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
        panel.setBorder(BorderFactory.createTitledBorder("Doctor Information"));
        
        panel.add(new JLabel("First Name:"));
        firstNameField = new JTextField();
        panel.add(firstNameField);
        
        panel.add(new JLabel("Last Name:"));
        lastNameField = new JTextField();
        panel.add(lastNameField);
        
        panel.add(new JLabel("Specialization:"));
        specializationField = new JTextField();
        panel.add(specializationField);
        
        panel.add(new JLabel("Contact Number:"));
        contactField = new JTextField();
        panel.add(contactField);
        
        panel.add(new JLabel("Email:"));
        emailField = new JTextField();
        panel.add(emailField);
        
        panel.add(new JLabel("Qualification:"));
        qualificationField = new JTextField();
        panel.add(qualificationField);
        
        panel.add(new JLabel("Experience (Years):"));
        experienceField = new JTextField();
        panel.add(experienceField);
        
        panel.add(new JLabel("Consultation Fee:"));
        feeField = new JTextField();
        panel.add(feeField);
        
        JButton addButton = new JButton("Add Doctor");
        addButton.addActionListener(new AddDoctorListener());
        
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
        
        String[] columns = {"ID", "First Name", "Last Name", "Specialization", "Contact", "Email", "Qualification", "Experience", "Fee"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        doctorTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(doctorTable);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadDoctorData());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadDoctorData() {
        tableModel.setRowCount(0);
        java.util.List<String[]> doctors = doctorModule.getAllDoctors();
        for (String[] doctor : doctors) {
            tableModel.addRow(doctor);
        }
    }
    
    private void clearForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        specializationField.setText("");
        contactField.setText("");
        emailField.setText("");
        qualificationField.setText("");
        experienceField.setText("");
        feeField.setText("");
    }
    
    private class AddDoctorListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String specialization = specializationField.getText().trim();
                String contact = contactField.getText().trim();
                String email = emailField.getText().trim();
                String qualification = qualificationField.getText().trim();
                int experience = Integer.parseInt(experienceField.getText().trim());
                double fee = Double.parseDouble(feeField.getText().trim());
                
                if (firstName.isEmpty() || lastName.isEmpty() || specialization.isEmpty()) {
                    JOptionPane.showMessageDialog(DoctorPanel.this, 
                        "Please fill in all required fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                boolean success = doctorModule.addDoctor(firstName, lastName, specialization, 
                                                       contact, email, qualification, experience, fee);
                
                if (success) {
                    JOptionPane.showMessageDialog(DoctorPanel.this, "Doctor added successfully!");
                    clearForm();
                    loadDoctorData();
                } else {
                    JOptionPane.showMessageDialog(DoctorPanel.this, 
                        "Failed to add doctor", "Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(DoctorPanel.this, 
                    "Please enter valid numbers for experience and fee", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}