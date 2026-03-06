package labsphere.ui.theme;

import labsphere.model.HealthPackage;
import labsphere.model.TestCatalog;
import labsphere.ui.theme.ThemeManager;
import labsphere.ui.theme.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Factory class for creating modern card-based UI components.
 */
public class CardFactory {

    /**
     * Creates a modern test card with image placeholder, name, category, price, and action buttons.
     */
    public static JPanel createTestCard(TestCatalog test, Runnable onBook, Runnable onViewDetails) {
        JPanel card = UIHelper.createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(320, 360)); // Standard modern card size

        // Image Header
        JPanel imageWrapper = new JPanel(new BorderLayout());
        imageWrapper.setOpaque(false);
        imageWrapper.setPreferredSize(new Dimension(320, 160));
        
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        if (test.getImageUrl() != null && !test.getImageUrl().isEmpty()) {
            try {
                // In a real app, use a proper image loader with caching. 
                // For now, we scale it.
                ImageIcon icon = new ImageIcon(new java.net.URL(test.getImageUrl()));
                Image img = icon.getImage().getScaledInstance(320, 160, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(img));
            } catch (Exception e) {
                imageLabel.setText("📷 " + test.getTestName());
            }
        }
        imageWrapper.add(imageLabel, BorderLayout.CENTER);

