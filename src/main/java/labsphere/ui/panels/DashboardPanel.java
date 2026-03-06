package labsphere.ui.panels;

import labsphere.service.AnalyticsService;

import javax.swing.*;
import labsphere.ui.theme.ThemeManager;
import labsphere.ui.theme.UIHelper;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private final AnalyticsService analyticsService;
    private JLabel lblPatients;
    private JLabel lblTests;
    private JLabel lblSamples;
    private JLabel lblCompleted;
    private JLabel lblFlagged;

    public DashboardPanel() {
        analyticsService = new AnalyticsService();
        setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Administrative Overview", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(ThemeManager.TEAL_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 25, 25));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 40, 40));
        
        lblPatients = new JLabel("0");
        lblTests = new JLabel("0");
        lblSamples = new JLabel("0");
        lblCompleted = new JLabel("0");
        lblFlagged = new JLabel("0");

        statsPanel.add(createStatCard("Total Patients", lblPatients, "👥"));
        statsPanel.add(createStatCard("Test Catalog", lblTests, "📋"));
        statsPanel.add(createStatCard("Active Samples", lblSamples, "🧪"));
        statsPanel.add(createStatCard("Completed", lblCompleted, "✅"));
        statsPanel.add(createStatCard("Flagged Results", lblFlagged, "⚠"));
        
        JButton btnRefresh = new JButton("Refresh Data");
        UIHelper.makeSecondaryButton(btnRefresh);
        btnRefresh.addActionListener(e -> refreshData());
        
        JPanel refreshWrapper = new JPanel(new GridBagLayout());
        refreshWrapper.setOpaque(false);
        refreshWrapper.add(btnRefresh);
        statsPanel.add(refreshWrapper);

        add(statsPanel, BorderLayout.CENTER);
        
        refreshData();
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, String icon) {
        JPanel card = UIHelper.createCard();
        card.setLayout(new BorderLayout(10, 5));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(ThemeManager.getSubtextColor());
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(ThemeManager.TEAL_PRIMARY);
        
        card.add(iconLabel, BorderLayout.WEST);
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        card.add(textPanel, BorderLayout.CENTER);
        
        return card;
    }

    public void refreshData() {
        try {
            lblPatients.setText(String.valueOf(analyticsService.getTotalPatients()));
            lblTests.setText(String.valueOf(analyticsService.getTotalTests()));
            lblSamples.setText(String.valueOf(analyticsService.getTotalSamples()));
            lblCompleted.setText(String.valueOf(analyticsService.getCompletedSamples()));
            lblFlagged.setText(String.valueOf(analyticsService.getFlaggedResultsCount()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error refreshing dashboard: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

