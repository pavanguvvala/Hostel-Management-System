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
 * Panel for submitting and viewing hostel complaints.
 */
public class ComplaintPanel extends JPanel {

    // App theme colors
    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color YELLOW = new Color(241, 196, 15);
    private static final Color TEXT_WHITE = Color.WHITE;

    private static final String[] COMPLAINT_TYPES = {
            "-- Select Type --", "Electrical", "Plumbing", "Cleaning", "Furniture", "Other"
    };

    private Student student;
    private ComplaintDAO complaintDAO;

    private JComboBox<String> typeDropdown;
    private JTextArea descriptionArea;
    private DefaultTableModel tableModel;

    public ComplaintPanel(Student student) {
        this.student = student;
        this.complaintDAO = new ComplaintDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("HOSTEL COMPLAINTS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Split: top = form, bottom = history
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG_DARK);

        // ===== COMPLAINT FORM =====
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(BG_INNER);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Form header
        JLabel formHeader = new JLabel("Submit a New Complaint");
        formHeader.setFont(new Font("Arial", Font.BOLD, 15));
        formHeader.setForeground(GREEN);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(formHeader, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(GREEN);
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 8, 8, 8);
        formCard.add(sep, gbc);

        // Complaint type
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 8, 6, 8);

        JLabel typeLabel = new JLabel("Complaint Type:");
        typeLabel.setForeground(TEXT_WHITE);
        typeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        formCard.add(typeLabel, gbc);

        typeDropdown = new JComboBox<>(COMPLAINT_TYPES);
        typeDropdown.setFont(new Font("Arial", Font.PLAIN, 14));
        typeDropdown.setPreferredSize(new Dimension(250, 32));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        formCard.add(typeDropdown, gbc);

        // Description
        JLabel descLabel = new JLabel("Description:");
        descLabel.setForeground(TEXT_WHITE);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(descLabel, gbc);

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 13));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(250, 80));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        formCard.add(descScroll, gbc);

        // Submit button
        JButton submitBtn = new JButton("SUBMIT COMPLAINT");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 13));
        submitBtn.setBackground(GREEN);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setPreferredSize(new Dimension(200, 36));
        submitBtn.addActionListener(e -> handleSubmit());

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(12, 8, 6, 8);
        formCard.add(submitBtn, gbc);

        mainContent.add(formCard);
        mainContent.add(Box.createVerticalStrut(15));

        // ===== COMPLAINT HISTORY =====
        JPanel historyCard = new JPanel(new BorderLayout(0, 8));
        historyCard.setBackground(BG_INNER);
        historyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        historyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        historyCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel historyHeader = new JLabel("Your Complaint History");
        historyHeader.setFont(new Font("Arial", Font.BOLD, 15));
        historyHeader.setForeground(GREEN);
        historyCard.add(historyHeader, BorderLayout.NORTH);

        // Table
        String[] columns = { "Type", "Description", "Status", "Submitted On" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 12));
        historyTable.setRowHeight(30);
        historyTable.setBackground(BG_INNER);
        historyTable.setForeground(TEXT_WHITE);
        historyTable.setGridColor(new Color(80, 110, 140));
        historyTable.setShowGrid(true);
        historyTable.setFocusable(false);
        historyTable.setSelectionBackground(new Color(60, 80, 105));

        // Header styling
        JTableHeader header = historyTable.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));

        // Cell renderer
        historyTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? BG_INNER : new Color(42, 60, 78));
                c.setForeground(TEXT_WHITE);
                setHorizontalAlignment(column == 2 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                // Color-code status
                if (column == 2 && value != null) {
                    String status = value.toString();
                    switch (status) {
                        case "SUBMITTED":
                            c.setForeground(YELLOW);
                            break;
                        case "IN_PROGRESS":
                            c.setForeground(new Color(52, 152, 219));
                            break;
                        case "RESOLVED":
                            c.setForeground(GREEN);
                            break;
                    }
                    setFont(new Font("Arial", Font.BOLD, 12));
                }
                return c;
            }
        });

        // Column widths
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(110);

        JScrollPane tableScroll = new JScrollPane(historyTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 140), 1));
        tableScroll.getViewport().setBackground(BG_INNER);
        historyCard.add(tableScroll, BorderLayout.CENTER);

        mainContent.add(historyCard);

        // Wrap in scroll pane
        JScrollPane mainScroll = new JScrollPane(mainContent);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(BG_DARK);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        // Load existing complaints
        refreshHistory();
    }

    private void handleSubmit() {
        int selectedIndex = typeDropdown.getSelectedIndex();
        if (selectedIndex <= 0) {
            ThemedDialog.showMessage(this, "Please select a complaint type.", "Validation Error", "warning");
            return;
        }

        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) {
            ThemedDialog.showMessage(this, "Please enter a description for your complaint.", "Validation Error",
                    "warning");
            return;
        }

        String type = (String) typeDropdown.getSelectedItem();
        Complaint complaint = new Complaint(student.getRollNo(), type, description);

        boolean success = complaintDAO.submitComplaint(complaint);
        if (success) {
            ThemedDialog.showMessage(this,
                    "Your complaint has been submitted successfully!\nComplaint ID: " + complaint.getId(),
                    "Complaint Submitted", "success");
            typeDropdown.setSelectedIndex(0);
            descriptionArea.setText("");
            refreshHistory();
        } else {
            ThemedDialog.showMessage(this, "Failed to submit complaint. Please try again.",
                    "Error", "error");
        }
    }

    private void refreshHistory() {
        tableModel.setRowCount(0);
        List<Complaint> complaints = complaintDAO.getComplaintsByStudent(student.getRollNo());
        for (Complaint c : complaints) {
            tableModel.addRow(new Object[] {
                    c.getType(),
                    c.getDescription().length() > 40 ? c.getDescription().substring(0, 40) + "..." : c.getDescription(),
                    c.getStatus(),
                    c.getSubmittedOn()
            });
        }
    }
}
