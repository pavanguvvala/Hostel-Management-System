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
 * Panel displaying student gate entry/exit logs in a styled table.
 */
public class EntryLogPanel extends JPanel {

    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(189, 195, 199);

    private Student student;
    private EntryLogDAO entryLogDAO;

    public EntryLogPanel(Student student) {
        this.student = student;
        this.entryLogDAO = new EntryLogDAO();

        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("GATE ENTRY LOG", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        JLabel subtitleLabel = new JLabel("Your recent hostel gate entry & exit records", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Table card
        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(BG_INNER);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        JLabel tableHeader = new JLabel("Recent Entries (Latest First)");
        tableHeader.setFont(new Font("Arial", Font.BOLD, 15));
        tableHeader.setForeground(GREEN);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        // Table
        String[] columns = { "S.No", "Exit Time", "Entry Time", "Duration" };
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<EntryLog> logs = entryLogDAO.getLogsByStudent(student.getRollNo());
        int count = 1;
        for (EntryLog log : logs) {
            String duration = calculateDuration(log.getEntryTime(), log.getExitTime());
            tableModel.addRow(new Object[] {
                    String.valueOf(count++),
                    log.getExitTime(),
                    log.getEntryTime(),
                    duration
            });
        }

        JTable table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(34);
        table.setBackground(BG_INNER);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(new Color(80, 110, 140));
        table.setShowGrid(true);
        table.setFocusable(false);
        table.setSelectionBackground(new Color(60, 80, 105));

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));

        // Cell renderer with alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? BG_INNER : new Color(42, 60, 78));
                c.setForeground(TEXT_WHITE);
                setHorizontalAlignment(column == 0 ? JLabel.CENTER : JLabel.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                // Highlight duration column
                if (column == 3) {
                    c.setForeground(new Color(46, 204, 113));
                    setFont(new Font("Arial", Font.BOLD, 12));
                }
                return c;
            }
        });

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(80, 110, 140), 1));
        tableScroll.getViewport().setBackground(BG_INNER);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Summary at bottom
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        summaryPanel.setBackground(BG_INNER);

        JLabel totalLabel = new JLabel("Total Records: " + logs.size());
        totalLabel.setFont(new Font("Arial", Font.BOLD, 12));
        totalLabel.setForeground(TEXT_MUTED);
        summaryPanel.add(totalLabel);

        tableCard.add(summaryPanel, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);
    }

    /**
     * Calculates a simple approximate duration string from entry/exit time strings.
     */
    private String calculateDuration(String entry, String exit) {
        try {
            // Parse hours from "dd/MM/yyyy hh:mm AM/PM"
            String entryTime = entry.substring(entry.indexOf("  ") + 2).trim();
            String exitTime = exit.substring(exit.indexOf("  ") + 2).trim();

            int entryHour = parseHour(entryTime);
            int exitHour = parseHour(exitTime);

            int diff = exitHour - entryHour;
            if (diff < 0)
                diff += 24;
            return diff + " hrs";
        } catch (Exception e) {
            return "—";
        }
    }

    private int parseHour(String timeStr) {
        // Format: "08:15 AM" or "05:30 PM"
        String[] parts = timeStr.split(":");
        int hour = Integer.parseInt(parts[0].trim());
        boolean isPM = timeStr.toUpperCase().contains("PM");
        if (isPM && hour != 12)
            hour += 12;
        if (!isPM && hour == 12)
            hour = 0;
        return hour;
    }
}
