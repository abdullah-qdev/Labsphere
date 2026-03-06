package labsphere.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class ThemeManager {

    private static boolean darkMode = false;
    private static final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);

    // Healthcare Palette
    public static final Color TEAL_PRIMARY = new Color(0, 151, 167);       // #0097A7
    public static final Color TEAL_DARK = new Color(0, 121, 138);          // #00798A
    public static final Color TEAL_LIGHT = new Color(77, 182, 194);        // #4DB6C2

    // Light Theme Colors
    public static final Color LIGHT_BG = new Color(248, 250, 251);         // #F8FAFB
    public static final Color LIGHT_CARD = Color.WHITE;
    public static final Color LIGHT_TEXT = new Color(33, 37, 41);           // #212529
    public static final Color LIGHT_SUBTEXT = new Color(108, 117, 125);    // #6C757D
    public static final Color LIGHT_BORDER = new Color(222, 226, 230);     // #DEE2E6

    // Dark Theme Colors
    public static final Color DARK_BG = new Color(22, 22, 34);             // Rich Navy
    public static final Color DARK_CARD = new Color(33, 33, 49);           // Slate Blue
    public static final Color DARK_TEXT = new Color(240, 240, 250);         // Near White
    public static final Color DARK_SUBTEXT = new Color(150, 150, 175);     // Soft Gray
    public static final Color DARK_BORDER = new Color(50, 50, 75);         // Muted Slate

    // Shared
    public static final Color DANGER_RED = new Color(220, 53, 69);
    public static final Color SUCCESS_GREEN = new Color(40, 167, 69);
    public static final Color WARNING_AMBER = new Color(255, 193, 7);

    public static void setup() {
        darkMode = prefs.getBoolean("darkMode", false);
        applyTheme();
    }

    public static void toggleDarkMode() {
        darkMode = !darkMode;
        prefs.putBoolean("darkMode", darkMode);
        applyTheme();
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static Color getBackground() { return darkMode ? DARK_BG : LIGHT_BG; }
    public static Color getCardBackground() { return darkMode ? DARK_CARD : LIGHT_CARD; }
    public static Color getTextColor() { return darkMode ? DARK_TEXT : LIGHT_TEXT; }
    public static Color getSubtextColor() { return darkMode ? DARK_SUBTEXT : LIGHT_SUBTEXT; }
    public static Color getBorderColor() { return darkMode ? DARK_BORDER : LIGHT_BORDER; }
    public static Color getAccent() { return TEAL_PRIMARY; }

    // Kept for backwards compatibility with existing code
    public static final Color PRIMARY_ACCENT = TEAL_PRIMARY;
    public static final Color SECONDARY_ACCENT = TEAL_LIGHT;
    public static final Color BACKGROUND_COLOR = LIGHT_BG;
    public static final Color ABNORMAL_RED_BG = new Color(255, 205, 210);
    public static final Color NORMAL_GREEN_BG = new Color(200, 230, 201);

    private static void applyTheme() {
        try {
            if (darkMode) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Color bg = getBackground();
        Color cardBg = getCardBackground();
        Color text = getTextColor();
        Color border = getBorderColor();

        // General
        UIManager.put("Panel.background", bg);
        UIManager.put("ScrollPane.background", bg);
        UIManager.put("Viewport.background", bg);
        UIManager.put("OptionPane.background", bg);
        UIManager.put("Label.foreground", text);

        // Buttons
        UIManager.put("Button.arc", 20);
        UIManager.put("Button.background", TEAL_PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.hoverBackground", TEAL_DARK);
        UIManager.put("Button.focusWidth", 0);
        UIManager.put("Button.innerFocusWidth", 0);

        // TextFields
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("TextField.background", cardBg);
        UIManager.put("TextField.foreground", text);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.focusColor", TEAL_LIGHT);
        UIManager.put("Component.borderColor", border);

        // Tables
        UIManager.put("Table.background", cardBg);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.alternateRowColor", darkMode ? new Color(38, 38, 55) : new Color(245, 247, 250));
        UIManager.put("Table.selectionBackground", TEAL_LIGHT);
        UIManager.put("Table.selectionForeground", darkMode ? Color.WHITE : Color.DARK_GRAY);
        UIManager.put("Table.gridColor", border);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("TableHeader.background", darkMode ? new Color(40, 40, 58) : new Color(248, 249, 250));
        UIManager.put("TableHeader.foreground", text);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("TableHeader.bottomSeparatorColor", border);

        // TabbedPane
        UIManager.put("TabbedPane.selectedBackground", cardBg);
        UIManager.put("TabbedPane.selectedUnderlineColor", TEAL_PRIMARY);
        UIManager.put("TabbedPane.hoverColor", darkMode ? new Color(50, 50, 70) : new Color(230, 245, 248));
        UIManager.put("TabbedPane.contentAreaColor", bg);
        UIManager.put("TabbedPane.background", bg);

        // ComboBox
        UIManager.put("ComboBox.background", cardBg);
        UIManager.put("ComboBox.foreground", text);

        // Lists
        UIManager.put("List.background", cardBg);
        UIManager.put("List.foreground", text);
        UIManager.put("List.selectionBackground", TEAL_LIGHT);

        // ScrollBar
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", bg);

        // Global font
        Font modernFont = new Font("Segoe UI", Font.PLAIN, 14);
        setUIFont(new javax.swing.plaf.FontUIResource(modernFont));
    }

    private static void setUIFont(javax.swing.plaf.FontUIResource f) {
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                UIManager.put(key, f);
            }
        }
    }
}