        // Content Section
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(0, 5));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 12, 15));

        // Top: Badge & Name
        JPanel topContent = new JPanel();
        topContent.setLayout(new BoxLayout(topContent, BoxLayout.Y_AXIS));
        topContent.setOpaque(false);

        JLabel categoryBadge = UIHelper.createCategoryPill(test.getCategory());
        categoryBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel nameLabel = new JLabel(test.getTestName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        nameLabel.setForeground(ThemeManager.getTextColor());
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topContent.add(categoryBadge);
        topContent.add(Box.createVerticalStrut(6));
        topContent.add(nameLabel);

        // Middle: Description (Truncated)
        String desc = test.getDescription() != null ? test.getDescription() : "Essential diagnostic health check.";
        if (desc.length() > 80) desc = desc.substring(0, 77) + "...";
        JLabel descLabel = new JLabel("<html><body style='width:240px'>" + desc + "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(ThemeManager.getSubtextColor());
        
        // Bottom: Price & Buttons
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        JLabel priceLabel = new JLabel("$" + (test.getPrice() != null ? String.format("%.2f", test.getPrice()) : "0.00"));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        priceLabel.setForeground(ThemeManager.TEAL_PRIMARY);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnBar.setOpaque(false);

        JButton btnInfo = new JButton("Details");
        btnInfo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnInfo.setContentAreaFilled(false);
        btnInfo.setForeground(ThemeManager.TEAL_PRIMARY);
        btnInfo.setFocusPainted(false);
        btnInfo.setBorder(BorderFactory.createEmptyBorder());
        if (onViewDetails != null) btnInfo.addActionListener(e -> onViewDetails.run());

        JButton btnBookNow = new JButton("Book Now");
        UIHelper.makePrimaryButton(btnBookNow);
        btnBookNow.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBookNow.setMargin(new Insets(6, 15, 6, 15));
        if (onBook != null) btnBookNow.addActionListener(e -> onBook.run());

        btnBar.add(btnInfo);
        btnBar.add(btnBookNow);

        footerPanel.add(priceLabel, BorderLayout.WEST);
        footerPanel.add(btnBar, BorderLayout.EAST);

        contentPanel.add(topContent, BorderLayout.NORTH);
        contentPanel.add(descLabel, BorderLayout.CENTER);
        contentPanel.add(footerPanel, BorderLayout.SOUTH);

        card.add(imageWrapper, BorderLayout.NORTH);
        card.add(contentPanel, BorderLayout.CENTER);

        UIHelper.addCardHover(card);
        return card;
    }

    /**
     * Creates a package card showing included tests.
     */
    public static JPanel createPackageCard(HealthPackage hp, List<TestCatalog> tests, Runnable onBook) {
        JPanel card = UIHelper.createCard();
        card.setLayout(new BorderLayout(0, 15));
        card.setPreferredSize(new Dimension(340, 360));

        // Header
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(ThemeManager.TEAL_PRIMARY);
        head.setPreferredSize(new Dimension(340, 70));
        head.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        
        JLabel name = new JLabel(hp.getPackageName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(Color.WHITE);
        head.add(name, BorderLayout.CENTER);

        // Body
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel incl = new JLabel("Package Includes:");
        incl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        incl.setForeground(ThemeManager.getSubtextColor());
        body.add(incl);
        body.add(Box.createVerticalStrut(8));

        if (tests != null) {
            for (TestCatalog t : tests) {
                JLabel l = new JLabel(" • " + t.getTestName());
                l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                l.setForeground(ThemeManager.getTextColor());
                body.add(l);
                body.add(Box.createVerticalStrut(4));
            }
        }

        // Price & Footer
        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        JLabel price = new JLabel("$" + (hp.getPrice() != null ? String.format("%.2f", hp.getPrice()) : "0.00"));
        price.setFont(new Font("Segoe UI", Font.BOLD, 22));
        price.setForeground(ThemeManager.TEAL_PRIMARY);

        JButton btn = new JButton("Book Now");
        UIHelper.makePrimaryButton(btn);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setMargin(new Insets(8, 20, 8, 20));
        if (onBook != null) btn.addActionListener(e -> onBook.run());

        foot.add(price, BorderLayout.WEST);
        foot.add(btn, BorderLayout.EAST);

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        UIHelper.addCardHover(card);
        return card;
    }

    /**
     * Shows a detailed test info dialog.
     */
    public static void showTestDetailDialog(JFrame parent, TestCatalog test) {
        JPanel detailPanel = new JPanel(new BorderLayout(15, 15));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        detailPanel.setBackground(ThemeManager.getCardBackground());

        // Left: Info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        addDetailRow(infoPanel, "Test Name", test.getTestName());
        addDetailRow(infoPanel, "Test Code", test.getTestCode());
        addDetailRow(infoPanel, "Category", test.getCategory() != null ? test.getCategory() : "General");
        addDetailRow(infoPanel, "Unit", test.getUnit() != null ? test.getUnit() : "N/A");
        addDetailRow(infoPanel, "Normal Range", 
            (test.getMinRange() != null ? test.getMinRange() : "N/A") + " - " + 
            (test.getMaxRange() != null ? test.getMaxRange() : "N/A"));
        addDetailRow(infoPanel, "Price", "₹" + (test.getPrice() != null ? String.format("%.0f", test.getPrice()) : "N/A"));
        
        infoPanel.add(Box.createVerticalStrut(10));
        
        JLabel descTitle = new JLabel("Description");
        descTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        descTitle.setForeground(ThemeManager.getSubtextColor());
        descTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(descTitle);
        
        JLabel descLabel = new JLabel("<html><body style='width:350px'>" + 
            (test.getDescription() != null ? test.getDescription() : "Standard diagnostic laboratory test. Consult your physician for preparation instructions.") + 
            "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(ThemeManager.getTextColor());
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(descLabel);

        detailPanel.add(infoPanel, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(parent, detailPanel, test.getTestName() + " — Details", JOptionPane.PLAIN_MESSAGE);
    }

    private static void addDetailRow(JPanel panel, String label, String value) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));

        JLabel lbl = new JLabel(label + ": ");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(ThemeManager.getSubtextColor());

        JLabel val = new JLabel(value != null ? value : "N/A");
        val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        val.setForeground(ThemeManager.getTextColor());

        row.add(lbl);
        row.add(val);
        panel.add(row);
    }

    private static String getIconForCategory(String category) {
        if (category == null) return "🔬";
        switch (category.toLowerCase()) {
            case "hematology": return "🩸";
            case "cardiology": return "❤";
            case "microbiology": return "🦠";
            case "radiology": return "📡";
            case "wellness": return "🌿";
            default: return "🔬";
        }
    }
}
