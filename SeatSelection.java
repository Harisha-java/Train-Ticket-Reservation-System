
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class SeatSelection extends JFrame {

    private int trainId;
    private String trainName;
    private String journeyDate;
    private double fare;

    private JTable seatTable;
    private DefaultTableModel model;

    public SeatSelection(int trainId, String trainName,
                         String journeyDate, double fare) {

        this.trainId = trainId;
        this.trainName = trainName;
        this.journeyDate = journeyDate;
        this.fare = fare;

        setTitle("Train Ticket Reservation - Seat Selection");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel heading = new JLabel(
                "SELECT YOUR SEAT", SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(20, 55, 110));

        JLabel details = new JLabel(
                "<html><center>" + trainName
                        + "<br>Journey Date: " + journeyDate
                        + "<br>Fare: Rs. " + fare
                        + "</center></html>",
                SwingConstants.CENTER
        );
        details.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel topPanel = new JPanel(new BorderLayout(5, 10));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(details, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Seat ID", "Seat Number", "Seat Type", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        seatTable = new JTable(model);
        seatTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        seatTable.setRowHeight(30);
        seatTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        mainPanel.add(new JScrollPane(seatTable), BorderLayout.CENTER);

        JButton bookButton = new JButton("BOOK SELECTED SEAT");
        bookButton.setFont(new Font("Arial", Font.BOLD, 15));
        bookButton.setBackground(new Color(35, 95, 190));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFocusPainted(false);
        bookButton.addActionListener(e -> bookSelectedSeat());

        JButton refreshButton = new JButton("REFRESH");
        refreshButton.addActionListener(e -> loadAvailableSeats());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);
        bottomPanel.add(bookButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadAvailableSeats();

        setVisible(true);
    }

    // Load available seats
    private void loadAvailableSeats() {

        model.setRowCount(0);

        String sql =
                "SELECT ts.seat_id, ts.seat_number, ts.seat_type " +
                "FROM train_seats ts " +
                "WHERE ts.train_id = ? " +
                "AND UPPER(TRIM(COALESCE(ts.seat_status,'AVAILABLE'))) = 'AVAILABLE' " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM bookings b " +
                "WHERE b.train_id = ts.train_id " +
                "AND b.seat_id = ts.seat_id " +
                "AND b.journey_date = ? " +
                "AND UPPER(TRIM(COALESCE(b.booking_status,'CONFIRMED'))) = 'CONFIRMED'" +
                ") ORDER BY ts.seat_number";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this, "Database connection failed."
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, trainId);
                ps.setDate(2, getJourneySqlDate());

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        model.addRow(new Object[]{
                                rs.getInt("seat_id"),
                                rs.getString("seat_number"),
                                rs.getString("seat_type"),
                                "AVAILABLE"
                        });
                    }
                }
            }

            if (model.getRowCount() == 0) {

                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "No seats available for this journey date.\n"
                                + "Would you like to join the Waiting List?",
                        "Waiting List",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    joinWaitingList();
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load seats: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // Convert journey date to SQL date
    private Date getJourneySqlDate() {

        LocalDate date = LocalDate.parse(
                journeyDate,
                DateTimeFormatter.ofPattern("dd-MM-uuuu")
        );

        return Date.valueOf(date);
    }

    // Add passenger to waiting list
    private void joinWaitingList() {

        int userId = UserSession.getUserId();

        if (userId <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login session not found. Please login again."
            );

            return;
        }

        String checkSql =
                "SELECT waiting_id FROM waiting_list " +
                "WHERE user_id = ? " +
                "AND train_id = ? " +
                "AND journey_date = ? " +
                "AND UPPER(TRIM(waiting_status)) = 'WAITING'";

        String insertSql =
                "INSERT INTO waiting_list " +
                "(user_id, train_id, journey_date, booking_id, waiting_status) " +
                "VALUES (?, ?, ?, NULL, 'WAITING')";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this, "Database connection failed."
                );
                return;
            }

            // Check whether user is already waiting
            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setInt(1, userId);
                check.setInt(2, trainId);
                check.setDate(3, getJourneySqlDate());

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {

                        JOptionPane.showMessageDialog(
                                this,
                                "You are already in the Waiting List for this journey."
                        );

                        return;
                    }
                }
            }

            // Insert new waiting list entry
            try (PreparedStatement insert =
                         con.prepareStatement(insertSql)) {

                insert.setInt(1, userId);
                insert.setInt(2, trainId);
                insert.setDate(3, getJourneySqlDate());

                int result = insert.executeUpdate();

                if (result > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Successfully added to Waiting List!\n\n"
                                    + "Train: " + trainName
                                    + "\nJourney Date: " + journeyDate
                                    + "\nWaiting List Status: WAITING"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Waiting List entry was not inserted."
                    );
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to join Waiting List:\n" + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // Book selected seat
    private void bookSelectedSeat() {

        int selectedRow = seatTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this, "Please select a seat first."
            );

            return;
        }

        int seatId = (int) model.getValueAt(selectedRow, 0);

        String seatNumber =
                model.getValueAt(selectedRow, 1).toString();

        int userId = UserSession.getUserId();

        if (userId <= 0) {

            JOptionPane.showMessageDialog(
                    this, "Please login before booking."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Confirm booking?\nSeat: " + seatNumber
                        + "\nFare: Rs. " + fare,
                "Confirm Ticket",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        bookSeat(userId, seatId, seatNumber);
    }

    // Transaction-based booking to prevent double booking
    private void bookSeat(int userId, int seatId, String seatNumber) {

        String pnr = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();

        String seatLockSql =
                "SELECT seat_status FROM train_seats " +
                "WHERE seat_id = ? AND train_id = ? FOR UPDATE";

        String checkSql =
                "SELECT COUNT(*) FROM bookings " +
                "WHERE train_id = ? AND seat_id = ? " +
                "AND journey_date = ? " +
                "AND UPPER(TRIM(COALESCE(booking_status,'CONFIRMED'))) = 'CONFIRMED'";

        String insertSql =
                "INSERT INTO bookings " +
                "(user_id, train_id, seat_id, journey_date, " +
                "pnr_number, booking_status, total_fare) " +
                "VALUES (?, ?, ?, ?, ?, 'CONFIRMED', ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Step 1: Lock the seat row
                try (PreparedStatement lock =
                             con.prepareStatement(seatLockSql)) {

                    lock.setInt(1, seatId);
                    lock.setInt(2, trainId);

                    try (ResultSet rs = lock.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Seat not found.");
                        }

                        String seatStatus = rs.getString("seat_status");

                        if (seatStatus == null ||
                                !seatStatus.trim().equalsIgnoreCase("AVAILABLE")) {

                            throw new SQLException(
                                    "This seat is not available."
                            );
                        }
                    }
                }

                // Step 2: Check existing confirmed booking
                try (PreparedStatement check =
                             con.prepareStatement(checkSql)) {

                    check.setInt(1, trainId);
                    check.setInt(2, seatId);
                    check.setDate(3, getJourneySqlDate());

                    try (ResultSet rs = check.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new SQLException(
                                    "This seat has already been booked."
                            );
                        }
                    }
                }

                // Step 3: Insert new booking
                try (PreparedStatement insert =
                             con.prepareStatement(insertSql)) {

                    insert.setInt(1, userId);
                    insert.setInt(2, trainId);
                    insert.setInt(3, seatId);
                    insert.setDate(4, getJourneySqlDate());
                    insert.setString(5, pnr);
                    insert.setDouble(6, fare);

                    insert.executeUpdate();
                }

                // Step 4: Commit transaction
                con.commit();

                JOptionPane.showMessageDialog(
                        this,
                        "TICKET BOOKED SUCCESSFULLY!\n\n"
                                + "Train: " + trainName
                                + "\nSeat: " + seatNumber
                                + "\nPNR: " + pnr
                                + "\nJourney Date: " + journeyDate
                                + "\nFare: Rs. " + fare
                );

                loadAvailableSeats();

            } catch (Exception e) {

                con.rollback();

                JOptionPane.showMessageDialog(
                        this,
                        "Booking failed: " + e.getMessage()
                );

                e.printStackTrace();

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
