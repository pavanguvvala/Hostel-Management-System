package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AcknowledgementPage extends JFrame {

    public AcknowledgementPage(Student student) {

        setTitle("Hostel Management System - Booking Acknowledgement");
        setSize(540, 470);
        setMinimumSize(new Dimension(460, 400));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));

        // Card panel
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(37, 53, 70));
        cardPanel.setPreferredSize(new Dimension(560, 440));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(37, 53, 70));
        JLabel titleLabel = new JLabel("BOOKING CONFIRMATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(46, 204, 113));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        titlePanel.add(titleLabel);
        cardPanel.add(titlePanel, BorderLayout.NORTH);

        // Receipt panel
        JPanel receiptPanel = new JPanel(new GridBagLayout());
        receiptPanel.setBackground(new Color(48, 66, 84));
        receiptPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 1),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel successLabel = new JLabel("Payment Successful!", SwingConstants.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 16));
        successLabel.setForeground(new Color(46, 204, 113));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        receiptPanel.add(successLabel, gbc);

        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridwidth = 1;

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(46, 204, 113));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 10, 8, 10);
        receiptPanel.add(sep, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 10, 6, 10);

        addRow(receiptPanel, gbc, "Student Name:", student.getName(), 2);
        addRow(receiptPanel, gbc, "Roll Number:", student.getRollNo(), 3);
        addRow(receiptPanel, gbc, "Room Number:", String.valueOf(student.getRoomNo()), 4);
        addRow(receiptPanel, gbc, "Floor:", String.valueOf(student.getFloorNo()), 5);
        addRow(receiptPanel, gbc, "Room Type:", student.getRoomType() + " - " + student.getShareType(), 6);

        int totalFee = DataStore.getPrice(student.getRoomType(), student.getShareType());
        int term1Amount = (totalFee / 3) + (totalFee - (totalFee / 3) * 3);
        addRow(receiptPanel, gbc, "Amount Paid (Term 1):", "Rs. " + String.format("%,d", term1Amount), 7);
        addRow(receiptPanel, gbc, "Booking Date:", student.getBookingDate(), 8);

        cardPanel.add(receiptPanel, BorderLayout.CENTER);

        // Button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(new Color(37, 53, 70));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        JButton continueBtn = new JButton("SET PASSWORD & CONTINUE");
        continueBtn.setFont(new Font("Arial", Font.BOLD, 14));
        continueBtn.setBackground(new Color(46, 204, 113));
        continueBtn.setForeground(Color.WHITE);
        continueBtn.setFocusPainted(false);
        continueBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        continueBtn.setPreferredSize(new Dimension(260, 38));
        btnPanel.add(continueBtn);

        cardPanel.add(btnPanel, BorderLayout.SOUTH);
        outerWrapper.add(cardPanel);
        add(outerWrapper);

        continueBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new SetPasswordPage(student);
        });

        setVisible(true);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, String label, String value, int row) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(189, 195, 199));
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(lbl, gbc);

        JLabel val = new JLabel(value);
        val.setForeground(Color.WHITE);
        val.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(val, gbc);
    }
}
