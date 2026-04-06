package hostel.ui;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import javax.swing.*;
import java.awt.*;

public class FeePaymentDialog extends JDialog {

    public FeePaymentDialog(Window parent, Student student, String termName, String amountStr, int termRow,
            Runnable onSuccess) {
        super(parent, "Hostel Management System - Fee Payment", Dialog.ModalityType.APPLICATION_MODAL);
        setSize(480, 520);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Outer wrapper
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(new Color(37, 53, 70));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));

        // Title
        JLabel titleLabel = new JLabel("PAYMENT: " + termName.toUpperCase(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(46, 204, 113));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Center content
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(37, 53, 70));

        // Booking summary
        JPanel summaryPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        summaryPanel.setBackground(new Color(48, 66, 84));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(46, 204, 113)),
                        " Payment Summary ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 14),
                        new Color(46, 204, 113)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryPanel.setMaximumSize(new Dimension(450, 160));

        addSummaryRow(summaryPanel, "Student Name:", student.getName());
        addSummaryRow(summaryPanel, "Roll Number:", student.getRollNo());
        addSummaryRow(summaryPanel, "Term:", termName);

        // Highlight amount
        JLabel payLabel = new JLabel("Amount to Pay:");
        payLabel.setForeground(new Color(189, 195, 199));
        payLabel.setFont(new Font("Arial", Font.BOLD, 13));
        summaryPanel.add(payLabel);

        JLabel payVal = new JLabel("\u20B9 " + amountStr);
        payVal.setForeground(new Color(46, 204, 113));
        payVal.setFont(new Font("Arial", Font.BOLD, 16));
        summaryPanel.add(payVal);

        centerPanel.add(summaryPanel);
        centerPanel.add(Box.createVerticalStrut(25));

        // Payment method
        JLabel methodLabel = new JLabel("Select Payment Method:");
        methodLabel.setForeground(Color.WHITE);
        methodLabel.setFont(new Font("Arial", Font.BOLD, 15));
        methodLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(methodLabel);
        centerPanel.add(Box.createVerticalStrut(10));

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
        payPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        payPanel.add(upiBtn);
        payPanel.add(Box.createVerticalStrut(6));
        payPanel.add(cardBtn);
        payPanel.add(Box.createVerticalStrut(6));
        payPanel.add(netBankBtn);
        centerPanel.add(payPanel);
        centerPanel.add(Box.createVerticalStrut(25));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setBackground(new Color(37, 53, 70));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton payNowBtn = new JButton("PAY \u20B9 " + amountStr);
        payNowBtn.setFont(new Font("Arial", Font.BOLD, 14));
        payNowBtn.setBackground(new Color(46, 204, 113));
        payNowBtn.setForeground(Color.WHITE);
        payNowBtn.setFocusPainted(false);
        payNowBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        payNowBtn.setPreferredSize(new Dimension(160, 38));
        btnPanel.add(payNowBtn);

        JButton backBtn = new JButton("CANCEL");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(120, 38));
        btnPanel.add(backBtn);

        centerPanel.add(btnPanel);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // Listeners
        payNowBtn.addActionListener(e -> {
            if (!upiBtn.isSelected() && !cardBtn.isSelected() && !netBankBtn.isSelected()) {
                ThemedDialog.showMessage(this, "Please select a payment method.",
                        "Payment Method Required", "warning");
                return;
            }

            ThemedDialog.showMessage(this,
                    "Processing payment of \u20B9 " + amountStr + "...",
                    "Payment Processing", "info");

            FeeDAO feeDAO = new FeeDAO();
            boolean success = feeDAO.payTerm(student.getRollNo(), termRow);

            if (success) {
                ThemedDialog.showMessage(this,
                        "Payment of \u20B9 " + amountStr + " for " + termName + " was successful!",
                        "Payment Success", "success");

                dispose();
                if (onSuccess != null) {
                    onSuccess.run();
                }
            } else {
                ThemedDialog.showMessage(this,
                        "Payment failed. Please try again.",
                        "Payment Error", "error");
            }
        });

        backBtn.addActionListener(e -> dispose());
    }

    private void addSummaryRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(189, 195, 199));
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(lbl);

        JLabel val = new JLabel(value);
        val.setForeground(Color.WHITE);
        val.setFont(new Font("Arial", Font.BOLD, 13));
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
