package hostel.ui;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class RegistrationPage extends JFrame {

    private JTextField nameField, rollField, mobileField, emailField;
    private DateChooser dateChooser;

    public RegistrationPage() {
        setTitle("Hostel Management System - Registration");
        setSize(550, 500);
        setMinimumSize(new Dimension(500, 450));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));
        outerWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Card panel
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(37, 53, 70));
        // Force minimum inner width for the card instead of fixed height
        cardPanel.add(Box.createRigidArea(new Dimension(500, 0)), BorderLayout.SOUTH);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(10, 25, 10, 25)));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(37, 53, 70));
        JLabel titleLabel = new JLabel("NEW STUDENT REGISTRATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(46, 204, 113));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        titlePanel.add(titleLabel);
        cardPanel.add(titlePanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(37, 53, 70));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addLabel(formPanel, gbc, "Full Name:", 0);
        nameField = addTextField(formPanel, gbc, 0);

        addLabel(formPanel, gbc, "Roll Number:", 1);
        rollField = addTextField(formPanel, gbc, 1);

        addLabel(formPanel, gbc, "Mobile Number:", 2);
        mobileField = addTextField(formPanel, gbc, 2);

        addLabel(formPanel, gbc, "Email Address:", 3);
        emailField = addTextField(formPanel, gbc, 3);

        addLabel(formPanel, gbc, "Date of Birth:", 4);
        dateChooser = new DateChooser();
        gbc.gridx = 1;
        gbc.gridy = 4;
        formPanel.add(dateChooser, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setBackground(new Color(37, 53, 70));

        JButton submitBtn = new JButton("SUBMIT");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 14));
        submitBtn.setBackground(new Color(46, 204, 113));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setPreferredSize(new Dimension(130, 35));
        btnPanel.add(submitBtn);

        JButton backBtn = new JButton("BACK TO LOGIN");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(160, 35));
        btnPanel.add(backBtn);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 15, 10, 15);
        formPanel.add(btnPanel, gbc);

        cardPanel.add(formPanel, BorderLayout.CENTER);
        outerWrapper.add(cardPanel);
        add(outerWrapper);

        submitBtn.addActionListener(e -> handleRegistration());
        backBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new LoginPage();
        });

        setVisible(true);
    }

    private void addLabel(JPanel panel, GridBagConstraints gbc, String text, int row) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 15, 8, 15);
        panel.add(label, gbc);
    }

    private JTextField addTextField(JPanel panel, GridBagConstraints gbc, int row) {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
        return field;
    }

    private void handleRegistration() {
        String name = nameField.getText().trim();
        String rollNo = rollField.getText().trim();
        String mobile = mobileField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || rollNo.isEmpty() || mobile.isEmpty() || email.isEmpty()) {
            ThemedDialog.showMessage(this, "Please fill in all fields.",
                    "Input Error", "warning");
            return;
        }

        if (!dateChooser.isDateSelected()) {
            ThemedDialog.showMessage(this, "Please select your Date of Birth using the calendar.",
                    "Input Error", "warning");
            return;
        }

        String dob = dateChooser.getSelectedDate();

        if (!dob.matches("\\d{2}/\\d{2}/\\d{4}")) {
            ThemedDialog.showMessage(this, "Invalid date format. Please use the calendar to select.",
                    "Input Error", "warning");
            return;
        }

        if (!mobile.matches("\\d{10}")) {
            ThemedDialog.showMessage(this, "Please enter a valid 10-digit mobile number.",
                    "Input Error", "warning");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            ThemedDialog.showMessage(this, "Please enter a valid email address.",
                    "Input Error", "warning");
            return;
        }

        UserDAO userDAO = new UserDAO();
        if (userDAO.getUserByRollNo(rollNo) != null) {
            ThemedDialog.showMessage(this, "This Roll Number is already registered. Please login.",
                    "Already Registered", "warning");
            return;
        }

        Student student = new Student(name, rollNo, mobile, email, dob);

        ThemedDialog.showMessage(this, "Details submitted successfully! Now select your room.",
                "Success", "success");
        WindowState.saveFrom(this);
        dispose();
        new RoomSelectionPage(student);
    }
}
