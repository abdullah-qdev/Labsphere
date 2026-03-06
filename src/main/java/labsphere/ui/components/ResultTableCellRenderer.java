package labsphere.ui.components;

import labsphere.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Custom table cell renderer for ResultPanel to distinctly flag abnormal results.
 */
public class ResultTableCellRenderer extends DefaultTableCellRenderer {
    
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
                                                       
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        
        // Find the index of the "Abnormal?" column dynamically. 
        // In our ResultPanel, it's the 4th column (index 3). We assume fixed index for simplicity
        // but robustly, we could scan column names.
        int abnormalColIndex = 3; 

        if (table.getModel().getColumnCount() > abnormalColIndex) {
            Object abnormalVal = table.getModel().getValueAt(row, abnormalColIndex);
            
            if (!isSelected) { // only paint row bg if it's not currently selected
                if ("YES".equals(abnormalVal)) {
                    c.setBackground(ThemeManager.ABNORMAL_RED_BG);
                    c.setForeground(Color.BLACK);
                } else if ("NO".equals(abnormalVal)) {
                    c.setBackground(ThemeManager.NORMAL_GREEN_BG);
                    c.setForeground(Color.BLACK);
                } else {
                    // Fall back to FlatLaf default alternate row colors handled by UIManager
                    c.setBackground(UIManager.getColor("Table.background"));
                    c.setForeground(UIManager.getColor("Table.foreground"));
                }
            }
        }
        
        return c;
    }
}
