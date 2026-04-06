package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPage extends JFrame {

    private JTextField rollField;
    private JPasswordField passField;
    private JRadioButton studentRadio, wardenRadio;

    public LoginPage() {
        setTitle("Hostel Management System - Login");
        setSize(500, 440);
        setMinimumSize(new Dimension(450, 350));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper to CENTER content in fullscreen
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));
        outerWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Card panel (auto height based on content width minimum)
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(new Color(37, 53, 70));
        // Force minimum inner width for the card instead of fixed height
        cardPanel.add(Box.createRigidArea(new Dimension(440, 0)), BorderLayout.SOUTH);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(20, 35, 20, 35)));

        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(37, 53, 70));

        // Logo + Title row (centered together)
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        titleRow.setBackground(new Color(37, 53, 70));

        // Load and process logo
        try {
            java.awt.image.BufferedImage originalImg = javax.imageio.ImageIO.read(
                    new java.io.File("hostel/resources/logo.png"));
            // Remove white/light background and brighten logo colors
            java.awt.image.BufferedImage transparentImg = new java.awt.image.BufferedImage(
                    originalImg.getWidth(), originalImg.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < originalImg.getHeight(); y++) {
                for (int x = 0; x < originalImg.getWidth(); x++) {
                    int rgb = originalImg.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    // If pixel is light/white (close to background), make transparent
                    if (r > 200 && g > 200 && b > 200) {
                        transparentImg.setRGB(x, y, 0x00000000);
                    } else {
                        // Brighten colored pixels to a vivid light green
                        int newR = Math.min(255, (int) (r * 0.6 + 80));
                        int newG = Math.min(255, (int) (g * 0.7 + 100));
                        int newB = Math.min(255, (int) (b * 0.6 + 80));
                        transparentImg.setRGB(x, y, (0xFF << 24) | (newR << 16) | (newG << 8) | newB);
                    }
                }
            }
            // Scale to match title height (~32px)
            int logoHeight = 32;
            int logoWidth = (int) ((double) transparentImg.getWidth() / transparentImg.getHeight() * logoHeight);
            Image scaledLogo = transparentImg.getScaledInstance(logoWidth, logoHeight, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
            titleRow.add(logoLabel);
        } catch (Exception ex) {
            // Logo not found — proceed without it
        }

        JLabel titleLabel = new JLabel("H-Desk");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleRow.add(titleLabel);

        titleRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(titleRow);
        titlePanel.add(Box.createVerticalStrut(4));
        JLabel subtitleLabel = new JLabel("Smart Hostel Management System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(189, 195, 199));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(subtitleLabel);
        titlePanel.add(Box.createVerticalStrut(8));
        cardPanel.add(titlePanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(37, 53, 70));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginLabel = new JLabel("Login", SwingConstants.CENTER);
        loginLabel.setFont(new Font("Arial", Font.BOLD, 18));
        loginLabel.setForeground(new Color(46, 204, 113));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 8, 10);
        formPanel.add(loginLabel, gbc);

        JLabel rollLabel = new JLabel("Roll Number:");
        rollLabel.setForeground(Color.WHITE);
        rollLabel.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(rollLabel, gbc);

        rollField = new JTextField(18);
        rollField.setFont(new Font("Arial", Font.PLAIN, 15));
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(rollField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(passLabel, gbc);

        passField = new JPasswordField(18);
        passField.setFont(new Font("Arial", Font.PLAIN, 15));
        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(passField, gbc);

        // Role selection
        JLabel roleLabel = new JLabel("Login As:");
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 10, 8, 10);
        formPanel.add(roleLabel, gbc);

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        rolePanel.setBackground(new Color(37, 53, 70));

        studentRadio = new JRadioButton("Student");
        studentRadio.setForeground(new Color(241, 196, 15));
        studentRadio.setBackground(new Color(37, 53, 70));
        studentRadio.setFont(new Font("Arial", Font.BOLD, 15));
        studentRadio.setFocusPainted(false);
        studentRadio.setSelected(true);

        wardenRadio = new JRadioButton("Warden");
        wardenRadio.setForeground(new Color(241, 196, 15));
        wardenRadio.setBackground(new Color(37, 53, 70));
        wardenRadio.setFont(new Font("Arial", Font.BOLD, 15));
        wardenRadio.setFocusPainted(false);

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(studentRadio);
        roleGroup.add(wardenRadio);

        rolePanel.add(studentRadio);
        rolePanel.add(wardenRadio);

        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(rolePanel, gbc);

        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        loginBtn.setBackground(new Color(46, 204, 113));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 5, 10);
        formPanel.add(loginBtn, gbc);

        JButton registerBtn = new JButton("New User? Register Here");
        registerBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        registerBtn.setForeground(new Color(52, 152, 219));
        registerBtn.setBackground(new Color(37, 53, 70));
        registerBtn.setBorderPainted(false);
        registerBtn.setFocusPainted(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(5, 10, 5, 10);
        formPanel.add(registerBtn, gbc);

        cardPanel.add(formPanel, BorderLayout.CENTER);
        outerWrapper.add(cardPanel);
        add(outerWrapper);

        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new RegistrationPage();
        });

        setVisible(true);
    }

    private void handleLogin() {
        String rollNo = rollField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (rollNo.isEmpty() || password.isEmpty()) {
            ThemedDialog.showMessage(this, "Please enter both Roll Number and Password.",
                    "Input Error", "warning");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.validateLogin(rollNo, password);

        if (user == null) {
            ThemedDialog.showMessage(this, "Invalid Roll Number or Password.",
                    "Login Failed", "error");
            return;
        }

        // Role validation: check selected role matches DB role
        String selectedRole = studentRadio.isSelected() ? "STUDENT" : "WARDEN";
        if (!selectedRole.equals(user.getRole())) {
            ThemedDialog.showMessage(this, "Incorrect role selected.",
                    "Login Failed", "error");
            return;
        }

        ThemedDialog.showMessage(this, "Login Successful! Welcome, " + user.getName(),
                "Success", "success");
        WindowState.saveFrom(this);
        dispose();

        if ("WARDEN".equals(user.getRole())) {
            new WardenDashboardPage(user);
        } else {
            // Load full student profile from the student DB table
            StudentDAO studentDAO = new StudentDAO();
            Student student = studentDAO.getStudentByRollNo(user.getRollNo());

            if (student == null) {
                // Fallback: build a minimal Student from User data
                student = new Student(user.getName(), user.getRollNo(),
                        user.getPhone(), user.getEmail(), "");
                student.setPassword(user.getPassword());
                student.setDepartment(user.getDepartment());
                student.setRoomNo(user.getRoomNo());
                student.setRoomType("N/A");
                student.setShareType("N/A");
                student.setFloorNo(0);
            }

            new DashboardPage(student);
        }
    }
}
