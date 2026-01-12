package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.MatteBorder;

/**
 * Helper class for consistent UI styling.
 */
public class UIUtils {

    // Colors
    public static final Color COLOR_PRIMARY = new Color(37, 99, 235); // Royal Blue
    public static final Color COLOR_SECONDARY = new Color(255, 153, 0); // Orange Accent
    public static final Color COLOR_BACKGROUND = Color.WHITE;
    public static final Color COLOR_TEXT_DARK = new Color(51, 51, 51);
    public static final Color COLOR_TEXT_DIM = new Color(102, 102, 102);
    public static final Color COLOR_INTERACTIVE_BG = new Color(245, 245, 245);
    public static final Color COLOR_WHITE = Color.WHITE;

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Styles a primary action button.
     */
    public static void styleButton(JButton btn) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(COLOR_PRIMARY);
        btn.setForeground(COLOR_WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        // Hover Effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(COLOR_PRIMARY.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(COLOR_PRIMARY);
            }
        });
    }
    
    /**
     * Styles a secondary action button (like dashboard cards).
     */
    public static void styleDashboardButton(JButton btn, Color baseColor) {
        btn.setFont(FONT_HEADER); // Larger font for cards
        btn.setBackground(baseColor);
        btn.setForeground(COLOR_WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(baseColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });
    }

    /**
     * Styles a text field with padding and a clean border.
     */
    public static void styleTextField(JTextField txt) {
        txt.setFont(FONT_BODY);
        txt.setForeground(COLOR_TEXT_DARK);
        txt.setBackground(COLOR_WHITE);
        // Bottom border only for clean look
        txt.setBorder(new MatteBorder(0, 0, 2, 0, COLOR_PRIMARY));
        // Add padding
        txt.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            txt.getBorder(), 
            javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    }

    /**
     * Styles a label as a title.
     */
    public static void styleTitle(JLabel lbl) {
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(COLOR_PRIMARY);
    }
    
     /**
     * Styles a label as a normal body text.
     */
    public static void styleLabel(JLabel lbl) {
        lbl.setFont(FONT_BODY);
        lbl.setForeground(COLOR_TEXT_DARK);
    }
}
