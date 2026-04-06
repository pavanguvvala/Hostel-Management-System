package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;

/**
 * Panel displaying emergency contact information.
 * Static data — no database needed.
 */
public class EmergencyPanel extends JPanel {

        // App theme colors
        private static final Color BG_DARK = new Color(37, 53, 70);
        private static final Color BG_INNER = new Color(48, 66, 84);
        private static final Color YELLOW = new Color(241, 196, 15);
        private static final Color TEXT_WHITE = Color.WHITE;
        private static final Color TEXT_MUTED = new Color(189, 195, 199);

        // Contact data: {title, name, phone, description}
        private static final String[][] CONTACTS = {
                        { "Chief Warden", "Dr. Ramesh Kumar", "+91 98765 43210",
                                        "Available Mon-Sat, 9 AM - 6 PM" },
                        { "Assistant Warden", "Mr. Suresh Reddy", "+91 87654 32109",
                                        "Available 24/7 for hostel-related emergencies" },
                        { "Security Office", "Main Gate Security", "+91 76543 21098",
                                        "24/7 security surveillance and assistance" },
                        { "Ambulance Service", "Emergency Medical", "108",
                                        "Free government ambulance - available 24/7" },
                        { "Nearby Hospital", "City General Hospital", "+91 65432 10987",
                                        "2 km from hostel - 24/7 emergency ward" },
                        { "Fire Station", "City Fire Department", "101",
                                        "Emergency fire services - 3 km from campus" },
                        { "Police Station", "Campus Police", "100",
                                        "Local police station - 1.5 km from hostel" }
        };

        public EmergencyPanel() {
                setLayout(new BorderLayout());
                setBackground(BG_DARK);
                setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
                buildUI();
        }

        private void buildUI() {
                // Title
                JLabel titleLabel = new JLabel("EMERGENCY CONTACTS", SwingConstants.CENTER);
                titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
                titleLabel.setForeground(new Color(231, 76, 60));
                titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

                JLabel subtitleLabel = new JLabel("Important numbers - save for emergencies", SwingConstants.CENTER);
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

                // Scrollable contact cards
                JPanel cardsPanel = new JPanel();
                cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
                cardsPanel.setBackground(BG_DARK);

                // Alternating accent colors
                Color[] accents = {
                                new Color(231, 76, 60), // red
                                new Color(46, 204, 113), // green
                                new Color(52, 152, 219), // blue
                                new Color(231, 76, 60), // red
                                new Color(155, 89, 182), // purple
                                new Color(243, 156, 18), // orange
                                new Color(52, 152, 219) // blue
                };

                for (int i = 0; i < CONTACTS.length; i++) {
                        cardsPanel.add(buildContactCard(CONTACTS[i], accents[i % accents.length]));
                        if (i < CONTACTS.length - 1) {
                                cardsPanel.add(Box.createVerticalStrut(10));
                        }
                }

                JScrollPane scrollPane = new JScrollPane(cardsPanel);
                scrollPane.setBorder(null);
                scrollPane.getViewport().setBackground(BG_DARK);
                scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
                scrollPane.getVerticalScrollBar().setUnitIncrement(16);
                add(scrollPane, BorderLayout.CENTER);
        }

        private JPanel buildContactCard(String[] contact, Color accentColor) {
                String title = contact[0];
                String name = contact[1];
                String phone = contact[2];
                String description = contact[3];

                JPanel card = new JPanel(new BorderLayout(12, 0));
                card.setBackground(BG_INNER);
                card.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(accentColor, 1),
                                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
                card.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Left: Accent bar (colored indicator)
                JPanel accentBar = new JPanel();
                accentBar.setBackground(accentColor);
                accentBar.setPreferredSize(new Dimension(6, 0));
                card.add(accentBar, BorderLayout.WEST);

                // Center: Details
                JPanel detailsPanel = new JPanel();
                detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
                detailsPanel.setBackground(BG_INNER);

                JLabel titleLbl = new JLabel(title);
                titleLbl.setFont(new Font("Arial", Font.BOLD, 14));
                titleLbl.setForeground(accentColor);
                titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                detailsPanel.add(titleLbl);

                JLabel nameLbl = new JLabel(name);
                nameLbl.setFont(new Font("Arial", Font.PLAIN, 13));
                nameLbl.setForeground(TEXT_WHITE);
                nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                detailsPanel.add(nameLbl);

                JLabel descLbl = new JLabel(description);
                descLbl.setFont(new Font("Arial", Font.ITALIC, 11));
                descLbl.setForeground(TEXT_MUTED);
                descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                detailsPanel.add(descLbl);

                card.add(detailsPanel, BorderLayout.CENTER);

                // Right: Phone number
                JLabel phoneLbl = new JLabel("Tel: " + phone);
                phoneLbl.setFont(new Font("Arial", Font.BOLD, 14));
                phoneLbl.setForeground(YELLOW);
                phoneLbl.setHorizontalAlignment(SwingConstants.RIGHT);
                phoneLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
                phoneLbl.setToolTipText("Phone: " + phone);
                card.add(phoneLbl, BorderLayout.EAST);

                return card;
        }
}
