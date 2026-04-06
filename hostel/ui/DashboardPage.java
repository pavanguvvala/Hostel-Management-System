package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Student Dashboard with sidebar navigation and CardLayout content area.
 * Supports multiple modules — currently: Home (hostel details) and Profile.
 */
public class DashboardPage extends JFrame {

    // App theme colors
    private static final Color BG_OUTER = new Color(44, 62, 80);
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_SIDEBAR = new Color(30, 44, 58);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(189, 195, 199);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeNavBtn;

    public DashboardPage(Student student) {
        setTitle("Hostel Management System - Dashboard");
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new BorderLayout());
        outerWrapper.setBackground(BG_OUTER);

        // Main card — wider to fit sidebar + content
        JPanel mainCard = new JPanel(new BorderLayout(0, 0));
        mainCard.setBackground(BG_DARK);
        mainCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 2),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        // ===== SIDEBAR (left) =====
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, GREEN));

        // Sidebar header
        JLabel sidebarTitle = new JLabel("MENU", SwingConstants.CENTER);
        sidebarTitle.setFont(new Font("Arial", Font.BOLD, 16));
        sidebarTitle.setForeground(GREEN);
        sidebarTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarTitle.setBorder(BorderFactory.createEmptyBorder(18, 0, 12, 0));
        sidebar.add(sidebarTitle);

        JSeparator sidebarSep = new JSeparator();
        sidebarSep.setForeground(GREEN);
        sidebarSep.setMaximumSize(new Dimension(180, 2));
        sidebarSep.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(sidebarSep);
        sidebar.add(Box.createVerticalStrut(15));

        // Navigation buttons
        JButton dashboardBtn = createNavButton("\u25A0  Dashboard");
        JButton profileBtn = createNavButton("\u25A0  Profile");
        JButton messMenuBtn = createNavButton("\u25A0  Mess Menu");
        JButton leaveBtn = createNavButton("\u25A0  Leave Request");
        JButton complaintsBtn = createNavButton("\u25A0  Complaints");
        JButton noticeBoardBtn = createNavButton("\u25A0  Notices");
        JButton feesBtn = createNavButton("\u25A0  Fees");
        JButton emergencyBtn = createNavButton("\u25A0  Emergency");
        JButton entryLogBtn = createNavButton("\u25A0  Entry Log");
        JButton logoutBtn = createNavButton("\u25A0  Logout");
        logoutBtn.setBackground(RED.darker().darker());

        sidebar.add(dashboardBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(profileBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(messMenuBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(leaveBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(complaintsBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(noticeBoardBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(feesBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(emergencyBtn);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(entryLogBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(12));

        mainCard.add(sidebar, BorderLayout.WEST);

        // ===== CONTENT AREA (right, CardLayout) =====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_DARK);

        // --- HOME CARD: existing hostel details ---
        JPanel homePanel = buildHomePanel(student);
        contentPanel.add(homePanel, "home");

        // --- PROFILE CARD ---
        ProfilePanel profilePanel = new ProfilePanel(student);
        contentPanel.add(profilePanel, "profile");

        // --- MESS MENU CARD ---
        MessMenuPanel messMenuPanel = new MessMenuPanel();
        contentPanel.add(messMenuPanel, "messmenu");

        // --- LEAVE REQUEST CARD ---
        LeavePanel leavePanel = new LeavePanel(student);
        contentPanel.add(leavePanel, "leave");

        // --- COMPLAINTS CARD ---
        ComplaintPanel complaintPanel = new ComplaintPanel(student);
        contentPanel.add(complaintPanel, "complaints");

        // --- NOTICE BOARD CARD ---
        NoticePanel noticePanel = new NoticePanel();
        contentPanel.add(noticePanel, "notices");

        // --- FEES CARD ---
        FeePanel feePanel = new FeePanel(student);
        contentPanel.add(feePanel, "fees");

        // --- EMERGENCY CARD ---
        EmergencyPanel emergencyPanel = new EmergencyPanel();
        contentPanel.add(emergencyPanel, "emergency");

        // --- ENTRY LOG CARD ---
        EntryLogPanel entryLogPanel = new EntryLogPanel(student);
        contentPanel.add(entryLogPanel, "entrylog");

        mainCard.add(contentPanel, BorderLayout.CENTER);
        outerWrapper.add(mainCard);
        add(outerWrapper);

        // ===== Navigation Listeners =====
        setActiveNavButton(dashboardBtn);

        dashboardBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "home");
            setActiveNavButton(dashboardBtn);
        });

        profileBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "profile");
            setActiveNavButton(profileBtn);
        });

        messMenuBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "messmenu");
            setActiveNavButton(messMenuBtn);
        });

        leaveBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "leave");
            setActiveNavButton(leaveBtn);
        });

        complaintsBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "complaints");
            setActiveNavButton(complaintsBtn);
        });

        noticeBoardBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "notices");
            setActiveNavButton(noticeBoardBtn);
        });

        feesBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "fees");
            setActiveNavButton(feesBtn);
        });

        emergencyBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "emergency");
            setActiveNavButton(emergencyBtn);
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

    /**
     * Build the Home panel — 6-section student dashboard.
     */
    private JPanel buildHomePanel(Student student) {
        JPanel homePanel = new JPanel(new BorderLayout());
        homePanel.setBackground(BG_DARK);
        homePanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Header
        JLabel titleLabel = new JLabel("STUDENT DASHBOARD", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 3, 0));

        JLabel welcomeLabel = new JLabel("Welcome, " + student.getName() + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        welcomeLabel.setForeground(YELLOW);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);
        headerPanel.add(welcomeLabel);
        homePanel.add(headerPanel, BorderLayout.NORTH);

        // Scrollable content with 3 rows
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_DARK);

        // === ROW 1: Hostel Details ===
        content.add(buildHostelDetailsCard(student));
        content.add(Box.createVerticalStrut(12));

        // === ROW 2: Leave | Complaint | Fee (3 columns) ===
        JPanel midRow = new JPanel(new GridLayout(1, 3, 12, 0));
        midRow.setBackground(BG_DARK);
        midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        midRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        midRow.add(buildLeaveCard(student));
        midRow.add(buildComplaintCard(student));
        midRow.add(buildFeeCard(student));
        content.add(midRow);
        content.add(Box.createVerticalStrut(12));

        // === ROW 3: Notices | Mess Menu (2 columns) ===
        JPanel botRow = new JPanel(new GridLayout(1, 2, 12, 0));
        botRow.setBackground(BG_DARK);
        botRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        botRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        botRow.add(buildNoticesCard());
        botRow.add(buildMessMenuCard());
        content.add(botRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        homePanel.add(scroll, BorderLayout.CENTER);

        return homePanel;
    }

    // ---- Dashboard Section Builders ----

    private JPanel buildHostelDetailsCard(Student student) {
        JPanel card = createSectionCard("\u25A0  Hostel Details", GREEN);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(BG_INNER);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;

        addDetailRow(grid, gbc, "Roll No:", student.getRollNo(), 0, 0);
        addDetailRow(grid, gbc, "Name:", student.getName(), 2, 0);

        addDetailRow(grid, gbc, "Room No:", String.valueOf(student.getRoomNo()), 0, 1);
        addDetailRow(grid, gbc, "Room Type:", student.getRoomType(), 2, 1);

        addDetailRow(grid, gbc, "Sharing:", student.getShareType(), 0, 2);
        addDetailRow(grid, gbc, "Floor No:", String.valueOf(student.getFloorNo()), 2, 2);

        addDetailRow(grid, gbc, "Booked On:", student.getBookingDate(), 0, 3);

        // Push everything to top-left
        gbc.gridx = 4;
        gbc.weightx = 1.0;
        grid.add(Box.createHorizontalGlue(), gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_INNER);
        wrapper.add(grid, BorderLayout.WEST);

        card.add(wrapper, BorderLayout.CENTER);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        return card;
    }

    private JPanel buildLeaveCard(Student student) {
        JPanel card = createSectionCard("\u25A0  Leave Status", new Color(52, 152, 219));
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        try {
            LeaveDAO leaveDAO = new LeaveDAO();
            List<LeaveRequest> leaves = leaveDAO.getLeaveHistory(student.getRollNo());
            if (!leaves.isEmpty()) {
                LeaveRequest lr = leaves.get(0);
                body.add(createInfoLine("From:", lr.getFromDate()));
                body.add(Box.createVerticalStrut(4));
                body.add(createInfoLine("To:", lr.getToDate()));
                body.add(Box.createVerticalStrut(4));
                body.add(createInfoLine("Reason:", lr.getReason()));
                body.add(Box.createVerticalStrut(6));
                body.add(buildStatusLabel(lr.getStatus()));
            } else {
                body.add(createEmptyMessage("No leave requests submitted."));
            }
        } catch (Exception e) {
            body.add(createEmptyMessage("Unable to load leave data."));
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildComplaintCard(Student student) {
        JPanel card = createSectionCard("\u25A0  Complaint Status", new Color(155, 89, 182));
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        try {
            ComplaintDAO complaintDAO = new ComplaintDAO();
            List<Complaint> complaints = complaintDAO.getComplaintsByStudent(student.getRollNo());
            if (!complaints.isEmpty()) {
                Complaint c = complaints.get(0);
                body.add(createInfoLine("Type:", c.getType()));
                body.add(Box.createVerticalStrut(4));
                String desc = c.getDescription().length() > 40
                        ? c.getDescription().substring(0, 40) + "..."
                        : c.getDescription();
                body.add(createInfoLine("Info:", desc));
                body.add(Box.createVerticalStrut(4));
                body.add(createInfoLine("Date:", c.getSubmittedOn()));
                body.add(Box.createVerticalStrut(6));
                body.add(buildStatusLabel(c.getStatus()));
            } else {
                body.add(createEmptyMessage("No complaints raised."));
            }
        } catch (Exception e) {
            body.add(createEmptyMessage("Unable to load complaint data."));
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFeeCard(Student student) {
        JPanel card = createSectionCard("\u25A0  Fee Status", new Color(243, 156, 18));
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        try {
            FeeDAO feeDAO = new FeeDAO();
            int totalFee = DataStore.getPrice(student.getRoomType(), student.getShareType());
            int paid = feeDAO.getTotalPaid(student.getRollNo());
            int due = feeDAO.getTotalDue(student.getRollNo());
            String status = feeDAO.getOverallStatus(student.getRollNo());

            body.add(createInfoLine("Total Fee:", "\u20B9 " + String.format("%,d", totalFee)));
            body.add(Box.createVerticalStrut(4));
            body.add(createInfoLine("Paid:", "\u20B9 " + String.format("%,d", paid), GREEN));
            body.add(Box.createVerticalStrut(4));
            body.add(createInfoLine("Due:", "\u20B9 " + String.format("%,d", due), due > 0 ? RED : GREEN));
            body.add(Box.createVerticalStrut(6));
            body.add(buildStatusLabel(status));
        } catch (Exception e) {
            body.add(createEmptyMessage("Unable to load fee data."));
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildNoticesCard() {
        JPanel card = createSectionCard("\u25A0  Latest Notices", new Color(46, 204, 113));
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        try {
            NoticeDAO noticeDAO = new NoticeDAO();
            List<Notice> notices = noticeDAO.getAllNotices();
            int count = Math.min(notices.size(), 3);
            if (count > 0) {
                for (int i = 0; i < count; i++) {
                    Notice n = notices.get(i);
                    JPanel noticeItem = new JPanel(new BorderLayout(8, 0));
                    noticeItem.setBackground(BG_INNER);
                    noticeItem.setAlignmentX(Component.LEFT_ALIGNMENT);
                    noticeItem.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

                    JLabel bullet = new JLabel("\u25CF");
                    bullet.setForeground(GREEN);
                    bullet.setFont(new Font("Arial", Font.PLAIN, 10));
                    bullet.setVerticalAlignment(SwingConstants.TOP);
                    noticeItem.add(bullet, BorderLayout.WEST);

                    String titleText = n.getTitle();
                    String preview = n.getContent().length() > 60
                            ? n.getContent().substring(0, 60) + "..."
                            : n.getContent();
                    JLabel noticeText = new JLabel("<html><b>" + titleText
                            + "</b><br><span style='color:#bdc3c7;font-size:10px;'>" + preview
                            + "</span><br><span style='color:#f1c40f;font-size:9px;'>" + n.getPostedOn()
                            + "</span></html>");
                    noticeText.setForeground(TEXT_WHITE);
                    noticeText.setFont(new Font("Arial", Font.PLAIN, 12));
                    noticeItem.add(noticeText, BorderLayout.CENTER);

                    body.add(noticeItem);
                    if (i < count - 1) {
                        JSeparator sep = new JSeparator();
                        sep.setForeground(new Color(60, 80, 100));
                        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                        body.add(sep);
                    }
                }
            } else {
                body.add(createEmptyMessage("No notices available."));
            }
        } catch (Exception e) {
            body.add(createEmptyMessage("Unable to load notices."));
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMessMenuCard() {
        JPanel card = createSectionCard("\u25A0  Today's Mess Menu", new Color(52, 152, 219));
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Same menu data as MessMenuPanel
        String[][] weeklyMenu = {
                { "Idli, Sambar, Chutney, Tea", "Rice, Dal, Aloo Gobi, Roti, Curd",
                        "Samosa, Tea", "Chapati, Paneer Butter Masala, Rice, Dal Fry" },
                { "Poha, Boiled Eggs, Juice", "Rice, Rajma, Mixed Veg, Roti, Salad",
                        "Bread Pakora, Coffee", "Chapati, Chole, Jeera Rice, Raita" },
                { "Paratha, Curd, Butter, Tea", "Rice, Sambar, Bhindi Fry, Roti, Buttermilk",
                        "Vada Pav, Tea", "Chapati, Egg Curry / Mushroom, Rice, Dal Tadka" },
                { "Upma, Coconut Chutney, Banana, Tea", "Rice, Dal Makhani, Cabbage Sabzi, Roti, Pickle",
                        "Biscuits, Milk", "Chapati, Chicken Curry / Soya Chunks, Rice, Salad" },
                { "Bread Toast, Omelette / Jam, Juice", "Rice, Kadhi Pakora, Tawa Sabzi, Roti, Curd",
                        "Pav Bhaji, Lemonade", "Chapati, Fish Fry / Palak Paneer, Fried Rice, Dal" },
                { "Dosa, Sambar, Chutney, Coffee", "Veg Biryani / Chicken Biryani, Raita, Salad",
                        "Sandwich, Cold Coffee", "Chapati, Mix Veg, Dal Fry, Rice, Ice Cream" },
                { "Chole Bhature, Lassi", "Special Thali \u2014 Paneer / Non-Veg, Rice, Roti, Sweet, Salad",
                        "Pasta, Juice", "Chapati, Butter Chicken / Dal Palak, Jeera Rice, Gulab Jamun" }
        };

        int todayIdx = LocalDate.now().getDayOfWeek().getValue() - 1;
        String[] todayMenu = weeklyMenu[todayIdx];
        String[] mealNames = { "\u25A0 Breakfast", "\u25A0 Lunch", "\u25A0 Snacks", "\u25A0 Dinner" };
        Color[] mealColors = {
                new Color(243, 156, 18), new Color(39, 174, 96),
                new Color(155, 89, 182), new Color(52, 152, 219)
        };

        for (int i = 0; i < 4; i++) {
            JPanel mealRow = new JPanel(new BorderLayout(8, 0));
            mealRow.setBackground(BG_INNER);
            mealRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            mealRow.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

            JLabel mealLabel = new JLabel(mealNames[i]);
            mealLabel.setFont(new Font("Arial", Font.BOLD, 12));
            mealLabel.setForeground(mealColors[i]);
            mealLabel.setPreferredSize(new Dimension(100, 20));
            mealRow.add(mealLabel, BorderLayout.WEST);

            JLabel foodLabel = new JLabel(todayMenu[i]);
            foodLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            foodLabel.setForeground(TEXT_MUTED);
            mealRow.add(foodLabel, BorderLayout.CENTER);

            body.add(mealRow);
            if (i < 3) {
                JSeparator sep = new JSeparator();
                sep.setForeground(new Color(60, 80, 100));
                sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                body.add(sep);
            }
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // ---- Dashboard Helper Methods ----

    private JPanel createSectionCard(String title, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_INNER);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel header = new JLabel(title);
        header.setFont(new Font("Arial", Font.BOLD, 15));
        header.setForeground(accentColor);
        card.add(header, BorderLayout.NORTH);

        return card;
    }

    private void addDetailRow(JPanel grid, GridBagConstraints gbc, String label, String value, int x, int y) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel val = new JLabel(value != null ? value : "—");
        val.setForeground(TEXT_WHITE);
        val.setFont(new Font("Arial", Font.BOLD, 14));

        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        gbc.insets = new Insets(8, 0, 8, 12);
        grid.add(lbl, gbc);

        gbc.gridx = x + 1;
        gbc.insets = new Insets(8, 0, 8, 40);
        grid.add(val, gbc);
    }

    private JPanel createInfoLine(String label, String value) {
        return createInfoLine(label, value, TEXT_WHITE);
    }

    private JPanel createInfoLine(String label, String value, Color valueColor) {
        JPanel line = new JPanel(new BorderLayout(8, 0));
        line.setBackground(BG_INNER);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JLabel lbl = new JLabel(label);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        line.add(lbl, BorderLayout.WEST);

        JLabel val = new JLabel(value != null ? value : "—");
        val.setForeground(valueColor);
        val.setFont(new Font("Arial", Font.BOLD, 13));
        line.add(val, BorderLayout.CENTER);

        return line;
    }

    private JLabel buildStatusLabel(String status) {
        Color statusColor;
        switch (status != null ? status : "") {
            case "APPROVED":
            case "PAID":
            case "RESOLVED":
                statusColor = GREEN;
                break;
            case "PENDING":
            case "PARTIAL":
            case "IN_PROGRESS":
            case "SUBMITTED":
                statusColor = YELLOW;
                break;
            case "REJECTED":
            case "DUE":
                statusColor = RED;
                break;
            default:
                statusColor = TEXT_MUTED;
                break;
        }
        JLabel lbl = new JLabel("\u25CF  " + status);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(statusColor);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel createEmptyMessage(String msg) {
        JLabel lbl = new JLabel(msg);
        lbl.setFont(new Font("Arial", Font.ITALIC, 13));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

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
        // Reset previous
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(BG_SIDEBAR);
            activeNavBtn.setForeground(TEXT_WHITE);
            activeNavBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        }
        // Set new active
        activeNavBtn = btn;
        btn.setBackground(GREEN.darker());
        btn.setForeground(TEXT_WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, GREEN),
                BorderFactory.createEmptyBorder(8, 12, 8, 15)));
    }

    // ---- Sidebar Helpers ----

    /**
     * Access the CardLayout to add more panels from external modules.
     */
    public CardLayout getCardLayout() {
        return cardLayout;
    }

    /**
     * Access the content panel to add more cards from external modules.
     */
    public JPanel getContentPanel() {
        return contentPanel;
    }
}
