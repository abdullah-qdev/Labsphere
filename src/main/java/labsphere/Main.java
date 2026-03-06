package labsphere;

import labsphere.ui.MainDashboard;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Setup the professional healthcare theme globally
        try {
            labsphere.ui.theme.ThemeManager.setup();
        } catch (Exception e) {
            System.err.println("Could not setup FlatLaf Theme: " + e.getMessage());
        }


        // Ensure UI creation is on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new labsphere.ui.LoginFrame().setVisible(true);
        });

    }
}
