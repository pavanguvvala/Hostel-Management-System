package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Calendar;

/**
 * Date picker for leave request dates (current/future dates).
 * Based on DateChooser but with appropriate year range for leave dates.
 */
public class LeaveDateChooser extends JPanel {

    private JComboBox<String> dayBox, monthBox, yearBox;
    private JButton calendarBtn;
    private JTextField displayField;

    private static final String[] MONTHS = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    public LeaveDateChooser() {
        setLayout(new BorderLayout(5, 0));
        setBackground(new Color(44, 62, 80));

        displayField = new JTextField(12);
        displayField.setFont(new Font("Arial", Font.PLAIN, 14));
        displayField.setEditable(false);
        displayField.setText("Select Date");
        add(displayField, BorderLayout.CENTER);

        calendarBtn = new JButton("...");
        calendarBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        calendarBtn.setFocusPainted(false);
        calendarBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calendarBtn.setBackground(new Color(52, 152, 219));
        calendarBtn.setForeground(Color.WHITE);
        calendarBtn.setPreferredSize(new Dimension(45, 30));
        add(calendarBtn, BorderLayout.EAST);

        calendarBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showCalendarPopup();
            }
        });
    }

    private void showCalendarPopup() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Select Date", true);
        dialog.setSize(380, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(44, 62, 80));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel titleLbl = new JLabel("Select Date", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        titleLbl.setForeground(new Color(46, 204, 113));
        mainPanel.add(titleLbl, BorderLayout.NORTH);

        // Selectors panel
        JPanel selectorPanel = new JPanel(new GridBagLayout());
        selectorPanel.setBackground(new Color(44, 62, 80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Year (2024 to 2028)
        JLabel yearLbl = new JLabel("Year:");
        yearLbl.setForeground(Color.WHITE);
        yearLbl.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 0;
        selectorPanel.add(yearLbl, gbc);

        String[] years = new String[5];
        for (int i = 0; i < 5; i++) {
            years[i] = String.valueOf(2024 + i);
        }
        yearBox = new JComboBox<>(years);
        yearBox.setFont(new Font("Arial", Font.PLAIN, 13));
        // Default to current year
        Calendar now = Calendar.getInstance();
        yearBox.setSelectedItem(String.valueOf(now.get(Calendar.YEAR)));
        gbc.gridx = 1;
        gbc.gridy = 0;
        selectorPanel.add(yearBox, gbc);

        // Month
        JLabel monthLbl = new JLabel("Month:");
        monthLbl.setForeground(Color.WHITE);
        monthLbl.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 1;
        selectorPanel.add(monthLbl, gbc);

        monthBox = new JComboBox<>(MONTHS);
        monthBox.setFont(new Font("Arial", Font.PLAIN, 13));
        monthBox.setSelectedIndex(now.get(Calendar.MONTH));
        gbc.gridx = 1;
        gbc.gridy = 1;
        selectorPanel.add(monthBox, gbc);

        // Day
        JLabel dayLbl = new JLabel("Day:");
        dayLbl.setForeground(Color.WHITE);
        dayLbl.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 0;
        gbc.gridy = 2;
        selectorPanel.add(dayLbl, gbc);

        dayBox = new JComboBox<>();
        dayBox.setFont(new Font("Arial", Font.PLAIN, 13));
        updateDays();
        dayBox.setSelectedItem(String.valueOf(now.get(Calendar.DAY_OF_MONTH)));
        gbc.gridx = 1;
        gbc.gridy = 2;
        selectorPanel.add(dayBox, gbc);

        // Update days when month/year changes
        monthBox.addActionListener(e -> updateDays());
        yearBox.addActionListener(e -> updateDays());

        mainPanel.add(selectorPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setBackground(new Color(44, 62, 80));

        JButton okBtn = new JButton("SELECT");
        okBtn.setFont(new Font("Arial", Font.BOLD, 13));
        okBtn.setBackground(new Color(46, 204, 113));
        okBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        okBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okBtn.setPreferredSize(new Dimension(100, 32));
        btnPanel.add(okBtn);

        JButton cancelBtn = new JButton("CANCEL");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(100, 32));
        btnPanel.add(cancelBtn);

        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);

        okBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String day = (String) dayBox.getSelectedItem();
                int monthIdx = monthBox.getSelectedIndex() + 1;
                String year = (String) yearBox.getSelectedItem();
                String dateStr = String.format("%02d/%02d/%s", Integer.parseInt(day), monthIdx, year);
                displayField.setText(dateStr);
                dialog.dispose();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void updateDays() {
        if (monthBox == null || yearBox == null || dayBox == null)
            return;

        int month = monthBox.getSelectedIndex();
        int year = Integer.parseInt((String) yearBox.getSelectedItem());

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        String prevDay = (String) dayBox.getSelectedItem();
        dayBox.removeAllItems();
        for (int i = 1; i <= maxDay; i++) {
            dayBox.addItem(String.valueOf(i));
        }

        if (prevDay != null) {
            int prev = Integer.parseInt(prevDay);
            if (prev <= maxDay) {
                dayBox.setSelectedItem(prevDay);
            }
        }
    }

    public String getSelectedDate() {
        String text = displayField.getText();
        if (text.equals("Select Date"))
            return "";
        return text;
    }

    public boolean isDateSelected() {
        return !displayField.getText().equals("Select Date");
    }

    /**
     * Reset the display field to default placeholder.
     */
    public void reset() {
        displayField.setText("Select Date");
    }
}
