import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RestaurantApp extends JFrame {

    private static final Color BG_MAIN = new Color(252, 243, 236);
    private static final Color BG_PRIMARY = new Color(255, 140, 80);
    private static final Color BG_TAB = new Color(248, 229, 212);
    private static final Color FG_TEXT_DARK = new Color(45, 32, 22);
    private static final Color FG_TEXT_LIGHT = Color.WHITE;
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_BORDER = new Color(234, 218, 204);

    private final JButton customerTab;
    private final JButton adminTab;
    private final JPanel contentPanel;

    private JPanel adminDashboardPanel;
    private JLabel totalRestaurantsLabel;
    private JLabel totalBookingsLabel;
    private JLabel pendingBookingsLabel;
    private JLabel confirmedBookingsLabel;
    private JTable recentBookingsTable;

    private JComboBox<Restaurant> customerRestaurantBox;
    private JTextField customerNameField;
    private JSpinner guestsSpinner;
    private JTextField bookingTimeField;
    private JTable customerBookingsTable;

    private final List<Restaurant> restaurants = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public RestaurantApp() {
        setTitle("Restaurant Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_MAIN);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        JPanel header = new JPanel();
        header.setBackground(BG_MAIN);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Restaurant Booking System", SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(FG_TEXT_DARK);

        JLabel subtitle = new JLabel("Discover amazing restaurants and book your perfect table with ease", SwingConstants.CENTER);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(96, 82, 70));

        JButton sampleBtn = new JButton("Initialize Sample Data");
        sampleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sampleBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sampleBtn.setBackground(BG_PRIMARY);
        sampleBtn.setForeground(FG_TEXT_LIGHT);
        sampleBtn.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        sampleBtn.setFocusPainted(false);
        sampleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        header.add(Box.createVerticalStrut(20));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(18));
        header.add(sampleBtn);
        header.add(Box.createVerticalStrut(18));

        JPanel tabBarWrapper = new JPanel();
        tabBarWrapper.setBackground(BG_MAIN);
        tabBarWrapper.setBorder(BorderFactory.createEmptyBorder(0, 280, 16, 280));
        JPanel tabBar = new JPanel(new GridLayout(1, 2));
        tabBar.setBackground(BG_TAB);
        tabBar.setBorder(BorderFactory.createLineBorder(new Color(240, 210, 190), 1, true));

        customerTab = new JButton("Customer Booking");
        adminTab = new JButton("Admin Dashboard");

        configureTabButton(customerTab, true);
        configureTabButton(adminTab, false);

        tabBar.add(customerTab);
        tabBar.add(adminTab);
        tabBarWrapper.add(tabBar);

        header.add(tabBarWrapper);

        add(header, BorderLayout.NORTH);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_MAIN);
        add(contentPanel, BorderLayout.CENTER);

        buildAdminDashboardPanel();
        buildCustomerPanel();

        showCustomerPanel();

        customerTab.addActionListener(e -> {
            setActiveTab(true);
            showCustomerPanel();
        });

        adminTab.addActionListener(e -> {
            setActiveTab(false);
            showAdminDashboard();
        });

        sampleBtn.addActionListener(e -> {
            initializeSampleData();
            showAdminDashboard();
            JOptionPane.showMessageDialog(
                    this,
                    "Sample restaurants and bookings initialized.",
                    "Sample Data",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });
    }

    private void configureTabButton(JButton btn, boolean selected) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (selected) {
            btn.setBackground(Color.WHITE);
            btn.setForeground(FG_TEXT_DARK);
        } else {
            btn.setBackground(BG_TAB);
            btn.setForeground(new Color(120, 100, 90));
        }
    }

    private void setActiveTab(boolean customerSelected) {
        configureTabButton(customerTab, customerSelected);
        configureTabButton(adminTab, !customerSelected);
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(120, 100, 90));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(FG_TEXT_DARK);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(titleLabel);
        left.add(Box.createVerticalStrut(6));
        left.add(valueLabel);

        JPanel accentDot = new JPanel();
        accentDot.setPreferredSize(new Dimension(14, 14));
        accentDot.setMaximumSize(new Dimension(14, 14));
        accentDot.setBackground(accent);
        accentDot.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        accentDot.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(accentDot);
        right.add(Box.createVerticalGlue());

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    private void buildAdminDashboardPanel() {
        adminDashboardPanel = new JPanel();
        adminDashboardPanel.setBackground(BG_MAIN);
        adminDashboardPanel.setLayout(new BorderLayout());
        adminDashboardPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 30, 40));

        JLabel head = new JLabel("Admin Dashboard");
        head.setFont(new Font("Segoe UI", Font.BOLD, 22));
        head.setForeground(FG_TEXT_DARK);

        JButton addRestaurantButton = new JButton("Add Restaurant");
        addRestaurantButton.setBackground(BG_PRIMARY);
        addRestaurantButton.setForeground(FG_TEXT_LIGHT);
        addRestaurantButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addRestaurantButton.setFocusPainted(false);
        addRestaurantButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(head, BorderLayout.WEST);
        top.add(addRestaurantButton, BorderLayout.EAST);

        adminDashboardPanel.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 18, 0));
        cardsRow.setOpaque(false);

        totalRestaurantsLabel = new JLabel("0");
        totalBookingsLabel = new JLabel("0");
        pendingBookingsLabel = new JLabel("0");
        confirmedBookingsLabel = new JLabel("0");

        cardsRow.add(createCard("Total Restaurants", totalRestaurantsLabel, new Color(255, 153, 102)));
        cardsRow.add(createCard("Total Bookings", totalBookingsLabel, new Color(99, 179, 237)));
        cardsRow.add(createCard("Pending Bookings", pendingBookingsLabel, new Color(255, 204, 102)));
        cardsRow.add(createCard("Confirmed Bookings", confirmedBookingsLabel, new Color(129, 199, 132)));

        center.add(cardsRow, BorderLayout.NORTH);

        JPanel recentPanel = new JPanel(new BorderLayout());
        recentPanel.setBackground(CARD_BG);
        recentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 0, 0, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER),
                        BorderFactory.createEmptyBorder(14, 18, 18, 18)
                )
        ));

        JLabel recentHead = new JLabel("Recent Bookings");
        recentHead.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recentHead.setForeground(FG_TEXT_DARK);

        String[] columns = {"Time", "Customer", "Restaurant", "Guests", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentBookingsTable = new JTable(model);
        recentBookingsTable.setRowHeight(26);
        recentBookingsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recentBookingsTable.setForeground(FG_TEXT_DARK);
        recentBookingsTable.setGridColor(new Color(240, 225, 210));
        recentBookingsTable.getTableHeader().setReorderingAllowed(false);
        recentBookingsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        recentBookingsTable.getTableHeader().setBackground(new Color(250, 240, 230));

        JScrollPane scroll = new JScrollPane(recentBookingsTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        recentPanel.add(recentHead, BorderLayout.NORTH);
        recentPanel.add(scroll, BorderLayout.CENTER);

        JPanel recentWrapper = new JPanel();
        recentWrapper.setOpaque(false);
        recentWrapper.setLayout(new BorderLayout());
        recentWrapper.add(recentPanel, BorderLayout.CENTER);

        center.add(recentWrapper, BorderLayout.CENTER);

        adminDashboardPanel.add(center, BorderLayout.CENTER);

        addRestaurantButton.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter new restaurant name:");
            if (name != null) {
                name = name.trim();
                if (!name.isEmpty()) {
                    restaurants.add(new Restaurant(name));
                    refreshRestaurantCombo();
                    updateDashboardNumbers();
                    JOptionPane.showMessageDialog(this, "Restaurant \"" + name + "\" added.");
                }
            }
        });
    }

    private void buildCustomerPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 40, 30, 40));

        JLabel head = new JLabel("Customer Booking");
        head.setFont(new Font("Segoe UI", Font.BOLD, 22));
        head.setForeground(FG_TEXT_DARK);

        wrapper.add(head, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        JPanel formPanel = new JPanel();
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Customer Name");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameLabel.setForeground(FG_TEXT_DARK);

        JLabel restaurantLabel = new JLabel("Restaurant");
        restaurantLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        restaurantLabel.setForeground(FG_TEXT_DARK);

        JLabel guestsLabel = new JLabel("Guests");
        guestsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        guestsLabel.setForeground(FG_TEXT_DARK);

        JLabel timeLabel = new JLabel("Booking Time");
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        timeLabel.setForeground(FG_TEXT_DARK);

        customerNameField = new JTextField();
        customerRestaurantBox = new JComboBox<>();
        guestsSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        bookingTimeField = new JTextField("2025-11-27 20:00");

        JButton createBtn = new JButton("Create Booking");
        createBtn.setBackground(BG_PRIMARY);
        createBtn.setForeground(FG_TEXT_LIGHT);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setFocusPainted(false);
        createBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBackground(new Color(245, 230, 215));
        clearBtn.setForeground(FG_TEXT_DARK);
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0.2;
        formPanel.add(nameLabel, gc);
        gc.gridx = 1; gc.gridy = 0; gc.weightx = 0.8;
        formPanel.add(customerNameField, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0.2;
        formPanel.add(restaurantLabel, gc);
        gc.gridx = 1; gc.gridy = 1; gc.weightx = 0.8;
        formPanel.add(customerRestaurantBox, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0.2;
        formPanel.add(guestsLabel, gc);
        gc.gridx = 1; gc.gridy = 2; gc.weightx = 0.8;
        formPanel.add(guestsSpinner, gc);

        gc.gridx = 0; gc.gridy = 3; gc.weightx = 0.2;
        formPanel.add(timeLabel, gc);
        gc.gridx = 1; gc.gridy = 3; gc.weightx = 0.8;
        formPanel.add(bookingTimeField, gc);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(clearBtn);
        buttonRow.add(createBtn);

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2; gc.weightx = 1.0;
        formPanel.add(buttonRow, gc);

        center.add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CARD_BG);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 0, 0, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER),
                        BorderFactory.createEmptyBorder(14, 18, 18, 18)
                )
        ));

        JLabel tableHead = new JLabel("My Bookings");
        tableHead.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableHead.setForeground(FG_TEXT_DARK);

        String[] col = {"Time", "Restaurant", "Guests", "Status"};
        DefaultTableModel customerModel = new DefaultTableModel(col, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerBookingsTable = new JTable(customerModel);
        customerBookingsTable.setRowHeight(26);
        customerBookingsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        customerBookingsTable.setForeground(FG_TEXT_DARK);
        customerBookingsTable.setGridColor(new Color(240, 225, 210));
        customerBookingsTable.getTableHeader().setReorderingAllowed(false);
        customerBookingsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        customerBookingsTable.getTableHeader().setBackground(new Color(250, 240, 230));

        JScrollPane customerScroll = new JScrollPane(customerBookingsTable);
        customerScroll.setBorder(BorderFactory.createEmptyBorder());

        tablePanel.add(tableHead, BorderLayout.NORTH);
        tablePanel.add(customerScroll, BorderLayout.CENTER);

        center.add(tablePanel, BorderLayout.CENTER);

        wrapper.add(center, BorderLayout.CENTER);

        createBtn.addActionListener(e -> handleCreateBooking());
        clearBtn.addActionListener(e -> clearCustomerForm());

        contentPanel.add(wrapper, BorderLayout.CENTER);
    }

    private void showCustomerPanel() {
        contentPanel.removeAll();
        buildCustomerPanel();
        refreshRestaurantCombo();
        refreshCustomerBookingsTable();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showAdminDashboard() {
        contentPanel.removeAll();
        updateDashboardNumbers();
        refreshAdminRecentTable();
        contentPanel.add(adminDashboardPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void clearCustomerForm() {
        customerNameField.setText("");
        guestsSpinner.setValue(2);
        bookingTimeField.setText(LocalDateTime.now().plusHours(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    private void handleCreateBooking() {
        try {
            String name = customerNameField.getText().trim();
            Restaurant restaurant = (Restaurant) customerRestaurantBox.getSelectedItem();
            int guests = (Integer) guestsSpinner.getValue();
            String timeText = bookingTimeField.getText().trim();

            if (restaurant == null) {
                throw new BookingException("Please select a restaurant.");
            }
            if (name.isEmpty()) {
                throw new BookingException("Please enter customer name.");
            }
            if (guests <= 0) {
                throw new BookingException("Guests must be positive.");
            }
            if (timeText.isEmpty()) {
                throw new BookingException("Please enter booking time.");
            }

            LocalDateTime time = LocalDateTime.parse(timeText, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            String[] methods = {"Card", "UPI", "Cash"};
            String method = (String) JOptionPane.showInputDialog(
                    this,
                    "Select payment method",
                    "Payment",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    methods,
                    methods[0]
            );
            if (method == null) {
                return;
            }

            Booking booking = new Booking(name, restaurant, guests, time, BookingStatus.CONFIRMED);
            booking.paymentMethod = method;
            bookings.add(booking);

            refreshCustomerBookingsTable();
            updateDashboardNumbers();
            refreshAdminRecentTable();

            JOptionPane.showMessageDialog(this, "Booking created and payment recorded: " + method);
        } catch (BookingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date/time format. Use yyyy-MM-dd HH:mm", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initializeSampleData() {
        restaurants.clear();
        bookings.clear();

        Restaurant r1 = new Restaurant("HH Biryani Palace");
        Restaurant r2 = new Restaurant("Spice Hub");
        Restaurant r3 = new Restaurant("Coastal Treat");
        Restaurant r4 = new Restaurant("Urban Grill");

        restaurants.add(r1);
        restaurants.add(r2);
        restaurants.add(r3);
        restaurants.add(r4);

        LocalDateTime now = LocalDateTime.now();

        bookings.add(new Booking("Rohit", r1, 4, now.minusHours(2), BookingStatus.CONFIRMED));
        bookings.add(new Booking("Priya", r2, 2, now.minusHours(1), BookingStatus.PENDING));
        bookings.add(new Booking("Arjun", r3, 5, now.minusMinutes(30), BookingStatus.CONFIRMED));
        bookings.add(new Booking("Sneha", r4, 3, now.plusHours(3), BookingStatus.PENDING));

        refreshRestaurantCombo();
        refreshCustomerBookingsTable();
        updateDashboardNumbers();
        refreshAdminRecentTable();
    }

    private void refreshRestaurantCombo() {
        if (customerRestaurantBox == null) return;
        customerRestaurantBox.removeAllItems();
        for (Restaurant r : restaurants) {
            customerRestaurantBox.addItem(r);
        }
    }

    private void refreshCustomerBookingsTable() {
        if (customerBookingsTable == null) return;
        DefaultTableModel model = (DefaultTableModel) customerBookingsTable.getModel();
        model.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Booking b : bookings) {
            if (customerNameField.getText().trim().isEmpty()
                    || b.customerName.equalsIgnoreCase(customerNameField.getText().trim())) {
                model.addRow(new Object[]{
                        b.time.format(fmt),
                        b.restaurant.name,
                        b.guests,
                        b.status.toString()
                });
            }
        }
    }

    private void updateDashboardNumbers() {
        int totalR = restaurants.size();
        int totalB = bookings.size();
        int pending = 0;
        int confirmed = 0;
        for (Booking b : bookings) {
            if (b.status == BookingStatus.PENDING) pending++;
            if (b.status == BookingStatus.CONFIRMED) confirmed++;
        }
        totalRestaurantsLabel.setText(String.valueOf(totalR));
        totalBookingsLabel.setText(String.valueOf(totalB));
        pendingBookingsLabel.setText(String.valueOf(pending));
        confirmedBookingsLabel.setText(String.valueOf(confirmed));
    }

    private void refreshAdminRecentTable() {
        if (recentBookingsTable == null) return;
        DefaultTableModel model = (DefaultTableModel) recentBookingsTable.getModel();
        model.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        int start = Math.max(0, bookings.size() - 10);
        for (int i = bookings.size() - 1; i >= start; i--) {
            Booking b = bookings.get(i);
            model.addRow(new Object[]{
                    b.time.format(fmt),
                    b.customerName,
                    b.restaurant.name,
                    b.guests,
                    b.status.toString()
            });
        }
    }

    private static class Restaurant {
        private final String name;
        Restaurant(String name) { this.name = name; }
        public String toString() { return name; }
    }

    private enum BookingStatus {
        PENDING, CONFIRMED
    }

    private static class Booking {
        private final String customerName;
        private final Restaurant restaurant;
        private final int guests;
        private final LocalDateTime time;
        private BookingStatus status;
        private String paymentMethod;

        Booking(String customerName, Restaurant restaurant, int guests, LocalDateTime time, BookingStatus status) {
            this.customerName = customerName;
            this.restaurant = restaurant;
            this.guests = guests;
            this.time = time;
            this.status = status;
            this.paymentMethod = "Not Paid";
        }
    }

    private static class BookingException extends Exception {
        BookingException(String msg) { super(msg); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RestaurantApp app = new RestaurantApp();
            app.setVisible(true);
        });
    }
}
