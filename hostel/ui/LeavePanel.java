package hostel.ui;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Panel for submitting and viewing leave requests.
 */
public class LeavePanel extends JPanel {

    // App theme colors
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color TEXT_WHITE = Color.WHITE;

    private Student student;
    private LeaveDAO leaveDAO;

    private LeaveDateChooser fromDateChooser;
    private LeaveDateChooser toDateChooser;
    private JTextArea reasonArea;
    private DefaultTableModel tableModel;

    public LeavePanel(Student student) {
        this.student = student;
        this.leaveDAO = new LeaveDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("LEAVE REQUEST", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Split: top = form, bottom = history
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG_DARK);

        // ===== LEAVE REQUEST FORM =====
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(BG_INNER);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Form header
        JLabel formHeader = new JLabel("Apply for Leave");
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
        gbc.insets = new Insets(4, 8, 8, 8);
        formCard.add(sep, gbc);

        // From Date
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 8, 6, 8);

        JLabel fromLabel = new JLabel("From Date:");
        fromLabel.setForeground(TEXT_WHITE);
        fromLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formCard.add(fromLabel, gbc);

        fromDateChooser = new LeaveDateChooser();
        fromDateChooser.setPreferredSize(new Dimension(250, 32));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        formCard.add(fromDateChooser, gbc);

        // To Date
        JLabel toLabel = new JLabel("To Date:");
        toLabel.setForeground(TEXT_WHITE);
        toLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formCard.add(toLabel, gbc);

        toDateChooser = new LeaveDateChooser();
        toDateChooser.setPreferredSize(new Dimension(250, 32));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        formCard.add(toDateChooser, gbc);

        // Reason
        JLabel reasonLabel = new JLabel("Reason:");
        reasonLabel.setForeground(TEXT_WHITE);
        reasonLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(reasonLabel, gbc);

        reasonArea = new JTextArea(4, 20);
        reasonArea.setFont(new Font("Arial", Font.PLAIN, 13));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setPreferredSize(new Dimension(250, 80));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        formCard.add(reasonScroll, gbc);

        // Submit button
        JButton submitBtn = new JButton("SUBMIT REQUEST");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 13));
        submitBtn.setBackground(GREEN);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setPreferredSize(new Dimension(200, 36));
        submitBtn.addActionListener(e -> handleSubmit());

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(12, 8, 6, 8);
        formCard.add(submitBtn, gbc);

        mainContent.add(formCard);
        mainContent.add(Box.createVerticalStrut(15));

        // ===== LEAVE REQUEST HISTORY =====
        JPanel historyCard = new JPanel(new BorderLayout(0, 8));
        historyCard.setBackground(BG_INNER);
        historyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        historyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        historyCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel historyHeader = new JLabel("Your Leave History");
        historyHeader.setFont(new Font("Arial", Font.BOLD, 15));
        historyHeader.setForeground(GREEN);
        historyCard.add(historyHeader, BorderLayout.NORTH);

        // Table
        String[] columns = { "From", "To", "Reason", "Status", "Applied On" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 12));
        historyTable.setRowHeight(30);
        historyTable.setBackground(BG_INNER);
        historyTable.setForeground(TEXT_WHITE);
        historyTable.setGridColor(new Color(80, 110, 140));
        historyTable.setShowGrid(true);
        historyTable.setFocusable(false);
        historyTable.setSelectionBackground(new Color(60, 80, 105));

        // Header styling
        JTableHeader header = historyTable.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));

        // Cell renderer with status color-coding
        historyTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? BG_INNER : new Color(42, 60, 78));
                c.setForeground(TEXT_WHITE);
                setHorizontalAlignment(column == 3 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                // Color-code status
                if (column == 3 && value != null) {
                    String status = value.toString();
                    switch (status) {
                        case "PENDING":
                            c.setForeground(YELLOW);
                            break;
                        case "APPROVED":
                            c.setForeground(GREEN);
                            break;
                        case "REJECTED":
                            c.setForeground(RED);
                            break;
                    }
                    setFont(new Font("Arial", Font.BOLD, 12));
                }
                return c;
            }
        });

        // Column widths
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(110);

        JScrollPane tableScroll = new JScrollPane(historyTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 140), 1));
        tableScroll.getViewport().setBackground(BG_INNER);
        historyCard.add(tableScroll, BorderLayout.CENTER);

        mainContent.add(historyCard);

        // Wrap in scroll pane
        JScrollPane mainScroll = new JScrollPane(mainContent);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(BG_DARK);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        // Load existing leave requests
        refreshHistory();
    }

    private void handleSubmit() {
        // Validate from date
        if (!fromDateChooser.isDateSelected()) {
            ThemedDialog.showMessage(this, "Please select a From Date.", "Validation Error", "warning");
            return;
        }

        // Validate to date
        if (!toDateChooser.isDateSelected()) {
            ThemedDialog.showMessage(this, "Please select a To Date.", "Validation Error", "warning");
            return;
        }

        String fromDateStr = fromDateChooser.getSelectedDate();
        String toDateStr = toDateChooser.getSelectedDate();

        // Validate To Date >= From Date
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        try {
            Date fromDate = sdf.parse(fromDateStr);
            Date toDate = sdf.parse(toDateStr);
            if (toDate.before(fromDate)) {
                ThemedDialog.showMessage(this,
                        "To Date must be on or after From Date.",
                        "Validation Error", "warning");
                return;
            }
        } catch (ParseException ex) {
            ThemedDialog.showMessage(this, "Invalid date format.", "Error", "error");
            return;
        }

        // Validate reason
        String reason = reasonArea.getText().trim();
        if (reason.isEmpty()) {
            ThemedDialog.showMessage(this, "Please enter a reason for your leave.", "Validation Error", "warning");
            return;
        }

        // Submit
        LeaveRequest request = new LeaveRequest(student.getRollNo(), fromDateStr, toDateStr, reason);
        boolean success = leaveDAO.applyLeave(request);

        if (success) {
            ThemedDialog.showMessage(this,
                    "Your leave request has been submitted successfully!\nRequest ID: " + request.getId(),
                    "Leave Request Submitted", "success");
            fromDateChooser.reset();
            toDateChooser.reset();
            reasonArea.setText("");
            refreshHistory();
        } else {
            ThemedDialog.showMessage(this, "Failed to submit leave request. Please try again.",
                    "Error", "error");
        }
    }

    private void refreshHistory() {
        tableModel.setRowCount(0);
        List<LeaveRequest> requests = leaveDAO.getLeaveHistory(student.getRollNo());
        for (LeaveRequest r : requests) {
            tableModel.addRow(new Object[] {
                    r.getFromDate(),
                    r.getToDate(),
                    r.getReason().length() > 35 ? r.getReason().substring(0, 35) + "..." : r.getReason(),
                    r.getStatus(),
                    r.getAppliedOn()
            });
        }
    }
}
