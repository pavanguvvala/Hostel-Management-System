package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * Warden panel: View entry/exit logs (hardcoded sample data).
 */
public class WardenEntryLogPanel extends JPanel {

    private static final Color BG_DARK = new Color(37, 53, 70);
    private static final Color BG_INNER = new Color(48, 66, 84);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color TEXT_WHITE = Color.WHITE;

    public WardenEntryLogPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel titleLabel = new JLabel("ENTRY / EXIT LOGS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = { "S.No", "Roll No", "Student Name", "Exit Time", "Entry Time", "Date" };
        String[][] data = {
                { "1", "CS2101", "Aarav Sharma", "08:15 AM", "05:30 PM", "03/03/2026" },
                { "2", "CS2102", "Priya Patel", "07:50 AM", "09:45 PM", "03/03/2026" },
                { "3", "CS2103", "Rohan Gupta", "09:00 AM", "06:20 PM", "03/03/2026" },
                { "4", "EC2201", "Sneha Reddy", "06:30 AM", "08:00 PM", "03/03/2026" },
                { "5", "ME2301", "Vikram Singh", "08:00 AM", "04:15 PM", "03/03/2026" },
                { "6", "CS2101", "Aarav Sharma", "07:45 AM", "10:00 PM", "02/03/2026" },
                { "7", "CS2104", "Ananya Iyer", "08:30 AM", "06:45 PM", "02/03/2026" },
                { "8", "EC2202", "Karthik Nair", "09:15 AM", "07:30 PM", "02/03/2026" },
                { "9", "ME2302", "Divya Joshi", "07:00 AM", "05:00 PM", "02/03/2026" },
                { "10", "CS2102", "Priya Patel", "08:20 AM", "08:50 PM", "02/03/2026" },
                { "11", "CS2103", "Rohan Gupta", "06:45 AM", "09:30 PM", "01/03/2026" },
                { "12", "EC2201", "Sneha Reddy", "08:00 AM", "06:00 PM", "01/03/2026" },
                { "13", "ME2301", "Vikram Singh", "07:30 AM", "04:45 PM", "01/03/2026" },
                { "14", "CS2104", "Ananya Iyer", "09:00 AM", "07:15 PM", "01/03/2026" },
                { "15", "EC2202", "Karthik Nair", "08:45 AM", "08:00 PM", "01/03/2026" },
        };

        DefaultTableModel tableModel = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setBackground(BG_INNER);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(new Color(80, 110, 140));
        table.setShowGrid(true);
        table.setFocusable(false);
        table.setSelectionBackground(new Color(60, 80, 105));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_INNER : new Color(42, 60, 78));
                }
                c.setForeground(TEXT_WHITE);
                setHorizontalAlignment(column == 0 || column >= 3 ? JLabel.CENTER : JLabel.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

                // Green for exit (which is now column 3), yellow for entry (column 4)
                if (column == 3) {
                    c.setForeground(new Color(241, 196, 15));
                    setFont(new Font("Arial", Font.BOLD, 12));
                } else if (column == 4) {
                    c.setForeground(GREEN);
                    setFont(new Font("Arial", Font.BOLD, 12));
                }
                return c;
            }
        });

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(GREEN, 1));
        scrollPane.getViewport().setBackground(BG_INNER);
        add(scrollPane, BorderLayout.CENTER);

        // Info label
        JLabel infoLabel = new JLabel("Showing recent 15 gate entry/exit records", SwingConstants.CENTER);
        infoLabel.setForeground(new Color(189, 195, 199));
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(infoLabel, BorderLayout.SOUTH);
    }
}
