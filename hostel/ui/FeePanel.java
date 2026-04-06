package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * Panel displaying hostel fee details with term-wise breakdown and pay option.
 */
public class FeePanel extends JPanel {

    // App theme colors
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(189, 195, 199);

    private Student student;
    private FeeDAO feeDAO;

    // Summary labels
    private JLabel totalFeeVal, paidVal, dueVal, statusVal;

    // Table
    private DefaultTableModel tableModel;

    public FeePanel(Student student) {
        this.student = student;
        this.feeDAO = new FeeDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("HOSTEL FEE DETAILS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Main scrollable content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_DARK);

        // ===== FEE SUMMARY CARD =====
        JPanel summaryCard = new JPanel(new GridBagLayout());
        summaryCard.setBackground(BG_INNER);
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        summaryCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Summary header
        JLabel summaryHeader = new JLabel("Fee Summary");
        summaryHeader.setFont(new Font("Arial", Font.BOLD, 16));
        summaryHeader.setForeground(GREEN);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        summaryCard.add(summaryHeader, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(GREEN);
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 10, 8, 10);
        summaryCard.add(sep, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 10, 6, 10);

        int totalFee = DataStore.getPrice(student.getRoomType(), student.getShareType());
        int paid = feeDAO.getTotalPaid(student.getRollNo());
        int due = feeDAO.getTotalDue(student.getRollNo());
        String status = feeDAO.getOverallStatus(student.getRollNo());

        // Total Fee
        addSummaryRow(summaryCard, gbc, "Total Fee:", 2);
        totalFeeVal = new JLabel("\u20B9 " + String.format("%,d", totalFee));
        totalFeeVal.setFont(new Font("Arial", Font.BOLD, 15));
        totalFeeVal.setForeground(TEXT_WHITE);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        summaryCard.add(totalFeeVal, gbc);

        // Paid Amount
        addSummaryRow(summaryCard, gbc, "Paid Amount:", 3);
        paidVal = new JLabel("\u20B9 " + String.format("%,d", paid));
        paidVal.setFont(new Font("Arial", Font.BOLD, 15));
        paidVal.setForeground(GREEN);
        gbc.gridx = 1;
        gbc.gridy = 3;
        summaryCard.add(paidVal, gbc);

        // Due Amount
        addSummaryRow(summaryCard, gbc, "Due Amount:", 4);
        dueVal = new JLabel("\u20B9 " + String.format("%,d", due));
        dueVal.setFont(new Font("Arial", Font.BOLD, 15));
        dueVal.setForeground(due > 0 ? RED : GREEN);
        gbc.gridx = 1;
        gbc.gridy = 4;
        summaryCard.add(dueVal, gbc);

        // Status
        addSummaryRow(summaryCard, gbc, "Payment Status:", 5);
        statusVal = new JLabel(status);
        statusVal.setFont(new Font("Arial", Font.BOLD, 15));
        statusVal.setForeground(getStatusColor(status));
        gbc.gridx = 1;
        gbc.gridy = 5;
        summaryCard.add(statusVal, gbc);

        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(summaryCard);
        contentPanel.add(Box.createVerticalStrut(18));

        // ===== TERM-WISE BREAKDOWN =====
        JPanel termCard = new JPanel(new BorderLayout(0, 8));
        termCard.setBackground(BG_INNER);
        termCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        termCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        termCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel termHeader = new JLabel("Term-Wise Breakdown");
        termHeader.setFont(new Font("Arial", Font.BOLD, 15));
        termHeader.setForeground(GREEN);
        termCard.add(termHeader, BorderLayout.NORTH);

        // Table
        String[] columns = { "Term", "Amount (\u20B9)", "Status", "Paid On", "Action" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        JTable termTable = new JTable(tableModel);
        termTable.setFont(new Font("Arial", Font.PLAIN, 13));
        termTable.setRowHeight(36);
        termTable.setBackground(BG_INNER);
        termTable.setForeground(TEXT_WHITE);
        termTable.setGridColor(new Color(80, 110, 140));
        termTable.setShowGrid(true);
        termTable.setFocusable(false);
        termTable.setSelectionBackground(new Color(60, 80, 105));

        // Header styling
        JTableHeader header = termTable.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));

        // Cell renderer
        termTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? BG_INNER : new Color(42, 60, 78));
                c.setForeground(TEXT_WHITE);
                setHorizontalAlignment(column >= 1 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                // Color-code status
                if (column == 2 && value != null) {
                    String stat = value.toString();
                    c.setForeground("PAID".equals(stat) ? GREEN : RED);
                    setFont(new Font("Arial", Font.BOLD, 13));
                }
                return c;
            }
        });

        // "Pay Now" button in Action column
        termTable.getColumnModel().getColumn(4).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            if ("DUE".equals(tableModel.getValueAt(row, 2))) {
                JButton btn = new JButton("Pay Now");
                btn.setFont(new Font("Arial", Font.BOLD, 11));
                btn.setBackground(GREEN);
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                return btn;
            }
            JLabel lbl = new JLabel("PAID", SwingConstants.CENTER);
            lbl.setForeground(GREEN);
            lbl.setFont(new Font("Arial", Font.BOLD, 14));
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? new Color(60, 80, 105) : (row % 2 == 0 ? BG_INNER : new Color(42, 60, 78)));
            return lbl;
        });

        // Pay button click handler
        termTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = termTable.rowAtPoint(e.getPoint());
                int col = termTable.columnAtPoint(e.getPoint());
                if (col == 4 && row >= 0 && "DUE".equals(tableModel.getValueAt(row, 2))) {
                    String termName = (String) tableModel.getValueAt(row, 0);
                    String amount = (String) tableModel.getValueAt(row, 1);

                    // Show the detailed payment dialog
                    Window parentWindow = SwingUtilities.getWindowAncestor(FeePanel.this);
                    new FeePaymentDialog(parentWindow, student, termName, amount, row, () -> {
                        refreshData();
                    }).setVisible(true);
                }
            }
        });

        // Column widths
        termTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        termTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        termTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        termTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        termTable.getColumnModel().getColumn(4).setPreferredWidth(70);

        JScrollPane tableScroll = new JScrollPane(termTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 140), 1));
        tableScroll.getViewport().setBackground(BG_INNER);
        tableScroll.setPreferredSize(new Dimension(0, 140));
        termCard.add(tableScroll, BorderLayout.CENTER);

        contentPanel.add(termCard);

        // Wrap in scroll pane
        JScrollPane mainScroll = new JScrollPane(contentPanel);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(BG_DARK);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        // Load data
        loadTermData();
    }

    private void loadTermData() {
        tableModel.setRowCount(0);
        List<FeeRecord> fees = feeDAO.getFeeDetails(student);
        for (FeeRecord f : fees) {
            tableModel.addRow(new Object[] {
                    f.getTermName(),
                    String.format("%,d", f.getAmount()),
                    f.getStatus(),
                    f.getPaymentDate() != null ? f.getPaymentDate() : "—",
                    ""
            });
        }
    }

    private void refreshData() {
        // Refresh summary
        int paid = feeDAO.getTotalPaid(student.getRollNo());
        int due = feeDAO.getTotalDue(student.getRollNo());
        String status = feeDAO.getOverallStatus(student.getRollNo());

        paidVal.setText("\u20B9 " + String.format("%,d", paid));
        dueVal.setText("\u20B9 " + String.format("%,d", due));
        dueVal.setForeground(due > 0 ? RED : GREEN);
        statusVal.setText(status);
        statusVal.setForeground(getStatusColor(status));

        // Refresh table
        loadTermData();
    }

    // ---- Helpers ----

    private void addSummaryRow(JPanel panel, GridBagConstraints gbc, String label, int row) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(lbl, gbc);
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "PAID":
                return GREEN;
            case "PARTIAL":
                return YELLOW;
            case "DUE":
                return RED;
            default:
                return TEXT_WHITE;
        }
    }
}
