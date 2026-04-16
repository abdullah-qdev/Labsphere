package labsphere.ui;

import labsphere.model.HealthPackage;
import labsphere.model.Sample;
import labsphere.model.TestCatalog;
import labsphere.model.Patient;
import labsphere.service.HealthPackageService;
import labsphere.service.SampleService;
import labsphere.service.SessionManager;
import labsphere.service.TestService;
import labsphere.service.EmailService;
import labsphere.dao.PatientDAO;
import labsphere.ui.panels.ProgressCellRenderer;
import labsphere.ui.theme.ThemeManager;
import labsphere.ui.theme.UIHelper;
import labsphere.ui.theme.CardFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PatientMainFrame extends JFrame {
    
    private final TestService testService;
    private final HealthPackageService hpService;
    private final SampleService sampleService;
    private final PatientDAO patientDAO;
    
    private JPanel cardGridPanel;
    private String currentCategory = "All";
    private Runnable refreshSamplesAction;

    public PatientMainFrame() {
        testService = new TestService();
        hpService = new HealthPackageService();
        sampleService = new SampleService();
        patientDAO = new PatientDAO();
        
        setTitle("LabSphere Patient Portal");
        setSize(1200, 850);
        setMinimumSize(new Dimension(1024, 768));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Explore Health Services", createExplorePanel());
        tabbedPane.addTab("My Bookings & Tracking", createMySamplesPanel());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeManager.getCardBackground());
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.getBorderColor()),
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));
        
        boolean isAdminPreview = SessionManager.getCurrentUser() != null && SessionManager.getCurrentUser().isAdmin();
        String greetingName = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getUsername() : "Guest";
        
        JLabel logoLabel = new JLabel("LabSphere");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoLabel.setForeground(ThemeManager.TEAL_PRIMARY);
        
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeader.setOpaque(false);
        
        JLabel welcomeLabel = new JLabel(isAdminPreview ? ("Preview Mode (" + greetingName + ")") : ("Hello, " + greetingName));
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        
        JButton btnToggle = UIHelper.createDarkModeToggle();
        btnToggle.addActionListener(e -> {
            ThemeManager.toggleDarkMode();
            SwingUtilities.updateComponentTreeUI(this);
            btnToggle.setText(ThemeManager.isDarkMode() ? "☀ Light" : "🌙 Dark");
            renderCards(); // Re-render cards with new theme colors
        });

        JButton btnLogout = new JButton(isAdminPreview ? "Exit Preview" : "Logout");
        UIHelper.makeDangerButton(btnLogout);
        btnLogout.addActionListener(e -> {
            if (isAdminPreview) {
                this.dispose();
            } else {
                SessionManager.logout();
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        });
        
        rightHeader.add(welcomeLabel);
        rightHeader.add(btnToggle);
        rightHeader.add(btnLogout);
        
        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        
        // Task 1: Real-time Sync Timer
        Timer syncTimer = new Timer(15000, e -> {
            renderCards();
            if (refreshSamplesAction != null) refreshSamplesAction.run();
        });
        syncTimer.start();
    }
    
    private JPanel createExplorePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);
        UIHelper.addStandardPadding(panel);
        
        // Category Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);
        
        String[] categories = {"All", "Wellness", "Hematology", "Cardiology", "Radiology", "Microbiology", "General Pathology"};
        ButtonGroup group = new ButtonGroup();
        for (String cat : categories) {
            JToggleButton btn = new JToggleButton(cat);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            if (cat.equals("All")) btn.setSelected(true);
            
            btn.addActionListener(e -> {
                currentCategory = cat;
                renderCards();
            });
            group.add(btn);
            filterPanel.add(btn);
        }
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Cards Grid
        cardGridPanel = new JPanel();
        cardGridPanel.setLayout(new GridLayout(0, 3, 30, 30)); // Increased gap to 30px
        cardGridPanel.setOpaque(false);
        cardGridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 40, 10)); // Added bottom margin
        
        JScrollPane scrollPane = new JScrollPane(cardGridPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Task 2: Responsive Reflow
        scrollPane.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int width = scrollPane.getViewport().getWidth();
                int columns = Math.max(1, width / 380); // Adjusted for 340px cards + 40px gap
                if (cardGridPanel.getLayout() instanceof GridLayout) {
                    GridLayout gl = (GridLayout) cardGridPanel.getLayout();
                    if (gl.getColumns() != columns) {
                        gl.setColumns(columns);
                        cardGridPanel.revalidate();
                    }
                }
            }
        });
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        SwingUtilities.invokeLater(this::renderCards);
        return panel;
    }
    
    private void renderCards() {
        cardGridPanel.removeAll();
        
        // 1. Render Health Packages First (Recommendation Section)
        List<HealthPackage> packages = hpService.getAllHealthPackages();
        if (!packages.isEmpty() && currentCategory.equals("All")) {
            JLabel pkgTitle = new JLabel("Curated Health Packages");
            pkgTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
            pkgTitle.setForeground(ThemeManager.TEAL_PRIMARY);
            pkgTitle.setPreferredSize(new Dimension(1150, 50));
            cardGridPanel.add(pkgTitle);
            
            for (HealthPackage hp : packages) {
                List<TestCatalog> innerTests = hpService.getTestsForPackage(hp.getId());
                cardGridPanel.add(CardFactory.createPackageCard(hp, innerTests, () -> {
                    for (TestCatalog t : innerTests) bookSample(t.getId());
                    JOptionPane.showMessageDialog(this, "All tests in " + hp.getPackageName() + " have been booked!");
                }));
            }
            
            // Separator spacing
            JLabel spacer = new JLabel("");
            spacer.setPreferredSize(new Dimension(1150, 20));
            cardGridPanel.add(spacer);
        }
        
        // 2. Render Tests
        JLabel testTitle = new JLabel(currentCategory.equals("All") ? "Individual Diagnostic Tests" : currentCategory + " Tests");
        testTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        testTitle.setForeground(ThemeManager.TEAL_PRIMARY);
        testTitle.setPreferredSize(new Dimension(1150, 50));
        cardGridPanel.add(testTitle);
        
        List<TestCatalog> tests = testService.getAllTestCatalogs();
        for (TestCatalog t : tests) {
            if (currentCategory.equals("All") || currentCategory.equalsIgnoreCase(t.getCategory())) {
                cardGridPanel.add(CardFactory.createTestCard(t, 
                    () -> bookSample(t.getId()), 
                    () -> CardFactory.showTestDetailDialog(this, t)
                ));
            }
        }
        
        cardGridPanel.revalidate();
        cardGridPanel.repaint();
    }
    
    private void bookSample(int testId) {
        Integer patientId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getPatientId() : null;
        System.out.println("[DEBUG] bookSample() triggered. TestID: " + testId + ", PatientID from session: " + patientId);
        
        if (patientId == null) {
            JOptionPane.showMessageDialog(this, "Administrators cannot book tests in Preview Mode.", "Preview Mode", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Patient patient = patientDAO.getById(patientId);
        String defaultEmail = patient != null ? patient.getEmail() : "";
        TestCatalog test = testService.getTestCatalog(testId);
        String testName = test != null ? test.getTestName() : "Unknown Test";

        String emailInput = JOptionPane.showInputDialog(this, 
            "A booking confirmation will be sent to your registered email.\n" +
            "Please confirm or update your email address:", defaultEmail);
        if (emailInput == null) return; // User canceled
        
        if (emailInput.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email is required for booking confirmation.", "Missing Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Sample s = new Sample();
        s.setPatientId(patientId);
        s.setTestId(testId);
        s.setStatus("Pending Collection");
        
        try {
            System.out.println("[DEBUG] Saving sample to DB...");
            if (sampleService.addSample(s)) {
                System.out.println("[DEBUG] Sample saved successfully. ID: " + s.getId() + ". Sending email to: " + emailInput);
                EmailService.sendBookingConfirmation(emailInput, patient != null ? patient.getFullName() : "Patient", testName, s.getId());
                
                JTextPane slipPane = new JTextPane();
                slipPane.setContentType("text/html");
                slipPane.setText("<html><body style='font-family:Segoe UI; padding:10px;'>" +
                    "<h2 style='color:#0097A7;'>Booking Confirmed!</h2>" +
                    "<p>Successfully booked: <b>" + testName + "</b></p>" +
                    "<p>Patient ID: <b>" + patientId + "</b></p>" +
                    "<p>A digital receipt has been sent to: <br/><i>" + emailInput + "</i></p>" +
                    "<hr/><p style='font-size:10px; color:gray;'>Our phlebotomist will contact you shortly for home collection.</p>" +
                    "</body></html>");
                slipPane.setEditable(false);
                slipPane.setOpaque(false);
                
                JOptionPane.showMessageDialog(this, slipPane, "Confirmation", JOptionPane.PLAIN_MESSAGE);
                if (refreshSamplesAction != null) refreshSamplesAction.run();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save booking. Please try again or contact support.", "Booking Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            System.err.println("[UI] Exception during booking: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "A system error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createMySamplesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);
        UIHelper.addStandardPadding(panel);
        
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Sample Tracking Board");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton btnRefresh = new JButton("Refresh Tracking");
        UIHelper.makeSecondaryButton(btnRefresh);
        topBar.add(title, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Diagnostic Test", "Booking Status", "Collection Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.getColumnModel().getColumn(2).setCellRenderer(new ProgressCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(ThemeManager.getBorderColor()));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        this.refreshSamplesAction = () -> {
            model.setRowCount(0);
            Integer patientId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getPatientId() : null;
            if (patientId == null) return;
            
            List<Sample> allSamples = sampleService.getAllSamples();
            for (Sample s : allSamples) {
                if (s.getPatientId().equals(patientId)) {
                    TestCatalog t = testService.getTestCatalog(s.getTestId());
                    model.addRow(new Object[]{s.getId(), t != null ? t.getTestName() : "Unknown", s.getStatus(), s.getCollectedDate()});
                }
            }
        };
        
        btnRefresh.addActionListener(e -> refreshSamplesAction.run());
        refreshSamplesAction.run();
        return panel;
    }
}
