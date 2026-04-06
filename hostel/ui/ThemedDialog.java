package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;

/**
 * Utility class for themed pop-up dialogs that match the app's dark color
 * scheme with green accents.
 */
public class ThemedDialog {

    // App colors — matching the main application theme
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_OUTER = new Color(44, 62, 80);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color RED = new Color(231, 76, 60);

    /**
     * Show a themed message dialog (replacement for
     * JOptionPane.showMessageDialog).
     * 
     * @param type one of "info", "success", "warning", "error"
     */
    public static void showMessage(Component parent, String message, String title, String type) {
        JDialog dialog = createDialog(parent, title, true);

        // Outermost panel with the app background color
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(BG_OUTER);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Card panel matching the app card style — always green border
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(BG_DARK);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 2),
                BorderFactory.createEmptyBorder(20, 30, 18, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title — centered, accent-colored, with icon
        JLabel titleLabel = new JLabel(getIcon(type) + "  " + title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 17));
        titleLabel.setForeground(getAccentColor(type));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(titleLabel, gbc);

        // Separator line
        JSeparator sep = new JSeparator();
        sep.setForeground(GREEN);
        sep.setBackground(BG_DARK);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(sep, gbc);

        // Message body — wrapped in a centered panel with inner background
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(BG_INNER);
        messagePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 110, 140), 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JLabel msgLabel = new JLabel("<html><div style='text-align:center;'>"
                + escapeHtml(message).replace("\n", "<br>") + "</div></html>");
        msgLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        msgLabel.setForeground(TEXT_WHITE);
        msgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messagePanel.add(msgLabel, BorderLayout.CENTER);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        cardPanel.add(messagePanel, gbc);

        // OK button — styled to match app buttons
        JButton okBtn = createStyledButton("OK", getAccentColor(type));
        okBtn.setPreferredSize(new Dimension(110, 35));
        okBtn.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnPanel.setBackground(BG_DARK);
        btnPanel.add(okBtn);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        cardPanel.add(btnPanel, gbc);

        outerPanel.add(cardPanel);
        dialog.setContentPane(outerPanel);
        dialog.pack();
        // Enforce a good minimum size based on content
        Dimension packed = dialog.getSize();
        dialog.setSize(Math.max(packed.width, 400), Math.max(packed.height, 200));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * Show a themed Yes/No confirmation dialog.
     * 
     * @return true if user clicked Yes, false otherwise
     */
    public static boolean showConfirm(Component parent, String message, String title) {
        final boolean[] result = { false };

        JDialog dialog = createDialog(parent, title, true);

        // Outermost panel with the app background color
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(BG_OUTER);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Card panel — always green border for consistency
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(BG_DARK);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 2),
                BorderFactory.createEmptyBorder(20, 30, 18, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title — centered with icon
        JLabel titleLabel = new JLabel("\u2753  " + title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 17));
        titleLabel.setForeground(YELLOW);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(titleLabel, gbc);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(GREEN);
        sep.setBackground(BG_DARK);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(sep, gbc);

        // Message body
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setBackground(BG_INNER);
        messagePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 110, 140), 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JLabel msgLabel = new JLabel("<html><div style='text-align:center;'>"
                + escapeHtml(message).replace("\n", "<br>") + "</div></html>");
        msgLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        msgLabel.setForeground(TEXT_WHITE);
        msgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messagePanel.add(msgLabel, BorderLayout.CENTER);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        cardPanel.add(messagePanel, gbc);

        // Yes / No buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setBackground(BG_DARK);

        JButton yesBtn = createStyledButton("YES", GREEN);
        yesBtn.setPreferredSize(new Dimension(100, 35));
        yesBtn.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        btnPanel.add(yesBtn);

        JButton noBtn = createStyledButton("NO", RED);
        noBtn.setPreferredSize(new Dimension(100, 35));
        noBtn.addActionListener(e -> {
            result[0] = false;
            dialog.dispose();
        });
        btnPanel.add(noBtn);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        cardPanel.add(btnPanel, gbc);

        outerPanel.add(cardPanel);
        dialog.setContentPane(outerPanel);
        dialog.pack();
        Dimension packed = dialog.getSize();
        dialog.setSize(Math.max(packed.width, 400), Math.max(packed.height, 200));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }

    // ---- Helpers ----

    private static JDialog createDialog(Component parent, String title, boolean modal) {
        Window window = parent instanceof Window ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog;
        if (window instanceof Frame) {
            dialog = new JDialog((Frame) window, title, modal);
        } else if (window instanceof Dialog) {
            dialog = new JDialog((Dialog) window, title, modal);
        } else {
            dialog = new JDialog((Frame) null, title, modal);
        }
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        return dialog;
    }

    private static JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));
        return btn;
    }

    private static Color getAccentColor(String type) {
        if (type == null)
            return GREEN;
        switch (type.toLowerCase()) {
            case "success":
            case "info":
                return GREEN;
            case "warning":
                return YELLOW;
            case "error":
                return RED;
            default:
                return GREEN;
        }
    }

    private static String getIcon(String type) {
        if (type == null)
            return "\u2139\uFE0F";
        switch (type.toLowerCase()) {
            case "success":
                return "\u2705";
            case "info":
                return "\u2139\uFE0F";
            case "warning":
                return "\u26A0\uFE0F";
            case "error":
                return "\u274C";
            default:
                return "\u2139\uFE0F";
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
