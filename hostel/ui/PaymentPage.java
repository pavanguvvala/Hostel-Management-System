package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PaymentPage extends JFrame {

    public PaymentPage(Student student) {

        setTitle("Hostel Management System - Payment");
        setSize(600, 620);
        setMinimumSize(new Dimension(520, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Calculate fee breakdown
        int totalFee = DataStore.getPrice(student.getRoomType(), student.getShareType());
        int termAmount = totalFee / 3;
        int remainder = totalFee - (termAmount * 3);
        int term1Amount = termAmount + remainder; // Term 1 gets the remainder

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));

        // Card panel
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(37, 53, 70));
        cardPanel.setPreferredSize(new Dimension(580, 500));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));

        // ===== TITLE BAR with "TERM STRUCTURE" button =====
        JPanel titleBar = new JPanel(new GridBagLayout());
        titleBar.setBackground(new Color(37, 53, 70));
        titleBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        GridBagConstraints tbc = new GridBagConstraints();

        JButton termBtn = new JButton("\u00A0 TERM STRUCTURE\u00A0");
        termBtn.setFont(new Font("Arial", Font.BOLD, 12));
        termBtn.setBackground(new Color(241, 196, 15));
        termBtn.setForeground(new Color(44, 62, 80));
        termBtn.setFocusPainted(false);
        termBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        termBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(243, 156, 18), 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        termBtn.addActionListener(e -> showTermStructureDialog(totalFee, term1Amount, termAmount));

        // Spacer on left to balance button
        tbc.gridx = 0;
        tbc.gridy = 0;
        tbc.weightx = 1.0;
        tbc.anchor = GridBagConstraints.WEST;
        titleBar.add(Box.createRigidArea(termBtn.getPreferredSize()), tbc);

        JLabel titleLabel = new JLabel("PAYMENT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(46, 204, 113));
        tbc.gridx = 1;
        tbc.weightx = 0;
        tbc.anchor = GridBagConstraints.CENTER;
        titleBar.add(titleLabel, tbc);

        tbc.gridx = 2;
        tbc.weightx = 1.0;
        tbc.anchor = GridBagConstraints.EAST;
        titleBar.add(termBtn, tbc);

        cardPanel.add(titleBar, BorderLayout.NORTH);

        // Center content
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(37, 53, 70));

        // Center content block for the summary and radio buttons
        JPanel contentBlock = new JPanel();
        contentBlock.setLayout(new BoxLayout(contentBlock, BoxLayout.Y_AXIS));
        contentBlock.setBackground(new Color(37, 53, 70));
        contentBlock.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Booking summary
        JPanel summaryPanel = new JPanel(new GridLayout(6, 2, 10, 8));
        summaryPanel.setBackground(new Color(48, 66, 84));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(46, 204, 113)),
                        " Booking Summary ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 14),
                        new Color(46, 204, 113)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        summaryPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryPanel.setMaximumSize(new Dimension(500, 230));

        addSummaryRow(summaryPanel, "Student Name:", student.getName());
        addSummaryRow(summaryPanel, "Roll Number:", student.getRollNo());
        addSummaryRow(summaryPanel, "Room Type:", student.getRoomType() + " - " + student.getShareType());
        addSummaryRow(summaryPanel, "Room Number:",
                "Room " + student.getRoomNo() + " (Floor " + student.getFloorNo() + ")");
        addSummaryRow(summaryPanel, "Total Yearly Fee:", "Rs. " + String.format("%,d", totalFee));

        // Highlight Term 1 amount being paid
        JLabel payLabel = new JLabel("Paying Now (Term 1):");
        payLabel.setForeground(new Color(189, 195, 199));
        payLabel.setFont(new Font("Arial", Font.BOLD, 13));
        payLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryPanel.add(payLabel);

        JLabel payVal = new JLabel("Rs. " + String.format("%,d", term1Amount));
        payVal.setForeground(new Color(46, 204, 113));
        payVal.setFont(new Font("Arial", Font.BOLD, 15));
        payVal.setHorizontalAlignment(SwingConstants.LEFT);
        summaryPanel.add(payVal);

        contentBlock.add(summaryPanel);
        contentBlock.add(Box.createVerticalStrut(18));

        // Payment method
        JLabel methodLabel = new JLabel("Select Payment Method:");
        methodLabel.setForeground(Color.WHITE);
        methodLabel.setFont(new Font("Arial", Font.BOLD, 15));
        methodLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentBlock.add(methodLabel);
        contentBlock.add(Box.createVerticalStrut(8));

        ButtonGroup paymentGroup = new ButtonGroup();
        JRadioButton upiBtn = createPaymentRadio("UPI (Google Pay / PhonePe / Paytm)");
        JRadioButton cardBtn = createPaymentRadio("Credit / Debit Card");
        JRadioButton netBankBtn = createPaymentRadio("Net Banking");

        paymentGroup.add(upiBtn);
        paymentGroup.add(cardBtn);
        paymentGroup.add(netBankBtn);

        JPanel payPanel = new JPanel();
        payPanel.setLayout(new BoxLayout(payPanel, BoxLayout.Y_AXIS));
        payPanel.setBackground(new Color(37, 53, 70));
        payPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        payPanel.add(upiBtn);
        payPanel.add(Box.createVerticalStrut(4));
        payPanel.add(cardBtn);
        payPanel.add(Box.createVerticalStrut(4));
        payPanel.add(netBankBtn);

        // Wrap pay panel in flow layout so radio buttons align strictly together on
        // bounds
        JPanel payWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        payWrapper.setBackground(new Color(37, 53, 70));
        payWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        payWrapper.add(payPanel);

        contentBlock.add(payWrapper);
        contentBlock.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setBackground(new Color(37, 53, 70));
        btnPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton payNowBtn = new JButton("PAY Rs. " + String.format("%,d", term1Amount));
        payNowBtn.setFont(new Font("Arial", Font.BOLD, 14));
        payNowBtn.setBackground(new Color(46, 204, 113));
        payNowBtn.setForeground(Color.WHITE);
        payNowBtn.setFocusPainted(false);
        payNowBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        payNowBtn.setPreferredSize(new Dimension(180, 38));
        btnPanel.add(payNowBtn);

        // Add content block to true center panel
        centerPanel.add(contentBlock);

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(140, 38));
        btnPanel.add(backBtn);

        centerPanel.add(btnPanel);
        cardPanel.add(centerPanel, BorderLayout.CENTER);

        outerWrapper.add(cardPanel);
        add(outerWrapper);

        // Listeners
        payNowBtn.addActionListener(e -> {
            if (!upiBtn.isSelected() && !cardBtn.isSelected() && !netBankBtn.isSelected()) {
                ThemedDialog.showMessage(this, "Please select a payment method.",
                        "Payment Method Required", "warning");
                return;
            }

            ThemedDialog.showMessage(this,
                    "Processing Term 1 payment of Rs. " + String.format("%,d", term1Amount) + "...",
                    "Payment Processing", "info");

            DataStore.getInstance().occupyRoom(student.getRoomNo());
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            student.setBookingDate(sdf.format(new Date()));

            ThemedDialog.showMessage(this,
                    "Payment Successful! Term 1 (Rs. " + String.format("%,d", term1Amount) +
                            ") has been paid.\nRemaining terms can be paid from the Fees section after login.",
                    "Payment Success", "success");

            WindowState.saveFrom(this);
            dispose();
            new AcknowledgementPage(student);
        });

        backBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new TermsPage(student);
        });

        setVisible(true);
    }

    // ===== Term Structure Pop-up Dialog =====
    private void showTermStructureDialog(int totalFee, int term1, int termRegular) {
        JDialog dialog = new JDialog(this, "Term Payment Structure", true);
        dialog.setSize(440, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(new Color(37, 53, 70));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Term-Wise Payment Breakdown", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(new Color(241, 196, 15));
        mainPanel.add(title, BorderLayout.NORTH);

        // Table
        String[] columns = { "Term", "Amount (Rs.)", "Due At" };
        String[][] data = {
                { "Term 1 (Admission)", String.format("%,d", term1), "During Registration" },
                { "Term 2 (Mid-Semester)", String.format("%,d", termRegular), "After 4 Months" },
                { "Term 3 (Final)", String.format("%,d", termRegular), "After 8 Months" },
        };

        DefaultTableModel tableModel = new DefaultTableModel(data, columns) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setBackground(new Color(48, 66, 84));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(46, 204, 113));
        table.setShowGrid(true);
        table.setFocusable(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBorder(BorderFactory.createLineBorder(new Color(34, 153, 84), 1));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(column == 1 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(46, 204, 113)));
                c.setBackground(row == 0 ? new Color(36, 68, 94) : new Color(48, 66, 84));
                c.setForeground(Color.WHITE);
                if (column == 1) {
                    setFont(new Font("Arial", Font.BOLD, 13));
                    c.setForeground(new Color(241, 196, 15));
                }
                // Highlight first row (being paid now)
                if (row == 0 && column == 2) {
                    c.setForeground(new Color(46, 204, 113));
                    setFont(new Font("Arial", Font.BOLD, 13));
                }
                return c;
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createLineBorder(new Color(37, 53, 70), 2)));
        tableScroll.getViewport().setBackground(new Color(48, 66, 84));
        mainPanel.add(tableScroll, BorderLayout.CENTER);

        // Total + close
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(37, 53, 70));

        JLabel totalLabel = new JLabel("Total Yearly Fee: Rs. " + String.format("%,d", totalFee),
                SwingConstants.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalLabel.setForeground(new Color(46, 204, 113));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        bottomPanel.add(totalLabel, BorderLayout.NORTH);

        JButton closeBtn = new JButton("CLOSE");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 13));
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(120, 35));
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel closeBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        closeBtnPanel.setBackground(new Color(37, 53, 70));
        closeBtnPanel.add(closeBtn);
        bottomPanel.add(closeBtnPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    private void addSummaryRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(189, 195, 199));
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(lbl);

        JLabel val = new JLabel(value);
        val.setForeground(Color.WHITE);
        val.setFont(new Font("Arial", Font.BOLD, 13));
        val.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(val);
    }

    private JRadioButton createPaymentRadio(String text) {
        JRadioButton btn = new JRadioButton(text);
        btn.setForeground(new Color(241, 196, 15));
        btn.setBackground(new Color(37, 53, 70));
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }
}
