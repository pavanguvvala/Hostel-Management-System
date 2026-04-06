package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panel displaying the hostel notice board with card-like UI per notice.
 */
public class NoticePanel extends JPanel {

    // App theme colors
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(189, 195, 199);

    private NoticeDAO noticeDAO;
    private JPanel noticesContainer;

    public NoticePanel() {
        this.noticeDAO = new NoticeDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("NOTICE BOARD", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

        // Refresh button in header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_DARK);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 12));
        refreshBtn.setBackground(GREEN);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.setPreferredSize(new Dimension(110, 30));
        refreshBtn.addActionListener(e -> loadNotices());

        JPanel refreshWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 5));
        refreshWrapper.setBackground(BG_DARK);
        refreshWrapper.add(refreshBtn);
        headerPanel.add(refreshWrapper, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Notices container — scrollable
        noticesContainer = new JPanel();
        noticesContainer.setLayout(new BoxLayout(noticesContainer, BoxLayout.Y_AXIS));
        noticesContainer.setBackground(BG_DARK);

        JScrollPane scrollPane = new JScrollPane(noticesContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Load notices
        loadNotices();
    }

    private void loadNotices() {
        noticesContainer.removeAll();
        List<Notice> notices = noticeDAO.getAllNotices();

        if (notices.isEmpty()) {
            noticesContainer.add(Box.createVerticalStrut(40));
            JLabel emptyLabel = new JLabel("No notices available.", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            emptyLabel.setForeground(TEXT_MUTED);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            noticesContainer.add(emptyLabel);
        } else {
            noticesContainer.add(Box.createVerticalStrut(5));
            for (int i = 0; i < notices.size(); i++) {
                noticesContainer.add(buildNoticeCard(notices.get(i), i + 1));
                noticesContainer.add(Box.createVerticalStrut(12));
            }
        }

        noticesContainer.revalidate();
        noticesContainer.repaint();
    }

    /**
     * Build a styled card for a single notice.
     */
    private JPanel buildNoticeCard(Notice notice, int index) {
        // Alternate accent colors for visual variety
        Color[] accents = {
                new Color(46, 204, 113), // green
                new Color(52, 152, 219), // blue
                new Color(155, 89, 182) // purple
        };
        Color accent = accents[(index - 1) % accents.length];

        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_INNER);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Top row: title only
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(BG_INNER);

        JLabel titleLbl = new JLabel("\u25CF  " + notice.getTitle());
        titleLbl.setFont(new Font("Arial", Font.BOLD, 15));
        titleLbl.setForeground(accent);
        topRow.add(titleLbl, BorderLayout.WEST);

        card.add(topRow, BorderLayout.NORTH);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(accent.darker());

        // Content
        JTextArea contentArea = new JTextArea(notice.getContent());
        contentArea.setFont(new Font("Arial", Font.PLAIN, 13));
        contentArea.setForeground(TEXT_WHITE);
        contentArea.setBackground(BG_INNER);
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        contentArea.setFocusable(false);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        centerPanel.setBackground(BG_INNER);
        centerPanel.add(sep, BorderLayout.NORTH);
        centerPanel.add(contentArea, BorderLayout.CENTER);

        card.add(centerPanel, BorderLayout.CENTER);

        // Bottom row: styled date/time badge
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setBackground(BG_INNER);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel dateBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        dateBadge.setBackground(new Color(30, 44, 58));
        dateBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent.darker(), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));

        JLabel calIcon = new JLabel("\u25CF");
        calIcon.setFont(new Font("Arial", Font.PLAIN, 13));
        dateBadge.add(calIcon);

        JLabel postedLabel = new JLabel("Posted:");
        postedLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        postedLabel.setForeground(TEXT_MUTED);
        dateBadge.add(postedLabel);

        JLabel dateLbl = new JLabel(notice.getPostedOn());
        dateLbl.setFont(new Font("Arial", Font.BOLD, 12));
        dateLbl.setForeground(YELLOW);
        dateBadge.add(dateLbl);

        bottomRow.add(dateBadge);
        card.add(bottomRow, BorderLayout.SOUTH);

        return card;
    }
}
