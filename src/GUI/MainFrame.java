package GUI;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    
    public MainFrame() {
        setTitle("Hospital Management System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        // Create panels for each module
        PatientPanel patientPanel = new PatientPanel();
        DoctorPanel doctorPanel = new DoctorPanel();
        AppointmentPanel appointmentPanel = new AppointmentPanel();
        TreatmentPanel treatmentPanel = new TreatmentPanel();
        BillingPanel billingPanel = new BillingPanel();
        
        // Add tabs - CORRECTED SYNTAX
        tabbedPane.addTab("Patients", patientPanel);
        tabbedPane.addTab("Doctors", doctorPanel);
        tabbedPane.addTab("Appointments", appointmentPanel);
        tabbedPane.addTab("Treatments", treatmentPanel);
        tabbedPane.addTab("Billing", billingPanel);
        
        add(tabbedPane); // CORRECTED VARIABLE NAME
    }
    
    public static void main(String[] args) {
        // Test database connection
        DatabaseConnection.testConnection();
        
        // CORRECTED METHOD CALLS
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}