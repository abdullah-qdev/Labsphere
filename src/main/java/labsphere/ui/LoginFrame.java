package labsphere.ui;

import labsphere.model.User;
import labsphere.service.AuthService;
import labsphere.service.SessionManager;
import labsphere.ui.theme.ThemeManager;
import labsphere.ui.theme.UIHelper;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private AuthService authService;

    public LoginFrame() {
        authService = new AuthService();
        
        setTitle("LabSphere - Login");
        setSize(480, 760); // Further increased for comfortable spacing
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Background and Main Layout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(ThemeManager.getBackground());
        
        // Header / Logo Section
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        
        JLabel logoLabel = new JLabel("🔬", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        logoLabel.setForeground(ThemeManager.TEAL_PRIMARY);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel("LabSphere");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(ThemeManager.TEAL_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Precision Diagnostics. Modern Care.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitleLabel.setForeground(ThemeManager.getSubtextColor());
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(logoLabel);
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        headerPanel.add(Box.createVerticalStrut(30));

        // Tabbed Panel inside a Card
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("Login", createLoginPanel());
        tabbedPane.addTab("Register as Patient", createRegisterPanel());
        
        JPanel card = UIHelper.createCard();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(420, 520)); // Increased for registration fields
        card.add(tabbedPane, BorderLayout.CENTER);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(headerPanel, gbc);
        
        gbc.gridy = 1;
        mainPanel.add(card, gbc);
        
        add(mainPanel);
    }
    
    private JPanel createLoginPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(400, 380));
        card.setMaximumSize(new Dimension(400, 380));
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel tabTitle = new JLabel("Welcome Back");
        tabTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        tabTitle.setForeground(ThemeManager.TEAL_PRIMARY);
        tabTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel tabSub = new JLabel("Please enter your details to sign in");
        tabSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabSub.setForeground(ThemeManager.getSubtextColor());
        tabSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        tabSub.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        
        JTextField txtUsername = new JTextField(20);
        txtUsername.setMaximumSize(new Dimension(320, 45));
        
        JPasswordField txtPassword = new JPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(320, 45));
        
        JButton btnLogin = new JButton("Login");
        UIHelper.makePrimaryButton(btnLogin);
        btnLogin.setMaximumSize(new Dimension(320, 48));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel userWrapper = createInputWrapper("Username", txtUsername);
        userWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        userWrapper.setMaximumSize(new Dimension(320, 70));
        
        JPanel passWrapper = createInputWrapper("Password", txtPassword);
        passWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        passWrapper.setMaximumSize(new Dimension(320, 70));
        
        card.add(tabTitle);
        card.add(tabSub);
        card.add(userWrapper);
        card.add(Box.createVerticalStrut(10));
        card.add(passWrapper);
        card.add(Box.createVerticalStrut(25));
        card.add(btnLogin);
        card.add(Box.createVerticalGlue());
        
        outer.add(card);
        
        btnLogin.addActionListener(e -> {
            String uname = txtUsername.getText().trim();
            String pwd = new String(txtPassword.getPassword());
            
            User user = authService.login(uname, pwd);
            if (user != null) {
                SessionManager.setCurrentUser(user);
                this.dispose();
                
                if (user.isAdmin()) {
                    new AdminMainFrame().setVisible(true);
                } else {
                    new PatientMainFrame().setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        return outer;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        
        JLabel tabTitle = new JLabel("Join LabSphere");
        tabTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        tabTitle.setForeground(ThemeManager.TEAL_PRIMARY);
        tabTitle.setHorizontalAlignment(SwingConstants.CENTER);
        tabTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JPanel gridPanel = new JPanel(new GridBagLayout());
        gridPanel.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.insets = new Insets(5, 5, 5, 5);
        
        JTextField txtRegUsername = new JTextField();
        JTextField txtFullName = new JTextField();
        JPasswordField txtRegPassword = new JPasswordField();
        JTextField txtEmail = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtAge = new JTextField();
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        
        g.gridx = 0; g.gridy = 0; gridPanel.add(createInputWrapper("Username", txtRegUsername), g);
        g.gridx = 1; g.gridy = 0; gridPanel.add(createInputWrapper("Full Name", txtFullName), g);
        
        g.gridx = 0; g.gridy = 1; gridPanel.add(createInputWrapper("Password", txtRegPassword), g);
        g.gridx = 1; g.gridy = 1; gridPanel.add(createInputWrapper("Email Address", txtEmail), g);
        
        g.gridx = 0; g.gridy = 2; gridPanel.add(createInputWrapper("Phone Number", txtPhone), g);
        g.gridx = 1; g.gridy = 2; gridPanel.add(createInputWrapper("Age", txtAge), g);
        
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; 
        gridPanel.add(createInputWrapper("Gender", cbGender), g);
        
        JButton btnRegister = new JButton("Register & Login");
        UIHelper.makePrimaryButton(btnRegister);
        btnRegister.setPreferredSize(new Dimension(280, 48));
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0)); // Reduced top padding
        btnPanel.add(btnRegister);
        
        panel.add(tabTitle, BorderLayout.NORTH);
        panel.add(gridPanel, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        btnRegister.addActionListener(e -> {
            try {
                String uname = txtRegUsername.getText().trim();
                String pwd = new String(txtRegPassword.getPassword());
                String fname = txtFullName.getText().trim();
                int age = Integer.parseInt(txtAge.getText().trim());
                String gender = (String) cbGender.getSelectedItem();
                String phone = txtPhone.getText().trim();
                String email = txtEmail.getText().trim();
                
                if (authService.register(uname, pwd, fname, age, gender, phone, email)) {
                    JOptionPane.showMessageDialog(this, "Registration successful! Logging in...");
                    User user = authService.login(uname, pwd);
                    SessionManager.setCurrentUser(user);
                    this.dispose();
                    new PatientMainFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Registration failed.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        return panel;
    }

    private JPanel createInputWrapper(String label, JComponent input) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(ThemeManager.getSubtextColor());
        lbl.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        wrapper.add(lbl);
        wrapper.add(input);
        return wrapper;
    }
}
