package hostel.ui;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SetPasswordPage extends JFrame {

    private JPasswordField passField, confirmPassField;

    public SetPasswordPage(Student student) {

        setTitle("Hostel Management System - Set Password");
        setSize(560, 400);
        setMinimumSize(new Dimension(480, 350));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));

        // Card panel
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(37, 53, 70));
        cardPanel.setPreferredSize(new Dimension(600, 420));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(37, 53, 70));
        JLabel titleLabel = new JLabel("SET YOUR PASSWORD", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(46, 204, 113));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        titlePanel.add(titleLabel);
        cardPanel.add(titlePanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(37, 53, 70));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel subLabel = new JLabel("Set a password to login in the future", SwingConstants.CENTER);
        subLabel.setForeground(new Color(189, 195, 199));
        subLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(subLabel, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(passLabel, gbc);

        passField = new JPasswordField(20);
        passField.setFont(new Font("Arial", Font.PLAIN, 14));
        passField.setPreferredSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        formPanel.add(passField, gbc);

        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setForeground(Color.WHITE);
        confirmLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(confirmLabel, gbc);

        confirmPassField = new JPasswordField(20);
        confirmPassField.setFont(new Font("Arial", Font.PLAIN, 14));
        confirmPassField.setPreferredSize(new Dimension(280, 35));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        formPanel.add(confirmPassField, gbc);

        JButton submitBtn = new JButton("SUBMIT");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 14));
        submitBtn.setBackground(new Color(46, 204, 113));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setPreferredSize(new Dimension(200, 38));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 15, 8, 15);
        formPanel.add(submitBtn, gbc);

        cardPanel.add(formPanel, BorderLayout.CENTER);
        outerWrapper.add(cardPanel);
        add(outerWrapper);

        submitBtn.addActionListener(e -> {
            String password = new String(passField.getPassword()).trim();
            String confirmPass = new String(confirmPassField.getPassword()).trim();

            if (password.isEmpty() || confirmPass.isEmpty()) {
                ThemedDialog.showMessage(this, "Please fill in both password fields.",
                        "Input Error", "warning");
                return;
            }
            if (password.length() < 6) {
                ThemedDialog.showMessage(this, "Password must be at least 6 characters long.",
                        "Weak Password", "warning");
                return;
            }
            if (!password.equals(confirmPass)) {
                ThemedDialog.showMessage(this, "Passwords do not match. Please re-enter.",
                        "Mismatch", "error");
                return;
            }

            student.setPassword(password);

            // Save to 'users' table (for login/authentication)
            User user = new User();
            user.setRollNo(student.getRollNo());
            user.setName(student.getName());
            user.setEmail(student.getEmail());
            user.setPhone(student.getMobileNo());
            user.setPassword(password);
            user.setDepartment(student.getDepartment() != null ? student.getDepartment() : "");
            user.setYear(student.getYear() > 0 ? String.valueOf(student.getYear()) : "");
            user.setRole("STUDENT");
            user.setRoomNo(student.getRoomNo());

            UserDAO userDAO = new UserDAO();
            boolean saved = userDAO.registerUser(user);

            if (!saved) {
                ThemedDialog.showMessage(this, "Failed to save to database. Please try again.",
                        "Error", "error");
                return;
            }

            // Save to 'student' table (full profile with room booking details)
            StudentDAO studentDAO = new StudentDAO();
            boolean studentSaved = studentDAO.insertStudent(student);

            if (!studentSaved) {
                ThemedDialog.showMessage(this, "User saved but student profile failed. Contact admin.",
                        "Warning", "warning");
            }

            // Mark room as occupied in the 'rooms' table
            studentDAO.incrementRoomOccupancy(student.getRoomNo());

            // Initialize fee records in the 'fees' table
            FeeDAO feeDAO = new FeeDAO();
            feeDAO.initializeFees(student);

            // Also keep in-memory for current session (rooms, pricing, etc.)
            DataStore.getInstance().addStudent(student);

            ThemedDialog.showMessage(this,
                    "Registration Complete!\n\nYour Roll No: " + student.getRollNo() +
                            "\nYou can now login with your Roll Number and Password.",
                    "Success", "success");

            WindowState.saveFrom(this);
            dispose();
            new LoginPage();
        });

        setVisible(true);
    }
}
