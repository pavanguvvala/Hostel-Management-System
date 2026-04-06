package hostel.ui;

import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;

/**
 * Panel displaying the weekly mess menu timetable.
 * Highlights today's menu automatically.
 */
public class MessMenuPanel extends JPanel {

        // App theme colors
        private static final Color BG_DARK = new Color(37, 53, 70);
        private static final Color BG_INNER = new Color(48, 66, 84);
        private static final Color GREEN = new Color(46, 204, 113);
        private static final Color YELLOW = new Color(241, 196, 15);
        private static final Color TEXT_WHITE = Color.WHITE;
        private static final Color TEXT_MUTED = new Color(189, 195, 199);

        // Hardcoded weekly mess timetable: [day][0=breakfast, 1=lunch, 2=snacks,
        // 3=dinner]
        private static final String[][] WEEKLY_MENU = {
                        // Monday
                        { "Idli, Sambar, Chutney, Tea",
                                        "Rice, Dal, Aloo Gobi, Roti, Curd",
                                        "Samosa, Tea",
                                        "Chapati, Paneer Butter Masala, Rice, Dal Fry" },
                        // Tuesday
                        { "Poha, Boiled Eggs, Juice",
                                        "Rice, Rajma, Mixed Veg, Roti, Salad",
                                        "Bread Pakora, Coffee",
                                        "Chapati, Chole, Jeera Rice, Raita" },
                        // Wednesday
                        { "Paratha, Curd, Butter, Tea",
                                        "Rice, Sambar, Bhindi Fry, Roti, Buttermilk",
                                        "Vada Pav, Tea",
                                        "Chapati, Egg Curry / Mushroom, Rice, Dal Tadka" },
                        // Thursday
                        { "Upma, Coconut Chutney, Banana, Tea",
                                        "Rice, Dal Makhani, Cabbage Sabzi, Roti, Pickle",
                                        "Biscuits, Milk",
                                        "Chapati, Chicken Curry / Soya Chunks, Rice, Salad" },
                        // Friday
                        { "Bread Toast, Omelette / Jam, Juice",
                                        "Rice, Kadhi Pakora, Tawa Sabzi, Roti, Curd",
                                        "Pav Bhaji, Lemonade",
                                        "Chapati, Fish Fry / Palak Paneer, Fried Rice, Dal" },
                        // Saturday
                        { "Dosa, Sambar, Chutney, Coffee",
                                        "Veg Biryani / Chicken Biryani, Raita, Salad",
                                        "Sandwich, Cold Coffee",
                                        "Chapati, Mix Veg, Dal Fry, Rice, Ice Cream" },
                        // Sunday
                        { "Chole Bhature, Lassi",
                                        "Special Thali — Paneer / Non-Veg, Rice, Roti, Sweet, Salad",
                                        "Pasta, Juice",
                                        "Chapati, Butter Chicken / Dal Palak, Jeera Rice, Gulab Jamun" }
        };

        private static final String[] DAY_NAMES = {
                        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
        };

        private static final String[] MEAL_NAMES = {
                        "\u25A0  Breakfast", "\u25A0  Lunch", "\u25A0  Snacks", "\u25A0  Dinner"
        };

        private static final Color[] MEAL_COLORS = {
                        new Color(243, 156, 18), // Breakfast — orange
                        new Color(39, 174, 96), // Lunch — green
                        new Color(155, 89, 182), // Snacks — purple
                        new Color(52, 152, 219) // Dinner — blue
        };

        public MessMenuPanel() {
                setLayout(new BorderLayout());
                setBackground(BG_DARK);
                setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
                buildUI();
        }

