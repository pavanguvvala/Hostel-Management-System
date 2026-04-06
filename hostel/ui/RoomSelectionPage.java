package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class RoomSelectionPage extends JFrame {

    private Student student;
    private JRadioButton acBtn, nonAcBtn;
    private JPanel sharePanel;
    private ButtonGroup shareGroup;
    private JRadioButton share2Btn, share4Btn, share6Btn;
    private JPanel roomsDisplayPanel;
    private ButtonGroup roomGroup;
    private Room selectedRoom;
    private JLabel selectedRoomLabel;

    public RoomSelectionPage(Student student) {
        this.student = student;

        setTitle("Hostel Management System - Room Selection");
        setSize(920, 600);
        setMinimumSize(new Dimension(520, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        WindowState.applyTo(this);

        // Outer wrapper for centering (same pattern as all other pages)
        JPanel outerWrapper = new JPanel(new GridBagLayout());
        outerWrapper.setBackground(new Color(44, 62, 80));

        // Main content card — fixed size, centered like other pages
        JPanel cardPanel = new JPanel(new BorderLayout(0, 0));
        cardPanel.setBackground(new Color(37, 53, 70));
        cardPanel.setPreferredSize(new Dimension(800, 600));
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));

        // ===== TITLE BAR with "FEE STRUCTURE" button =====
        // Title with FEE STRUCTURE button to the right
        JPanel titleBar = new JPanel(new GridBagLayout());
        titleBar.setBackground(new Color(37, 53, 70));
        titleBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        GridBagConstraints tbc = new GridBagConstraints();

        // Put a spacer on the left to balance the button
        tbc.gridx = 0;
        tbc.gridy = 0;
        tbc.weightx = 1.0;
        titleBar.add(Box.createHorizontalStrut(130), tbc);

        JLabel titleLabel = new JLabel("SELECT YOUR ROOM", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(46, 204, 113));
        tbc.gridx = 1;
        tbc.weightx = 0;
        titleBar.add(titleLabel, tbc);

        JButton feeBtn = new JButton("\u00A0 FEE STRUCTURE\u00A0");
        feeBtn.setFont(new Font("Arial", Font.BOLD, 12));
        feeBtn.setBackground(new Color(241, 196, 15));
        feeBtn.setForeground(new Color(44, 62, 80));
        feeBtn.setFocusPainted(false);
        feeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        feeBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(243, 156, 18), 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        feeBtn.addActionListener(e -> showFeeStructureDialog());

        tbc.gridx = 2;
        tbc.weightx = 1.0;
        tbc.anchor = GridBagConstraints.EAST;
        titleBar.add(feeBtn, tbc);

        cardPanel.add(titleBar, BorderLayout.NORTH);

        // ===== CONTENT PANEL using GridBagLayout for clean alignment =====
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(37, 53, 70));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.insets = new Insets(4, 10, 4, 10);

        // Room Type label
        JLabel typeLabel = new JLabel("Room Type:");
        typeLabel.setForeground(Color.WHITE);
        typeLabel.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridy = 0;
        gbc.insets = new Insets(4, 10, 2, 10);
        contentPanel.add(typeLabel, gbc);

        // Room Type radio buttons
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        typePanel.setBackground(new Color(37, 53, 70));

        ButtonGroup typeGroup = new ButtonGroup();
        acBtn = createTypeRadio("AC");
        nonAcBtn = createTypeRadio("Non-AC");
        typeGroup.add(acBtn);
        typeGroup.add(nonAcBtn);
        typePanel.add(acBtn);
        typePanel.add(Box.createHorizontalStrut(25));
        typePanel.add(nonAcBtn);
        gbc.gridy = 1;
        gbc.insets = new Insets(2, 10, 6, 10);
        contentPanel.add(typePanel, gbc);

        // Sharing Type label
        JLabel shareLabel = new JLabel("Sharing Type:");
        shareLabel.setForeground(Color.WHITE);
        shareLabel.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridy = 2;
        gbc.insets = new Insets(6, 10, 2, 10);
        contentPanel.add(shareLabel, gbc);

        // Sharing Type radio buttons
        sharePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sharePanel.setBackground(new Color(37, 53, 70));
        shareGroup = new ButtonGroup();
        share2Btn = createShareRadio("2 Share");
        share4Btn = createShareRadio("4 Share");
        share6Btn = createShareRadio("6 Share");
        gbc.gridy = 3;
        gbc.insets = new Insets(2, 10, 6, 10);
        contentPanel.add(sharePanel, gbc);

        // Available Rooms label
        JLabel roomsLabel = new JLabel("Available Rooms (click to select):");
        roomsLabel.setForeground(Color.WHITE);
        roomsLabel.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridy = 4;
        gbc.insets = new Insets(6, 10, 4, 10);
        contentPanel.add(roomsLabel, gbc);

        // Available Rooms display area — uses a panel that wraps and scrolls
        roomsDisplayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8)) {
            @Override
            public Dimension getPreferredSize() {
                // Calculate wrapped height based on parent viewport width
                Container parent = getParent();
                int width = (parent != null) ? parent.getWidth() : getWidth();
                if (width <= 0)
                    width = 600;
                Insets ins = getInsets();
                int availW = width - ins.left - ins.right;
                int x = 0, y = 0, rowH = 0;
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    if (x > 0 && x + d.width > availW) {
                        y += rowH + 8;
                        x = 0;
                        rowH = 0;
                    }
                    x += d.width + 8;
                    rowH = Math.max(rowH, d.height);
                }
                y += rowH + ins.top + ins.bottom + 8;
                return new Dimension(width, y);
            }
        };
        roomsDisplayPanel.setBackground(new Color(48, 66, 84));
        roomsDisplayPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 110, 140), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel placeholderLbl = new JLabel("  Select room type and sharing to see available rooms  ");
        placeholderLbl.setForeground(new Color(150, 160, 170));
        placeholderLbl.setFont(new Font("Arial", Font.ITALIC, 12));
        roomsDisplayPanel.add(placeholderLbl);

        JScrollPane roomsScroll = new JScrollPane(roomsDisplayPanel);
        roomsScroll.setPreferredSize(new Dimension(100, 170));
        roomsScroll.setMinimumSize(new Dimension(100, 120));
        roomsScroll.setBorder(null);
        roomsScroll.getViewport().setBackground(new Color(48, 66, 84));
        roomsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        roomsScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        // Ensure the wrap panel recalculates when viewport resizes
        roomsScroll.getViewport().addChangeListener(e -> {
            roomsDisplayPanel.revalidate();
        });
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(2, 10, 4, 10);
        contentPanel.add(roomsScroll, gbc);

        // Reset fill/weight for remaining rows
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Selected room display
        selectedRoomLabel = new JLabel(" ");
        selectedRoomLabel.setForeground(new Color(46, 204, 113));
        selectedRoomLabel.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 10, 4, 10);
        contentPanel.add(selectedRoomLabel, gbc);

        // Buttons — centered like other pages
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setBackground(new Color(37, 53, 70));

        JButton proceedBtn = new JButton("PROCEED");
        proceedBtn.setFont(new Font("Arial", Font.BOLD, 14));
        proceedBtn.setBackground(new Color(46, 204, 113));
        proceedBtn.setForeground(Color.WHITE);
        proceedBtn.setFocusPainted(false);
        proceedBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        proceedBtn.setPreferredSize(new Dimension(130, 35));
        btnPanel.add(proceedBtn);

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(130, 35));
        btnPanel.add(backBtn);

        gbc.gridy = 7;
        gbc.insets = new Insets(8, 10, 4, 10);
        contentPanel.add(btnPanel, gbc);

        cardPanel.add(contentPanel, BorderLayout.CENTER);

        // Add card to outer wrapper (same as all other pages — no fill/weight stretch)
        outerWrapper.add(cardPanel);
        add(outerWrapper);

        // ===== Listeners =====
        acBtn.addActionListener(e -> {
            updateShareOptions("AC");
            clearRoomDisplay();
            selectedRoom = null;
            selectedRoomLabel.setText(" ");
        });
        nonAcBtn.addActionListener(e -> {
            updateShareOptions("Non-AC");
            clearRoomDisplay();
            selectedRoom = null;
            selectedRoomLabel.setText(" ");
        });

        ActionListener shareListener = e -> loadAvailableRooms();
        share2Btn.addActionListener(shareListener);
        share4Btn.addActionListener(shareListener);
        share6Btn.addActionListener(shareListener);

        proceedBtn.addActionListener(e -> handleProceed());
        backBtn.addActionListener(e -> {
            WindowState.saveFrom(this);
            dispose();
            new RegistrationPage();
        });

        setVisible(true);
    }

    // ===== Fee Structure Pop-up Dialog =====
    private void showFeeStructureDialog() {
        JDialog dialog = new JDialog(this, "Fee Structure", true);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(new Color(37, 53, 70));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel priceTitle = new JLabel("Room Pricing (Per Year)", SwingConstants.CENTER);
        priceTitle.setFont(new Font("Arial", Font.BOLD, 16));
        priceTitle.setForeground(new Color(241, 196, 15));
        mainPanel.add(priceTitle, BorderLayout.NORTH);

        // Pricing table
        String[] columns = { "Room Type", "Sharing", "Price (Rs.)" };
        String[][] data = {
                { "AC", "2 Share", "1,20,000" },
                { "AC", "4 Share", "90,000" },
                { "AC", "6 Share", "75,000" },
                { "Non-AC", "2 Share", "80,000" },
                { "Non-AC", "4 Share", "60,000" },
                { "Non-AC", "6 Share", "45,000" },
        };

        DefaultTableModel tableModel = new DefaultTableModel(data, columns) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable priceTable = new JTable(tableModel);
        priceTable.setFont(new Font("Arial", Font.PLAIN, 13));
        priceTable.setRowHeight(35);
        priceTable.setBackground(new Color(48, 66, 84));
        priceTable.setForeground(Color.WHITE);
        priceTable.setGridColor(new Color(46, 204, 113));
        priceTable.setShowGrid(true);
        priceTable.setShowHorizontalLines(true);
        priceTable.setShowVerticalLines(true);
        priceTable.setIntercellSpacing(new Dimension(1, 1));
        priceTable.setFocusable(false);
        priceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = priceTable.getTableHeader();
        header.setBackground(new Color(39, 174, 96));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBorder(BorderFactory.createLineBorder(new Color(34, 153, 84), 1));

        priceTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(46, 204, 113)));
                if (row < 3) {
                    c.setBackground(new Color(36, 68, 94));
                } else {
                    c.setBackground(new Color(48, 66, 84));
                }
                c.setForeground(Color.WHITE);
                if (column == 2) {
                    setFont(new Font("Arial", Font.BOLD, 13));
                    c.setForeground(new Color(241, 196, 15));
                }
                return c;
            }
        });

        JScrollPane tableScroll = new JScrollPane(priceTable);
        tableScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                BorderFactory.createLineBorder(new Color(37, 53, 70), 2)));
        tableScroll.getViewport().setBackground(new Color(48, 66, 84));
        mainPanel.add(tableScroll, BorderLayout.CENTER);

        JButton closeBtn = new JButton("CLOSE");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 13));
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(120, 35));
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel closeBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        closeBtnPanel.setBackground(new Color(37, 53, 70));
        closeBtnPanel.add(closeBtn);
        mainPanel.add(closeBtnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    private JRadioButton createTypeRadio(String text) {
        JRadioButton btn = new JRadioButton(text);
        btn.setForeground(new Color(241, 196, 15));
        btn.setBackground(new Color(37, 53, 70));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private JRadioButton createShareRadio(String text) {
        JRadioButton btn = new JRadioButton(text);
        btn.setForeground(new Color(241, 196, 15));
        btn.setBackground(new Color(37, 53, 70));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setActionCommand(text);
        return btn;
    }

    private void updateShareOptions(String type) {
        sharePanel.removeAll();
        shareGroup = new ButtonGroup();
        shareGroup.add(share2Btn);
        shareGroup.add(share4Btn);
        shareGroup.add(share6Btn);
        sharePanel.add(share2Btn);
        sharePanel.add(Box.createHorizontalStrut(15));
        sharePanel.add(share4Btn);
        sharePanel.add(Box.createHorizontalStrut(15));
        sharePanel.add(share6Btn);
        shareGroup.clearSelection();
        sharePanel.revalidate();
        sharePanel.repaint();
    }

    private void clearRoomDisplay() {
        roomsDisplayPanel.removeAll();
        JLabel lbl = new JLabel("  Select sharing type to see available rooms  ");
        lbl.setForeground(new Color(150, 160, 170));
        lbl.setFont(new Font("Arial", Font.ITALIC, 12));
        roomsDisplayPanel.add(lbl);
        roomsDisplayPanel.revalidate();
        roomsDisplayPanel.repaint();
    }

    private void loadAvailableRooms() {
        String type = acBtn.isSelected() ? "AC" : (nonAcBtn.isSelected() ? "Non-AC" : null);
        String share = null;
        if (share2Btn.isSelected())
            share = "2 Share";
        else if (share4Btn.isSelected())
            share = "4 Share";
        else if (share6Btn.isSelected())
            share = "6 Share";
        if (type == null || share == null)
            return;

        selectedRoom = null;
        selectedRoomLabel.setText(" ");
        roomsDisplayPanel.removeAll();
        roomGroup = new ButtonGroup();

        List<Room> available = new StudentDAO().getAvailableRoomsByTypeAndShare(type, share);

        if (available.isEmpty()) {
            JLabel noLbl = new JLabel("  No rooms available for this selection.  ");
            noLbl.setForeground(new Color(231, 76, 60));
            noLbl.setFont(new Font("Arial", Font.BOLD, 13));
            roomsDisplayPanel.add(noLbl);
        } else {
            for (Room room : available) {
                JToggleButton roomBtn = new JToggleButton("Room " + room.getRoomNo());
                roomBtn.setFont(new Font("Arial", Font.BOLD, 12));
                roomBtn.setPreferredSize(new Dimension(95, 40));
                roomBtn.setBackground(new Color(60, 82, 105));
                roomBtn.setForeground(Color.WHITE);
                roomBtn.setFocusPainted(false);
                roomBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                roomBtn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(100, 140, 170), 1),
                        BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                roomGroup.add(roomBtn);

                final Room clickedRoom = room;
                roomBtn.addActionListener(e -> {
                    selectedRoom = clickedRoom;
                    selectedRoomLabel.setText("Selected: Room " + room.getRoomNo() +
                            " (Floor " + room.getFloorNo() + ")  |  Price: Rs. " +
                            String.format("%,d", DataStore.getPrice(room.getType(), room.getShareType())) + "/yr");
                    for (Component comp : roomsDisplayPanel.getComponents()) {
                        if (comp instanceof JToggleButton) {
                            JToggleButton tb = (JToggleButton) comp;
                            tb.setBackground(tb == roomBtn ? new Color(46, 204, 113) : new Color(60, 82, 105));
                        }
                    }
                });
                roomsDisplayPanel.add(roomBtn);
            }
        }
        roomsDisplayPanel.revalidate();
        roomsDisplayPanel.repaint();
    }

    private void handleProceed() {
        if (!acBtn.isSelected() && !nonAcBtn.isSelected()) {
            ThemedDialog.showMessage(this, "Please select a Room Type (AC / Non-AC).", "Selection Required",
                    "warning");
            return;
        }
        if (!share2Btn.isSelected() && !share4Btn.isSelected() && !share6Btn.isSelected()) {
            ThemedDialog.showMessage(this, "Please select a Sharing Type.", "Selection Required",
                    "warning");
            return;
        }
        if (selectedRoom == null) {
            ThemedDialog.showMessage(this, "Please click on an available room to select it.", "Room Not Selected",
                    "warning");
            return;
        }

        student.setRoomType(selectedRoom.getType());
        student.setShareType(selectedRoom.getShareType());
        student.setRoomNo(selectedRoom.getRoomNo());
        student.setFloorNo(selectedRoom.getFloorNo());

        WindowState.saveFrom(this);
        dispose();
        new TermsPage(student);
    }
}
