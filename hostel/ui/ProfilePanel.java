package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Profile panel for viewing and editing student profile details.
 * Integrates with StudentDAO for database persistence.
 */
public class ProfilePanel extends JPanel {

    // App theme colors
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(189, 195, 199);

    private Student student;
    private StudentDAO studentDAO;

    // Display labels (view mode)
    private JLabel nameValue, emailValue, phoneValue, deptValue, yearValue, addressValue;

    // Edit fields (edit mode)
    private JTextField nameField, emailField, phoneField, deptField, yearField, addressField;

    // Form panel that holds the rows
    private JPanel formPanel;
    private GridBagConstraints formGbc;

    // Buttons
    private JButton editBtn, saveBtn, cancelBtn;
    private JPanel btnPanel;

    public ProfilePanel(Student student) {
        this.student = student;
        this.studentDAO = new StudentDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("STUDENT PROFILE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_DARK);

        // === SECTION 1: Profile Details (editable form) ===
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BG_INNER);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(8, 12, 8, 12);
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.anchor = GridBagConstraints.WEST;

        JLabel headerLabel = new JLabel("\u25A0  Profile Details");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(GREEN);
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.WEST;
        formPanel.add(headerLabel, formGbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(GREEN);
        formGbc.gridy = 1;
        formGbc.insets = new Insets(2, 12, 8, 12);
        formPanel.add(sep, formGbc);

        formGbc.gridwidth = 1;
        formGbc.anchor = GridBagConstraints.WEST;
        formGbc.insets = new Insets(8, 12, 8, 12);

        addLabel("Roll Number:", 2);
        JLabel rollValue = new JLabel(safeStr(student.getRollNo()));
        rollValue.setForeground(YELLOW);
        rollValue.setFont(new Font("Arial", Font.BOLD, 14));
        formGbc.gridx = 1;
        formGbc.gridy = 2;
        formGbc.weightx = 1.0;
        formPanel.add(rollValue, formGbc);

        addLabel("Name:", 3);
        nameValue = createValueLabel(safeStr(student.getName()));
        nameField = createEditField(safeStr(student.getName()));
        addValueComponent(nameValue, 3);

        addLabel("Email:", 4);
        emailValue = createValueLabel(safeStr(student.getEmail()));
        emailField = createEditField(safeStr(student.getEmail()));
        addValueComponent(emailValue, 4);

        addLabel("Phone:", 5);
        phoneValue = createValueLabel(safeStr(student.getMobileNo()));
        phoneField = createEditField(safeStr(student.getMobileNo()));
        addValueComponent(phoneValue, 5);

        addLabel("Department:", 6);
        deptValue = createValueLabel(safeStr(student.getDepartment()));
        deptField = createEditField(safeStr(student.getDepartment()));
        addValueComponent(deptValue, 6);

        addLabel("Year:", 7);
        yearValue = createValueLabel(student.getYear() > 0 ? String.valueOf(student.getYear()) : "");
        yearField = createEditField(student.getYear() > 0 ? String.valueOf(student.getYear()) : "");
        addValueComponent(yearValue, 7);

        addLabel("Address:", 8);
        addressValue = createValueLabel(safeStr(student.getAddress()));
        addressField = createEditField(safeStr(student.getAddress()));
        addValueComponent(addressValue, 8);

        // Button row inside form
        formGbc.gridx = 0;
        formGbc.gridy = 9;
        formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.insets = new Insets(12, 12, 4, 12);

        btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setBackground(BG_INNER);

        editBtn = createButton("EDIT PROFILE", GREEN);
        editBtn.addActionListener(e -> enterEditMode());
        btnPanel.add(editBtn);

        saveBtn = createButton("SAVE CHANGES", GREEN);
        saveBtn.addActionListener(e -> saveChanges());
        saveBtn.setVisible(false);
        btnPanel.add(saveBtn);

        cancelBtn = createButton("CANCEL", RED);
        cancelBtn.addActionListener(e -> exitEditMode());
        cancelBtn.setVisible(false);
        btnPanel.add(cancelBtn);

        formPanel.add(btnPanel, formGbc);

        content.add(formPanel);
        content.add(Box.createVerticalStrut(12));

        // === SECTION 2: Hostel Info | Activity Summary (2 columns) ===
        JPanel midRow = new JPanel(new GridLayout(1, 2, 12, 0));
        midRow.setBackground(BG_DARK);
        midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        midRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        midRow.add(buildHostelInfoCard());
        midRow.add(buildActivityCard());
        content.add(midRow);
        content.add(Box.createVerticalStrut(12));

        // === SECTION 3: Emergency Contacts ===
        content.add(buildEmergencyCard());

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    // ---- Section Builders ----

    private JPanel buildHostelInfoCard() {
        JPanel card = createSectionCard("\u25A0  Hostel Information", new Color(52, 152, 219));
        JPanel body = new JPanel(new GridLayout(0, 2, 8, 6));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        addInfoPair(body, "Room Number:", String.valueOf(student.getRoomNo()));
        addInfoPair(body, "Room Type:", student.getRoomType());
        addInfoPair(body, "Sharing:", student.getShareType());
        addInfoPair(body, "Floor No:", String.valueOf(student.getFloorNo()));
        addInfoPair(body, "Booked On:", student.getBookingDate());

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActivityCard() {
        JPanel card = createSectionCard("\u25A0  Student Activity Summary", new Color(155, 89, 182));
        JPanel body = new JPanel(new GridLayout(0, 2, 8, 6));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        int totalComplaints = 0, pendingComplaints = 0;
        int totalLeaves = 0, activeLeaves = 0;

        try {
            ComplaintDAO cDAO = new ComplaintDAO();
            List<Complaint> complaints = cDAO.getComplaintsByStudent(student.getRollNo());
            totalComplaints = complaints.size();
            for (Complaint c : complaints) {
                if ("SUBMITTED".equals(c.getStatus()) || "IN_PROGRESS".equals(c.getStatus())) {
                    pendingComplaints++;
                }
            }
        } catch (Exception ignored) {
        }

        try {
            LeaveDAO lDAO = new LeaveDAO();
            List<LeaveRequest> leaves = lDAO.getLeaveHistory(student.getRollNo());
            totalLeaves = leaves.size();
            for (LeaveRequest lr : leaves) {
                if ("PENDING".equals(lr.getStatus()) || "APPROVED".equals(lr.getStatus())) {
                    activeLeaves++;
                }
            }
        } catch (Exception ignored) {
        }

        addInfoPair(body, "Total Complaints:", String.valueOf(totalComplaints));
        addInfoPair(body, "Pending Complaints:", String.valueOf(pendingComplaints),
                pendingComplaints > 0 ? YELLOW : GREEN);
        addInfoPair(body, "Total Leave Requests:", String.valueOf(totalLeaves));
        addInfoPair(body, "Active Leaves:", String.valueOf(activeLeaves),
                activeLeaves > 0 ? YELLOW : GREEN);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEmergencyCard() {
        JPanel card = createSectionCard("\u25A0  Emergency Contacts", new Color(231, 76, 60));
        JPanel body = new JPanel(new GridLayout(1, 3, 12, 0));
        body.setBackground(BG_INNER);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(buildContactMini("", "Chief Warden",
                "Dr. Ramesh Kumar", "+91 98765 43210", new Color(39, 174, 96)));
        body.add(buildContactMini("", "Security Office",
                "Main Gate Security", "+91 76543 21098", new Color(52, 152, 219)));
        body.add(buildContactMini("", "Medical Emergency",
                "Ambulance Service", "108", new Color(231, 76, 60)));

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildContactMini(String icon, String title, String name, String phone, Color accent) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(new Color(42, 60, 78));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel iconLbl = new JLabel(title);
        iconLbl.setFont(new Font("Arial", Font.BOLD, 13));
        iconLbl.setForeground(accent);
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(iconLbl);
        p.add(Box.createVerticalStrut(4));

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        nameLbl.setForeground(TEXT_WHITE);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(nameLbl);

        JLabel phoneLbl = new JLabel("Tel: " + phone);
        phoneLbl.setFont(new Font("Arial", Font.BOLD, 12));
        phoneLbl.setForeground(YELLOW);
        phoneLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(phoneLbl);

        return p;
    }

    // ---- Dashboard Helpers ----

    private JPanel createSectionCard(String title, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_INNER);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel header = new JLabel(title);
        header.setFont(new Font("Arial", Font.BOLD, 15));
        header.setForeground(accentColor);
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private void addInfoPair(JPanel grid, String label, String value) {
        addInfoPair(grid, label, value, TEXT_WHITE);
    }

    private void addInfoPair(JPanel grid, String label, String value, Color valueColor) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        grid.add(lbl);

        JLabel val = new JLabel(value != null ? value : "\u2014");
        val.setForeground(valueColor);
        val.setFont(new Font("Arial", Font.BOLD, 13));
        grid.add(val);
    }

    // ---- Edit Mode ----

    private void enterEditMode() {

        // Populate fields with current values
        nameField.setText(nameValue.getText());
        emailField.setText(emailValue.getText());
        phoneField.setText(phoneValue.getText());
        deptField.setText(deptValue.getText());
        yearField.setText(yearValue.getText());
        addressField.setText(addressValue.getText());

        // Swap labels → fields
        swapComponent(nameValue, nameField, 3);
        swapComponent(emailValue, emailField, 4);
        swapComponent(phoneValue, phoneField, 5);
        swapComponent(deptValue, deptField, 6);
        swapComponent(yearValue, yearField, 7);
        swapComponent(addressValue, addressField, 8);

        editBtn.setVisible(false);
        saveBtn.setVisible(true);
        cancelBtn.setVisible(true);

        formPanel.revalidate();
        formPanel.repaint();
    }

    private void exitEditMode() {

        // Swap fields → labels
        swapComponent(nameField, nameValue, 3);
        swapComponent(emailField, emailValue, 4);
        swapComponent(phoneField, phoneValue, 5);
        swapComponent(deptField, deptValue, 6);
        swapComponent(yearField, yearValue, 7);
        swapComponent(addressField, addressValue, 8);

        editBtn.setVisible(true);
        saveBtn.setVisible(false);
        cancelBtn.setVisible(false);

        formPanel.revalidate();
        formPanel.repaint();
    }

    private void saveChanges() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String dept = deptField.getText().trim();
        String yearStr = yearField.getText().trim();
        String address = addressField.getText().trim();

        // Validation
        if (name.isEmpty()) {
            ThemedDialog.showMessage(this, "Name cannot be empty.", "Validation Error", "warning");
            return;
        }

        if (!email.isEmpty() && (!email.contains("@") || !email.contains("."))) {
            ThemedDialog.showMessage(this, "Please enter a valid email address.", "Validation Error", "warning");
            return;
        }

        if (!phone.isEmpty() && !phone.matches("\\d{10}")) {
            ThemedDialog.showMessage(this, "Phone must be a 10-digit number.", "Validation Error", "warning");
            return;
        }

        int year = 0;
        if (!yearStr.isEmpty()) {
            try {
                year = Integer.parseInt(yearStr);
                if (year < 1 || year > 6) {
                    ThemedDialog.showMessage(this, "Year must be between 1 and 6.", "Validation Error", "warning");
                    return;
                }
            } catch (NumberFormatException e) {
                ThemedDialog.showMessage(this, "Year must be a valid number.", "Validation Error", "warning");
                return;
            }
        }

        // Update the student model
        student.setName(name);
        student.setEmail(email);
        student.setMobileNo(phone);
        student.setDepartment(dept);
        student.setYear(year);
        student.setAddress(address);

        // Persist to database
        boolean success = studentDAO.updateStudentProfile(student);

        if (success) {
            // Update display labels
            nameValue.setText(name);
            emailValue.setText(email);
            phoneValue.setText(phone);
            deptValue.setText(dept);
            yearValue.setText(year > 0 ? String.valueOf(year) : "");
            addressValue.setText(address);

            exitEditMode();
            ThemedDialog.showMessage(this, "Profile updated successfully!", "Success", "success");
        } else {
            ThemedDialog.showMessage(this, "Failed to update profile. Please check your database connection.",
                    "Database Error", "error");
        }
    }

    // ---- Helper Methods ----

    private void addLabel(String text, int row) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        formGbc.gridx = 0;
        formGbc.gridy = row;
        formGbc.weightx = 0;
        formPanel.add(label, formGbc);
    }

    private void addValueComponent(Component comp, int row) {
        formGbc.gridx = 1;
        formGbc.gridy = row;
        formGbc.weightx = 1.0;
        formPanel.add(comp, formGbc);
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }

    private JTextField createEditField(String text) {
        JTextField field = new JTextField(text, 20);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(250, 32));
        return field;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 36));
        return btn;
    }

    private void swapComponent(Component oldComp, Component newComp, int row) {
        formPanel.remove(oldComp);
        formGbc.gridx = 1;
        formGbc.gridy = row;
        formGbc.weightx = 1.0;
        formPanel.add(newComp, formGbc);
    }

    private String safeStr(String s) {
        return (s == null) ? "" : s;
    }

    /**
     * Refresh the panel with updated student data (e.g. after external changes).
     */
    public void refreshData(Student updatedStudent) {
        this.student = updatedStudent;
        nameValue.setText(safeStr(student.getName()));
        emailValue.setText(safeStr(student.getEmail()));
        phoneValue.setText(safeStr(student.getMobileNo()));
        deptValue.setText(safeStr(student.getDepartment()));
        yearValue.setText(student.getYear() > 0 ? String.valueOf(student.getYear()) : "");
        addressValue.setText(safeStr(student.getAddress()));
    }
}
