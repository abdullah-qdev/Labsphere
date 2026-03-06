package labsphere.ui;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {
        setTitle("LabSphere - Laboratory Test Results Portal");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        // Setup simple layout
        setLayout(new BorderLayout());
        
        // Header
        JLabel headerLabel = new JLabel("Welcome to LabSphere", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(headerLabel, BorderLayout.NORTH);
        
        // Navigation Buttons Panel
        JPanel navPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        
        JButton patientsBtn = new JButton("Manage Patients");
        JButton testCatalogBtn = new JButton("Test Catalog");
        JButton samplesBtn = new JButton("Manage Samples");
        JButton resultsBtn = new JButton("Test Results");
        
        // Use a larger font for buttons
        Font btnFont = new Font("Arial", Font.PLAIN, 18);
        patientsBtn.setFont(btnFont);
        testCatalogBtn.setFont(btnFont);
        samplesBtn.setFont(btnFont);
        resultsBtn.setFont(btnFont);
        
        navPanel.add(patientsBtn);
        navPanel.add(testCatalogBtn);
        navPanel.add(samplesBtn);
        navPanel.add(resultsBtn);
        
        // Add navigation panel to center
        add(navPanel, BorderLayout.CENTER);
        
        // Status Bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        JLabel statusLabel = new JLabel("Status: System Ready. Database connection pending.");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);
    }
}