        private void buildUI() {
                DayOfWeek today = LocalDate.now().getDayOfWeek();
                int todayIndex = today.getValue() - 1; // 0=Monday

                // Title
                JLabel titleLabel = new JLabel("MESS MENU - WEEKLY TIMETABLE", SwingConstants.CENTER);
                titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
                titleLabel.setForeground(GREEN);
                titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 3, 0));

                String todayFormatted = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
                JLabel dateLabel = new JLabel("Today: " + todayFormatted, SwingConstants.CENTER);
                dateLabel.setFont(new Font("Arial", Font.BOLD, 13));
                dateLabel.setForeground(YELLOW);
                dateLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 8, 0));

                JPanel headerPanel = new JPanel();
                headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
                headerPanel.setBackground(BG_DARK);
                titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                headerPanel.add(titleLabel);
                headerPanel.add(dateLabel);
                add(headerPanel, BorderLayout.NORTH);

                // Scrollable content
                JPanel contentPanel = new JPanel();
                contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
                contentPanel.setBackground(BG_DARK);
                contentPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

                for (int d = 0; d < 7; d++) {
                        boolean isToday = (d == todayIndex);
                        contentPanel.add(buildDayCard(DAY_NAMES[d], WEEKLY_MENU[d], isToday));
                        if (d < 6)
                                contentPanel.add(Box.createVerticalStrut(10));
                }

                JScrollPane scrollPane = new JScrollPane(contentPanel);
                scrollPane.setBorder(null);
                scrollPane.getViewport().setBackground(BG_DARK);
                scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
                scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
                scrollPane.getVerticalScrollBar().setUnitIncrement(16);

                // Auto-scroll to today's card
                SwingUtilities.invokeLater(() -> {
                        Component[] comps = contentPanel.getComponents();
                        int targetIndex = todayIndex * 2;
                        if (targetIndex < comps.length && comps[targetIndex] instanceof JComponent) {
                                ((JComponent) comps[targetIndex]).scrollRectToVisible(comps[targetIndex].getBounds());
                        }
                });

                add(scrollPane, BorderLayout.CENTER);
        }

        /**
         * Build a styled card for a single day showing all 4 meals.
         */
        private JPanel buildDayCard(String dayName, String[] meals, boolean isToday) {
                Color borderColor = isToday ? GREEN : new Color(80, 110, 140);
                Color headerBg = isToday ? new Color(39, 174, 96) : new Color(55, 75, 95);

                JPanel card = new JPanel(new BorderLayout(0, 0));
                card.setBackground(BG_INNER);
                card.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(borderColor, isToday ? 2 : 1),
                                BorderFactory.createEmptyBorder(0, 0, 10, 0)));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
                card.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Day name header
                String headerText = isToday ? "*  " + dayName + "  (TODAY)" : dayName;
                JLabel dayLabel = new JLabel(headerText, SwingConstants.CENTER);
                dayLabel.setFont(new Font("Arial", Font.BOLD, 15));
                dayLabel.setForeground(TEXT_WHITE);
                dayLabel.setOpaque(true);
                dayLabel.setBackground(headerBg);
                dayLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
                card.add(dayLabel, BorderLayout.NORTH);

                // Meals grid — 2 columns x 2 rows
                JPanel mealsGrid = new JPanel(new GridLayout(2, 2, 10, 6));
                mealsGrid.setBackground(BG_INNER);
                mealsGrid.setBorder(BorderFactory.createEmptyBorder(10, 12, 5, 12));

                for (int m = 0; m < 4; m++) {
                        mealsGrid.add(buildMealCell(MEAL_NAMES[m], meals[m], MEAL_COLORS[m]));
                }

                card.add(mealsGrid, BorderLayout.CENTER);
                return card;
        }

        /**
         * Build a single meal cell (e.g., Breakfast, Lunch).
         */
        private JPanel buildMealCell(String mealName, String items, Color accentColor) {
                JPanel cell = new JPanel(new BorderLayout(0, 4));
                cell.setBackground(BG_INNER);

                JLabel nameLabel = new JLabel(mealName);
                nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
                nameLabel.setForeground(accentColor);
                cell.add(nameLabel, BorderLayout.NORTH);

                JLabel itemsLabel = new JLabel("<html>" + items + "</html>");
                itemsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                itemsLabel.setForeground(TEXT_MUTED);
                itemsLabel.setVerticalAlignment(SwingConstants.TOP);
                cell.add(itemsLabel, BorderLayout.CENTER);

                return cell;
        }
}
