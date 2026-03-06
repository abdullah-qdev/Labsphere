package labsphere.ui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ProgressCellRenderer extends DefaultTableCellRenderer {
    
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        
        String status = value != null ? value.toString() : "";
        label.setText(""); // clear standard text
        
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor = Color.LIGHT_GRAY;
                Color fgColor = Color.DARK_GRAY;
                
                if ("Collected".equalsIgnoreCase(status)) {
                    bgColor = new Color(220, 237, 200); // Light Green
                    fgColor = new Color(51, 105, 30);
                } else if ("In Progress".equalsIgnoreCase(status)) {
                    bgColor = new Color(255, 236, 179); // Light Amber
                    fgColor = new Color(255, 111, 0);
                } else if ("Completed".equalsIgnoreCase(status)) {
                    bgColor = new Color(187, 222, 251); // Light Blue
                    fgColor = new Color(13, 71, 161);
                } else if ("Pending Collection".equalsIgnoreCase(status)) {
                    bgColor = new Color(224, 224, 224); // Light Gray
                    fgColor = new Color(66, 66, 66); // Dark Gray
                }
                
                if (isSelected) {
                    bgColor = bgColor.darker();
                }
                
                int width = getWidth() - 10;
                int height = getHeight() - 4;
                
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Double(5, 2, width, height, 15, 15));
                
                g2.setColor(fgColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int textX = 5 + (width - fm.stringWidth(status)) / 2;
                int textY = 2 + ((height - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(status, textX, textY);
                
                g2.dispose();
            }
        };
        
        if (isSelected) {
            panel.setBackground(table.getSelectionBackground());
        } else {
            panel.setBackground(table.getBackground());
        }
        
        return panel;
    }
}
