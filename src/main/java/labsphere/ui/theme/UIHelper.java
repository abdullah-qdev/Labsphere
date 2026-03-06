package labsphere.ui.theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class UIHelper {

    public static void makePrimaryButton(JButton button) {
        button.setBackground(ThemeManager.TEAL_PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(8, 20, 8, 20));
        button.setFocusPainted(false);
        addHoverEffect(button, ThemeManager.TEAL_PRIMARY, ThemeManager.TEAL_DARK);
    }

    public static void makeDangerButton(JButton button) {
        button.setBackground(ThemeManager.DANGER_RED);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(8, 20, 8, 20));
        button.setFocusPainted(false);
        addHoverEffect(button, ThemeManager.DANGER_RED, ThemeManager.DANGER_RED.darker());
    }

    public static void makeSecondaryButton(JButton button) {
        button.setBackground(ThemeManager.isDarkMode() ? ThemeManager.DARK_BORDER : new Color(240, 242, 245));
        button.setForeground(ThemeManager.getTextColor());
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(8, 20, 8, 20));
        button.setFocusPainted(false);
    }

    public static void addStandardPadding(JPanel panel) {
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    /**
     * Creates a styled card panel with rounded border, shadow, and padding.
     */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw soft shadow for light theme
                if (!ThemeManager.isDarkMode()) {
                    g2.setColor(new Color(0, 0, 0, 15));
                    g2.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 32, 32));
                }
                
                g2.setColor(ThemeManager.getCardBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 32, 32));
                
                // Fine outline for definition
                g2.setColor(ThemeManager.getBorderColor());
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 32, 32));
                
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(6, 6, 8, 8), // shadow padding
            BorderFactory.createEmptyBorder(20, 20, 20, 20) // inner padding
        ));
        return card;
    }

    /**
     * Adds hover animation (border glow) to a component.
     */
    public static void addCardHover(JComponent card) {
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.TEAL_LIGHT, 2, true),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
                ));
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(4, 4, 6, 6),
                    BorderFactory.createEmptyBorder(16, 16, 16, 16)
                ));
                card.repaint();
            }
        });
    }

    /**
     * Creates a dark mode toggle button.
     */
    public static JButton createDarkModeToggle() {
        JButton btn = new JButton(ThemeManager.isDarkMode() ? "☀ Light" : "🌙 Dark");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(ThemeManager.isDarkMode() ? ThemeManager.DARK_CARD : new Color(235, 235, 240));
        btn.setForeground(ThemeManager.getTextColor());
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(5, 12, 5, 12));
        return btn;
    }

    private static void addHoverEffect(JButton button, Color normal, Color hover) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normal);
            }
        });
    }

    /**
     * Creates a category pill label.
     */
    public static JLabel createCategoryPill(String category) {
        JLabel pill = new JLabel(" " + category + " ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(ThemeManager.TEAL_PRIMARY.getRed(), ThemeManager.TEAL_PRIMARY.getGreen(), ThemeManager.TEAL_PRIMARY.getBlue(), 30));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setOpaque(false);
        pill.setForeground(ThemeManager.TEAL_PRIMARY);
        pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        pill.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return pill;
    }
}
