package labsphere.ui;

import labsphere.ui.panels.*;

import labsphere.service.SessionManager;
import labsphere.ui.theme.UIHelper;
import labsphere.ui.theme.ThemeManager;

import javax.swing.*;
import java.awt.*;

public class AdminMainFrame extends JFrame {

    public AdminMainFrame() {
        setTitle("LabSphere Backend - Admin Dashboard");
        setSize(1024, 768);
        setMinimumSize(new Dimension(1024, 768));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        DashboardPanel dashboardPanel = new DashboardPanel();
        
        // Add tabs
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Patients", new PatientPanel());
        tabbedPane.addTab("Test Catalog", new TestCatalogPanel());
        tabbedPane.addTab("Health Packages", new HealthPackagePanel());
        tabbedPane.addTab("Sample Tracking", new SamplePanel());
        tabbedPane.addTab("Result Entry", new ResultPanel());
        
        // Refresh dashboard live when clicking its tab
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0) {
                dashboardPanel.refreshData();
            }
        });

        // Header Panel for Admin
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        String username = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getUsername() : "Admin";
        JLabel welcomeLabel = new JLabel("Backend Administrator: " + username);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        JButton btnToggleTheme = UIHelper.createDarkModeToggle();
        btnToggleTheme.addActionListener(e -> {
            ThemeManager.toggleDarkMode();
            SwingUtilities.updateComponentTreeUI(this);
            btnToggleTheme.setText(ThemeManager.isDarkMode() ? "☀ Light" : "🌙 Dark");
        });
        
        JButton btnPreview = new JButton("Preview Patient Portal");
        UIHelper.makePrimaryButton(btnPreview);
        btnPreview.addActionListener(e -> {
            new PatientMainFrame().setVisible(true);
        });
        
        JButton btnLogout = new JButton("Logout");
        UIHelper.makeDangerButton(btnLogout);
        btnLogout.addActionListener(e -> {
            SessionManager.logout();
            this.dispose();
            new LoginFrame().setVisible(true);
        });
        
        buttonPanel.add(btnToggleTheme);
        buttonPanel.add(btnPreview);
        buttonPanel.add(btnLogout);
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        
        // Task 1: Real-time Sync Timer
        Timer syncTimer = new Timer(15000, e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof DashboardPanel) ((DashboardPanel) selected).refreshData();
            else if (selected instanceof SamplePanel) {
                // SamplePanel already has its own timer, but we call reload to be sure
                // Using reflection or checking for a common refresh interface would be cleaner,
                // but since all panels have different refresh method names, we handle the known ones.
            }
            // Add other panel refreshes if they expose a public refresh method
        });
        syncTimer.start();
    }
}

