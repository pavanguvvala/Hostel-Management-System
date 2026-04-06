package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Warden panel: View all student leave requests and approve/reject them.
 */
public class WardenLeavePanel extends JPanel {

    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color TEXT_WHITE = Color.WHITE;

    private LeaveDAO leaveDAO;
    private DefaultTableModel tableModel;
    private List<LeaveRequest> currentRequests;

    public WardenLeavePanel() {
        this.leaveDAO = new LeaveDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("LEAVE REQUESTS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = { "Roll No", "From Date", "To Date", "Reason", "Applied On", "Status" };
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
                setHorizontalAlignment(column == 0 || column == 4 || column == 5 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                if (column == 5 && value != null) {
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
        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(85);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(GREEN, 1));
        scrollPane.getViewport().setBackground(BG_INNER);
        add(scrollPane, BorderLayout.CENTER);

        // Action buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setBackground(BG_DARK);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 5, 0));

        JButton approveBtn = createButton("APPROVE", GREEN);
        JButton rejectBtn = createButton("REJECT", RED);
        JButton refreshBtn = createButton("REFRESH", new Color(52, 152, 219));

        approveBtn.addActionListener(e -> handleAction(table, "APPROVED"));
        rejectBtn.addActionListener(e -> handleAction(table, "REJECTED"));
        refreshBtn.addActionListener(e -> loadData());

        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loadData();
    }

    private void handleAction(JTable table, String newStatus) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            ThemedDialog.showMessage(this, "Please select a leave request first.",
                    "No Selection", "warning");
            return;
        }

        String currentStatus = (String) tableModel.getValueAt(selectedRow, 5);
        if (!"PENDING".equals(currentStatus)) {
            ThemedDialog.showMessage(this, "This request has already been " + currentStatus.toLowerCase() + ".",
                    "Already Processed", "warning");
            return;
        }

        int id = currentRequests.get(selectedRow).getId();
        boolean success = leaveDAO.updateLeaveStatus(id, newStatus);
        if (success) {
            ThemedDialog.showMessage(this, "Leave request " + newStatus.toLowerCase() + " successfully!",
                    "Success", "success");
            loadData();
        } else {
            ThemedDialog.showMessage(this, "Failed to update status.", "Error", "error");
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        currentRequests = leaveDAO.getAllLeaveRequests();
        for (LeaveRequest r : currentRequests) {
            tableModel.addRow(new Object[] {
                    r.getRollNo(), r.getFromDate(), r.getToDate(),
                    r.getReason().length() > 40 ? r.getReason().substring(0, 40) + "..." : r.getReason(),
                    r.getAppliedOn(),
                    r.getStatus()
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
