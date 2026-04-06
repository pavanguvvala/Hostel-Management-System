package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Warden panel: Post new notices and manage existing ones (view + delete).
 */
public class WardenNoticePanel extends JPanel {

    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(189, 195, 199);

    private NoticeDAO noticeDAO;
    private JTextField titleField;
    private JTextArea contentArea;
    private DefaultTableModel tableModel;
    private List<Notice> currentNotices;

    public WardenNoticePanel() {
        this.noticeDAO = new NoticeDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel panelTitle = new JLabel("NOTICE MANAGEMENT", SwingConstants.CENTER);
        panelTitle.setFont(new Font("Arial", Font.BOLD, 20));
        panelTitle.setForeground(GREEN);
        panelTitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(panelTitle, BorderLayout.NORTH);

        // Main content — vertical split: form on top, table on bottom
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG_DARK);

        // ===== POST FORM =====
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(BG_INNER);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Form header
        JLabel formHeader = new JLabel("Post a New Notice");
        formHeader.setFont(new Font("Arial", Font.BOLD, 15));
        formHeader.setForeground(GREEN);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(formHeader, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(GREEN);
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 10, 8, 10);
        formCard.add(sep, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 10, 6, 10);

        // Title field
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setForeground(TEXT_WHITE);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formCard.add(titleLabel, gbc);

        titleField = new JTextField(25);
        titleField.setFont(new Font("Arial", Font.PLAIN, 14));
        titleField.setPreferredSize(new Dimension(300, 32));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        formCard.add(titleField, gbc);

        // Content area
        JLabel contentLabel = new JLabel("Content:");
        contentLabel.setForeground(TEXT_WHITE);
        contentLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(contentLabel, gbc);

        contentArea = new JTextArea(5, 25);
        contentArea.setFont(new Font("Arial", Font.PLAIN, 13));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(300, 100));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        formCard.add(contentScroll, gbc);

        // Hint
        JLabel hintLabel = new JLabel("Write a clear, detailed notice for all students.");
        hintLabel.setForeground(TEXT_MUTED);
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(2, 10, 6, 10);
        formCard.add(hintLabel, gbc);

        // Buttons
        JPanel formBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        formBtnPanel.setBackground(BG_INNER);

        JButton postBtn = new JButton("POST NOTICE");
        postBtn.setFont(new Font("Arial", Font.BOLD, 13));
        postBtn.setBackground(GREEN);
        postBtn.setForeground(Color.WHITE);
        postBtn.setFocusPainted(false);
        postBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        postBtn.setPreferredSize(new Dimension(150, 36));
        postBtn.addActionListener(e -> handlePost());

        JButton clearBtn = new JButton("CLEAR");
        clearBtn.setFont(new Font("Arial", Font.BOLD, 13));
        clearBtn.setBackground(RED);
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.setPreferredSize(new Dimension(100, 36));
        clearBtn.addActionListener(e -> {
            titleField.setText("");
            contentArea.setText("");
        });

        formBtnPanel.add(postBtn);
        formBtnPanel.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 10, 6, 10);
        formCard.add(formBtnPanel, gbc);

        mainContent.add(formCard);
        mainContent.add(Box.createVerticalStrut(12));

        // ===== EXISTING NOTICES TABLE =====
        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(BG_INNER);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        tableCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tableHeader = new JLabel("Existing Notices");
        tableHeader.setFont(new Font("Arial", Font.BOLD, 15));
        tableHeader.setForeground(GREEN);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        // Table
        String[] columns = { "Title", "Content", "Posted On" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setBackground(BG_INNER);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(new Color(80, 110, 140));
        table.setShowGrid(true);
        table.setFocusable(false);
        table.setSelectionBackground(new Color(60, 80, 105));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_INNER : new Color(42, 60, 78));
                }
                c.setForeground(TEXT_WHITE);
                setHorizontalAlignment(column == 2 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                // Highlight date column
                if (column == 2) {
                    c.setForeground(YELLOW);
                    setFont(new Font("Arial", Font.BOLD, 12));
                }
                return c;
            }
        });

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 140), 1));
        scrollPane.getViewport().setBackground(BG_INNER);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Action buttons
        JPanel actionBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actionBtnPanel.setBackground(BG_INNER);

        JButton deleteBtn = createButton("\u2716  DELETE", RED);
        JButton refreshBtn = createButton("\u21BB  REFRESH", new Color(149, 165, 166));

        deleteBtn.addActionListener(e -> handleDelete(table));
        refreshBtn.addActionListener(e -> loadData());

        actionBtnPanel.add(deleteBtn);
        actionBtnPanel.add(refreshBtn);
        tableCard.add(actionBtnPanel, BorderLayout.SOUTH);

        mainContent.add(tableCard);

        // Wrap everything in a scroll pane
        JScrollPane mainScroll = new JScrollPane(mainContent);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(BG_DARK);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        // Load data
        loadData();
    }

    private void handlePost() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (title.isEmpty()) {
            ThemedDialog.showMessage(this, "Please enter a notice title.", "Validation Error", "warning");
            return;
        }
        if (content.isEmpty()) {
            ThemedDialog.showMessage(this, "Please enter the notice content.", "Validation Error", "warning");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String postedOn = sdf.format(new Date());

        boolean success = noticeDAO.addNotice(title, content, postedOn);
        if (success) {
            ThemedDialog.showMessage(this,
                    "Notice posted successfully!\n\nTitle: " + title,
                    "Notice Posted", "success");
            titleField.setText("");
            contentArea.setText("");
            loadData();
        } else {
            ThemedDialog.showMessage(this, "Failed to post notice. Please try again.",
                    "Error", "error");
        }
    }

    private void handleDelete(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            ThemedDialog.showMessage(this, "Please select a notice to delete.",
                    "No Selection", "warning");
            return;
        }

        String noticeTitle = (String) tableModel.getValueAt(selectedRow, 0);
        boolean confirmed = ThemedDialog.showConfirm(this,
                "Are you sure you want to delete this notice?\n\n\"" + noticeTitle + "\"",
                "Confirm Delete");
        if (!confirmed) {
            return;
        }

        int id = currentNotices.get(selectedRow).getId();
        boolean success = noticeDAO.deleteNotice(id);
        if (success) {
            ThemedDialog.showMessage(this, "Notice deleted successfully!",
                    "Deleted", "success");
            loadData();
        } else {
            ThemedDialog.showMessage(this, "Failed to delete notice.",
                    "Error", "error");
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        currentNotices = noticeDAO.getAllNotices();
        for (Notice n : currentNotices) {
            String contentPreview = n.getContent().length() > 50
                    ? n.getContent().substring(0, 50) + "..."
                    : n.getContent();
            tableModel.addRow(new Object[] {
                    n.getTitle(),
                    contentPreview,
                    n.getPostedOn()
            });
        }
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 36));
        return btn;
    }
}
