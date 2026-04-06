package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Warden Dashboard with sidebar navigation and CardLayout content area.
 * Provides warden-specific modules: Leave Requests, Complaints, Notices, Entry
 * Logs.
 */
public class WardenDashboardPage extends JFrame {

    // App theme colors (same as student dashboard)
    private static final Color BG_OUTER = new Color(44, 62, 80);
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_SIDEBAR = new Color(30, 44, 58);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color YELLOW = new Color(241, 196, 15);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeNavBtn;

    public WardenDashboardPage(User warden) {
        setTitle("Hostel Management System - Warden Dashboard");
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new BorderLayout());
        outerWrapper.setBackground(BG_OUTER);

        // Main card
        JPanel mainCard = new JPanel(new BorderLayout(0, 0));
        mainCard.setBackground(BG_DARK);
        mainCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 2),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, GREEN));

        // Sidebar header
        JLabel sidebarTitle = new JLabel("WARDEN", SwingConstants.CENTER);
        sidebarTitle.setFont(new Font("Arial", Font.BOLD, 16));
        sidebarTitle.setForeground(YELLOW);
        sidebarTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarTitle.setBorder(BorderFactory.createEmptyBorder(18, 0, 5, 0));
        sidebar.add(sidebarTitle);

        JLabel wardenName = new JLabel(warden.getName(), SwingConstants.CENTER);
        wardenName.setFont(new Font("Arial", Font.ITALIC, 12));
        wardenName.setForeground(new Color(189, 195, 199));
        wardenName.setAlignmentX(Component.CENTER_ALIGNMENT);
        wardenName.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        sidebar.add(wardenName);

        JSeparator sidebarSep = new JSeparator();
        sidebarSep.setForeground(GREEN);
        sidebarSep.setMaximumSize(new Dimension(180, 2));
        sidebarSep.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(sidebarSep);
        sidebar.add(Box.createVerticalStrut(15));

        // Navigation buttons
        JButton leaveBtn = createNavButton("\u25A0  Leave Requests");
        JButton complaintsBtn = createNavButton("\u25A0  Complaints");
        JButton noticeBtn = createNavButton("\u25A0  Add Notice");
        JButton entryLogBtn = createNavButton("\u25A0  Entry/Exit Logs");
        JButton logoutBtn = createNavButton("\u25A0  Logout");
        logoutBtn.setBackground(RED.darker().darker());

        sidebar.add(leaveBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(complaintsBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(noticeBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(entryLogBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(12));

        mainCard.add(sidebar, BorderLayout.WEST);

        // ===== CONTENT AREA (CardLayout) =====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_DARK);

        WardenLeavePanel wardenLeavePanel = new WardenLeavePanel();
        contentPanel.add(wardenLeavePanel, "leave");

        WardenComplaintPanel wardenComplaintPanel = new WardenComplaintPanel();
        contentPanel.add(wardenComplaintPanel, "complaints");

        WardenNoticePanel wardenNoticePanel = new WardenNoticePanel();
        contentPanel.add(wardenNoticePanel, "notice");

        WardenEntryLogPanel wardenEntryLogPanel = new WardenEntryLogPanel();
        contentPanel.add(wardenEntryLogPanel, "entrylog");

        mainCard.add(contentPanel, BorderLayout.CENTER);
        outerWrapper.add(mainCard);
        add(outerWrapper);

        // ===== Navigation Listeners =====
        setActiveNavButton(leaveBtn);

        leaveBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "leave");
            setActiveNavButton(leaveBtn);
        });

        complaintsBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "complaints");
            setActiveNavButton(complaintsBtn);
        });

        noticeBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "notice");
            setActiveNavButton(noticeBtn);
        });

        entryLogBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "entrylog");
            setActiveNavButton(entryLogBtn);
        });

        logoutBtn.addActionListener(e -> {
            boolean confirmed = ThemedDialog.showConfirm(this,
                    "Are you sure you want to logout?", "Confirm Logout");
            if (confirmed) {
                WindowState.saveFrom(this);
                dispose();
                new LoginPage();
            }
        });

        setVisible(true);
    }

    // ---- Sidebar Helpers (same pattern as student dashboard) ----

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(190, 42));
        btn.setPreferredSize(new Dimension(190, 42));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 0),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        btn.setHorizontalAlignment(SwingConstants.LEFT);

        // Hover effect — remember the button's original background
        final Color originalBg = btn.getBackground();
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(new Color(40, 58, 75));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(originalBg);
                }
            }
        });

        return btn;
    }

    private void setActiveNavButton(JButton btn) {
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(BG_SIDEBAR);
            activeNavBtn.setForeground(TEXT_WHITE);
            activeNavBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        }
        activeNavBtn = btn;
        btn.setBackground(GREEN.darker());
        btn.setForeground(TEXT_WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, GREEN),
                BorderFactory.createEmptyBorder(8, 12, 8, 15)));
    }
}
