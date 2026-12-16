
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeParseException;

public class SearchTrain extends JFrame {

    private JTextField fromField, toField, dateField;
    private JComboBox<String> passengerBox;

    private final Color BLUE = new Color(0, 65, 160);

    public SearchTrain() {

        setTitle("Train Ticket Reservation - Search Train");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(25);
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(540, 500));
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 35, 7, 35);

        JLabel heading = new JLabel(
                "SEARCH YOUR TRAIN", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(new Color(15, 35, 80));

        JLabel subtitle = new JLabel(
                "Find your journey with us!", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        fromField = new JTextField("Chennai Central (MAS)");
        toField = new JTextField("Coimbatore Junction (CBE)");

        dateField = new JTextField(
                LocalDate.now().plusDays(1)
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
        );

        passengerBox = new JComboBox<>(new String[]{
                "1 Passenger",
                "2 Passengers",
                "3 Passengers",
                "4 Passengers"
        });

        styleField(fromField);
        styleField(toField);
        styleField(dateField);

        passengerBox.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton searchButton = new JButton("SEARCH TRAINS");
        styleButton(searchButton);

        JButton backButton = new JButton("Back to Home");
        backButton.setFont(new Font("Arial", Font.BOLD, 13));
        backButton.setForeground(BLUE);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);

        gbc.gridy = 0;
        card.add(heading, gbc);

        gbc.gridy++;
        card.add(subtitle, gbc);

        gbc.gridy++;
        card.add(makeLabel("From Station"), gbc);

        gbc.gridy++;
        card.add(fromField, gbc);

        gbc.gridy++;
        card.add(makeLabel("To Station"), gbc);

        gbc.gridy++;
        card.add(toField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Journey Date (DD-MM-YYYY)"), gbc);

        gbc.gridy++;
        card.add(dateField, gbc);

        gbc.gridy++;
        card.add(makeLabel("Number of Passengers"), gbc);

        gbc.gridy++;
        card.add(passengerBox, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(18, 35, 8, 35);
        card.add(searchButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 35, 15, 35);
        card.add(backButton, gbc);

        background.add(card);
        add(background);

        searchButton.addActionListener(e -> searchTrain());
        backButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private JLabel makeLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(new Color(25, 40, 70));

        return label;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(400, 38));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(190, 200, 215)),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
    }

    private void styleButton(JButton button) {

        button.setBackground(new Color(0, 100, 220));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(400, 45));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // SEARCH TRAIN FUNCTION

    private void searchTrain() {

        String from = normalizeStation(fromField.getText());
        String to = normalizeStation(toField.getText());
        String date = dateField.getText().trim();

        int passengers = passengerBox.getSelectedIndex() + 1;

        if (from.isEmpty() || to.isEmpty() || date.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill From, To and Journey Date.");
            return;
        }

        if (from.equals(to)) {

            JOptionPane.showMessageDialog(this,
                    "From and To stations cannot be the same.");
            return;
        }

        // Current booking supports one passenger per booking.

        if (passengers != 1) {

            JOptionPane.showMessageDialog(this,
                    "Currently, please select 1 passenger for seat booking.");
            return;
        }

        LocalDate journeyDate;

        try {

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd-MM-uuuu")
                            .withResolverStyle(ResolverStyle.STRICT);

            journeyDate = LocalDate.parse(date, formatter);

            if (journeyDate.isBefore(LocalDate.now())) {

                JOptionPane.showMessageDialog(this,
                        "Journey date cannot be in the past.");
                return;
            }

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid date in DD-MM-YYYY format.");
            return;
        }

        String sql =
                "SELECT t.train_id, t.train_number, t.train_name, " +
                "sf.station_name AS from_station, " +
                "st.station_name AS to_station, t.fare, " +

                "(SELECT COUNT(*) FROM train_seats ts " +
                "WHERE ts.train_id = t.train_id " +
                "AND UPPER(TRIM(COALESCE(ts.seat_status,'AVAILABLE'))) = 'AVAILABLE' " +
                "AND NOT EXISTS (SELECT 1 FROM bookings b " +
                "WHERE b.train_id = ts.train_id " +
                "AND b.seat_id = ts.seat_id " +
                "AND b.journey_date = ? " +
                "AND UPPER(TRIM(COALESCE(b.booking_status,'CONFIRMED'))) = 'CONFIRMED')) " +
                "AS available_seats " +

                "FROM trains t " +
                "JOIN stations sf ON t.source_station = sf.station_id " +
                "JOIN stations st ON t.destination_station = st.station_id " +
                "WHERE sf.station_id = ? AND st.station_id = ? " +
                "ORDER BY t.train_number";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {

                JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                return;
            }

            int fromId = findStationId(con, from);
            int toId = findStationId(con, to);

            if (fromId == -1 || toId == -1) {

                JOptionPane.showMessageDialog(this,
                        "Station not found. Enter station name, city or code.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDate(1, java.sql.Date.valueOf(journeyDate));
                ps.setInt(2, fromId);
                ps.setInt(3, toId);

                try (ResultSet rs = ps.executeQuery()) {

                    DefaultTableModel model = new DefaultTableModel(
                            new String[]{
                                    "Train ID",
                                    "Train No.",
                                    "Train Name",
                                    "From",
                                    "To",
                                    "Available Seats",
                                    "Fare / Person",
                                    "Total Fare",
                                    "Raw Fare"
                            }, 0) {

                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };

                    while (rs.next()) {

                        int seats = rs.getInt("available_seats");
                        double fare = rs.getDouble("fare");

                        model.addRow(new Object[]{
                                rs.getInt("train_id"),
                                rs.getString("train_number"),
                                rs.getString("train_name"),
                                rs.getString("from_station"),
                                rs.getString("to_station"),
                                seats,
                                String.format("Rs. %.2f", fare),
                                String.format("Rs. %.2f", fare * passengers),
                                fare
                        });
                    }

                    if (model.getRowCount() == 0) {

                        JOptionPane.showMessageDialog(this,
                                "No trains found for the selected route.");
                        return;
                    }

                    showTrainResults(model, date);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage());
        }
    }

    // NORMALIZE STATION NAME, CITY AND CODE

    private String normalizeStation(String value) {

        if (value == null) {
            return "";
        }

        String result = value.trim().toLowerCase();

        result = result.replaceAll("\\s*\\([^)]*\\)", "");
        result = result.replaceAll("[^a-z0-9]", "");
        result = result.replaceAll("junction$", "");
        result = result.replaceAll("jn$", "");

        return result;
    }

    // FIND STATION ID FROM MYSQL

    private int findStationId(Connection con, String input)
            throws SQLException {

        String sql =
                "SELECT station_id, station_name, city, station_code " +
                "FROM stations";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String name =
                        normalizeStation(rs.getString("station_name"));

                String city =
                        normalizeStation(rs.getString("city"));

                String code =
                        normalizeStation(rs.getString("station_code"));

                if (input.equals(name)
                        || input.equals(city)
                        || input.equals(code)) {

                    return rs.getInt("station_id");
                }
            }
        }

        return -1;
    }

    // DISPLAY TRAIN SEARCH RESULTS

    private void showTrainResults(DefaultTableModel model, String date) {

        JFrame resultFrame = new JFrame("Available Trains");

        resultFrame.setSize(1050, 400);
        resultFrame.setLocationRelativeTo(this);
        resultFrame.setLayout(new BorderLayout());

        JTable table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        // Hide Raw Fare and Train ID columns.

        table.removeColumn(table.getColumnModel().getColumn(8));
        table.removeColumn(table.getColumnModel().getColumn(0));

        JButton selectButton = new JButton("SELECT TRAIN");
        styleButton(selectButton);

        selectButton.addActionListener(e -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(resultFrame,
                        "Please select a train.");
                return;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);

            int trainId = (int) model.getValueAt(modelRow, 0);

            String trainName =
                    (String) model.getValueAt(modelRow, 2);

            double fare =
                    (double) model.getValueAt(modelRow, 8);

            int availableSeats =
                    (int) model.getValueAt(modelRow, 5);

            if (availableSeats <= 0) {

                int choice = JOptionPane.showConfirmDialog(
                        resultFrame,
                        "No seats available. Would you like to join the Waiting List?",
                        "Waiting List",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {

                    resultFrame.dispose();

                    new SeatSelection(
                            trainId, trainName, date, fare
                    );
                }

                return;
            }

            resultFrame.dispose();

            new SeatSelection(
                    trainId, trainName, date, fare
            );
        });

        resultFrame.add(new JScrollPane(table), BorderLayout.CENTER);
        resultFrame.add(selectButton, BorderLayout.SOUTH);

        resultFrame.setVisible(true);
    }

    // BACKGROUND IMAGE WITH DARK OVERLAY

    class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        BackgroundPanel() {

            backgroundImage = new ImageIcon("train.jpg").getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            if (backgroundImage != null) {

                g2.drawImage(backgroundImage,
                        0, 0, getWidth(), getHeight(), this);
            }

            g2.setColor(new Color(0, 0, 30, 90));

            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }

    // ROUNDED WHITE FORM PANEL

    class RoundedPanel extends JPanel {

        private int radius;

        RoundedPanel(int radius) {

            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());

            g2.fill(new RoundRectangle2D.Double(
                    0, 0,
                    getWidth(), getHeight(),
                    radius, radius
            ));

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // MAIN METHOD

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new SearchTrain());
    }
}
