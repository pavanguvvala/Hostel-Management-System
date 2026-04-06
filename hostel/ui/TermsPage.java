package hostel.ui;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TermsPage extends JFrame {

    public TermsPage(Student student) {

        setTitle("Hostel Management System - Terms & Conditions");
        setSize(680, 620);
        setMinimumSize(new Dimension(550, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));

        // Card panel
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(37, 53, 70));
        cardPanel.setPreferredSize(new Dimension(700, 580));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(37, 53, 70));
        JLabel titleLabel = new JLabel("HOSTEL RULES & TERMS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(46, 204, 113));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        titlePanel.add(titleLabel);
        cardPanel.add(titlePanel, BorderLayout.NORTH);

        // Terms content
        JTextArea termsArea = new JTextArea();
        termsArea.setEditable(false);
        termsArea.setFont(new Font("Arial", Font.PLAIN, 13));
        termsArea.setBackground(new Color(48, 66, 84));
        termsArea.setForeground(Color.WHITE);
        termsArea.setLineWrap(true);
        termsArea.setWrapStyleWord(true);
        termsArea.setMargin(new Insets(15, 15, 15, 15));

        StringBuilder terms = new StringBuilder();
        terms.append("============================================\n");
        terms.append("         HOSTEL RULES & REGULATIONS\n");
        terms.append("============================================\n\n");
        terms.append("1. GENERAL RULES:\n");
        terms.append("   - Students must carry their ID cards at all times.\n");
        terms.append("   - Ragging in any form is strictly prohibited.\n");
        terms.append("   - Guests are not allowed inside hostel rooms.\n");
        terms.append("   - Students must maintain cleanliness in rooms and common areas.\n");
        terms.append("   - Damage to hostel property will result in fines.\n\n");
        terms.append("2. TIMINGS:\n");
        terms.append("   - Hostel Gate Closing Time: 10:00 PM\n");
        terms.append("   - Hostel Gate Opening Time: 5:00 AM\n");
        terms.append("   - Quiet Hours: 10:00 PM to 6:00 AM\n");
        terms.append("   - Visitors Allowed: 9:00 AM to 6:00 PM (Common Area Only)\n\n");
        terms.append("3. MESS TIMINGS:\n");
        terms.append("   - Breakfast: 7:30 AM to 9:00 AM\n");
        terms.append("   - Lunch: 12:30 PM to 2:00 PM\n");
        terms.append("   - Snacks: 4:30 PM to 5:30 PM\n");
        terms.append("   - Dinner: 7:30 PM to 9:00 PM\n\n");
        terms.append("4. MESS RULES:\n");
        terms.append("   - Mess fee is included in the hostel fee.\n");
        terms.append("   - Wastage of food is strictly discouraged.\n");
        terms.append("   - Students must maintain discipline in the dining hall.\n");
        terms.append("   - Outside food is not allowed in the mess area.\n\n");
        terms.append("============================================\n");
        terms.append("           PAYMENT & REFUND POLICY\n");
        terms.append("============================================\n\n");
        terms.append("5. PAYMENT RULES:\n");
        terms.append("   - Full hostel fee must be paid at the time of admission.\n");
        terms.append("   - Fee once paid is non-refundable except as per the\n");
        terms.append("     refund policy mentioned below.\n\n");
        terms.append("6. REFUND / CANCELLATION POLICY:\n");
        terms.append("   - If a student cancels within 24 hours of booking:\n");
        terms.append("     -> Full refund (100%) will be processed.\n");
        terms.append("   - If cancelled within 1 to 7 days of booking:\n");
        terms.append("     -> 80% refund (20% deducted as reservation charges).\n");
        terms.append("   - If cancelled within 7 to 15 days of booking:\n");
        terms.append("     -> 50% refund (50% deducted as reservation charges).\n");
        terms.append("   - If cancelled after 15 days of booking:\n");
        terms.append("     -> No refund will be provided.\n\n");
        terms.append("7. ROOM CHANGE POLICY:\n");
        terms.append("   - Room change requests must be submitted in writing\n");
        terms.append("     to the hostel warden.\n");
        terms.append("   - Room changes are subject to availability.\n");
        terms.append("   - Additional charges may apply for room upgrades.\n\n");
        terms.append("============================================\n");
        terms.append("   By proceeding, you agree to all the above\n");
        terms.append("   terms, conditions, and policies.\n");
        terms.append("============================================\n");

        termsArea.setText(terms.toString());
        termsArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(termsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 140), 1));
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(new Color(37, 53, 70));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        JCheckBox agreeCheckBox = new JCheckBox("I have read and agree to all the terms and conditions.");
        agreeCheckBox.setForeground(new Color(241, 196, 15));
        agreeCheckBox.setBackground(new Color(37, 53, 70));
        agreeCheckBox.setFont(new Font("Arial", Font.BOLD, 13));
        agreeCheckBox.setFocusPainted(false);
        agreeCheckBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(agreeCheckBox);
        bottomPanel.add(Box.createVerticalStrut(10));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setBackground(new Color(37, 53, 70));

        JButton proceedBtn = new JButton("PROCEED TO PAYMENT");
        proceedBtn.setFont(new Font("Arial", Font.BOLD, 14));
        proceedBtn.setBackground(new Color(46, 204, 113));
        proceedBtn.setForeground(Color.WHITE);
        proceedBtn.setFocusPainted(false);
        proceedBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        proceedBtn.setEnabled(false);
        btnPanel.add(proceedBtn);

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPanel.add(backBtn);

        bottomPanel.add(btnPanel);
        cardPanel.add(bottomPanel, BorderLayout.SOUTH);

        outerWrapper.add(cardPanel);
        add(outerWrapper);

        // Listeners
        agreeCheckBox.addActionListener(e -> proceedBtn.setEnabled(agreeCheckBox.isSelected()));
        proceedBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new PaymentPage(student);
        });
        backBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new RoomSelectionPage(student);
        });

        setVisible(true);
    }
}
