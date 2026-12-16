
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.UUID;

public class CancelTicket extends JFrame {

    private JTextField pnrField;
    private JLabel detailsLabel;
    private JButton cancelButton;

    private boolean ticketFound = false;
    private String currentPNR = "";

    public CancelTicket() {

        setTitle("Train Ticket Reservation - Cancel Ticket");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );
        mainPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel("CANCEL YOUR TICKET");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(15, 45, 85));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(heading);
        mainPanel.add(Box.createVerticalStrut(25));

        JLabel pnrLabel = new JLabel("Enter PNR Number");
        pnrLabel.setFont(new Font("Arial", Font.BOLD, 15));
        pnrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(pnrLabel);
        mainPanel.add(Box.createVerticalStrut(8));

        pnrField = new JTextField();
        pnrField.setFont(new Font("Arial", Font.PLAIN, 16));
        pnrField.setMaximumSize(new Dimension(350, 40));

        mainPanel.add(pnrField);
        mainPanel.add(Box.createVerticalStrut(15));

        JButton searchButton = new JButton("SEARCH TICKET");
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        searchButton.setBackground(new Color(35, 95, 190));
        searchButton.setForeground(Color.WHITE);
        searchButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(searchButton);
        mainPanel.add(Box.createVerticalStrut(20));

        detailsLabel = new JLabel("Enter your PNR to view ticket details.");
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(detailsLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        cancelButton = new JButton("CANCEL TICKET");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 15));
        cancelButton.setBackground(new Color(190, 45, 45));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelButton.setEnabled(false);

        mainPanel.add(cancelButton);
        mainPanel.add(Box.createVerticalStrut(15));

        JButton backButton = new JButton("BACK TO HOME");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(backButton);

        searchButton.addActionListener(e -> searchTicket());
        cancelButton.addActionListener(e -> cancelTicket());

        backButton.addActionListener(e -> {
            dispose();
            new Main();
        });

        add(mainPanel);
        setVisible(true);
    }

    // Search ticket using PNR
    private void searchTicket() {

        String pnr = pnrField.getText().trim();

        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter your PNR number."
            );
            return;
        }

        String sql =
                "SELECT b.booking_id, b.user_id, b.train_id, " +
                "b.seat_id, b.journey_date, b.pnr_number, " +
                "b.booking_status, b.total_fare, " +
                "t.train_name, ts.seat_number " +
                "FROM bookings b " +
                "JOIN trains t ON b.train_id = t.train_id " +
                "JOIN train_seats ts ON b.seat_id = ts.seat_id " +
                "WHERE b.pnr_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String status = rs.getString("booking_status");

                    if (rs.getInt("user_id") != UserSession.getUserId()) {

                        JOptionPane.showMessageDialog(
                                this,
                                "This ticket does not belong to the logged-in user."
                        );

                        return;
                    }

                    currentPNR = rs.getString("pnr_number");
                    ticketFound = true;

                    detailsLabel.setText(
                            "<html><center>" +
                            "Train: " + rs.getString("train_name") +
                            "<br>Seat: " + rs.getString("seat_number") +
                            "<br>Journey Date: " + rs.getDate("journey_date") +
                            "<br>PNR: " + currentPNR +
                            "<br>Fare: Rs. " + rs.getDouble("total_fare") +
                            "<br>Status: " + status +
                            "</center></html>"
                    );

                    if ("CONFIRMED".equalsIgnoreCase(status)) {

                        cancelButton.setEnabled(true);

                    } else {

                        cancelButton.setEnabled(false);

                        JOptionPane.showMessageDialog(
                                this,
                                "This ticket is already cancelled or inactive."
                        );
                    }

                } else {

                    ticketFound = false;
                    currentPNR = "";
                    cancelButton.setEnabled(false);

                    detailsLabel.setText("Ticket not found.");

                    JOptionPane.showMessageDialog(
                            this,
                            "No ticket found with this PNR."
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // Cancel ticket and allocate seat to first waiting passenger
    private void cancelTicket() {

        if (!ticketFound || currentPNR.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please search a valid ticket first."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this ticket?\nPNR: " + currentPNR,
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        int userId = UserSession.getUserId();

        String bookingSql =
                "SELECT booking_id, train_id, seat_id, journey_date, total_fare " +
                "FROM bookings " +
                "WHERE pnr_number = ? " +
                "AND user_id = ? " +
                "AND UPPER(TRIM(booking_status)) = 'CONFIRMED' " +
                "FOR UPDATE";

        String cancelSql =
                "UPDATE bookings SET booking_status = 'CANCELLED' " +
                "WHERE booking_id = ?";

        String waitingSql =
                "SELECT waiting_id, user_id " +
                "FROM waiting_list " +
                "WHERE train_id = ? " +
                "AND journey_date = ? " +
                "AND UPPER(TRIM(waiting_status)) = 'WAITING' " +
                "ORDER BY waiting_id ASC " +
                "LIMIT 1 FOR UPDATE";

        String seatSql =
                "SELECT seat_status FROM train_seats " +
                "WHERE seat_id = ? AND train_id = ? FOR UPDATE";

        String insertBookingSql =
                "INSERT INTO bookings " +
                "(user_id, train_id, seat_id, journey_date, " +
                "pnr_number, booking_status, total_fare) " +
                "VALUES (?, ?, ?, ?, ?, 'CONFIRMED', ?)";

        String updateWaitingSql =
                "UPDATE waiting_list " +
                "SET booking_id = ?, waiting_status = 'ALLOCATED' " +
                "WHERE waiting_id = ? " +
                "AND UPPER(TRIM(waiting_status)) = 'WAITING'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this, "Database connection failed."
                );
                return;
            }

            con.setAutoCommit(false);

            try {

                int bookingId;
                int trainId;
                int seatId;
                double totalFare;
                Date journeyDate;

                // Step 1: Lock and get the confirmed booking
                try (PreparedStatement ps =
                             con.prepareStatement(bookingSql)) {

                    ps.setString(1, currentPNR);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Confirmed ticket not found."
                            );
                        }

                        bookingId = rs.getInt("booking_id");
                        trainId = rs.getInt("train_id");
                        seatId = rs.getInt("seat_id");
                        journeyDate = rs.getDate("journey_date");
                        totalFare = rs.getDouble("total_fare");
                    }
                }

                // Step 2: Cancel the ticket
                try (PreparedStatement ps =
                             con.prepareStatement(cancelSql)) {

                    ps.setInt(1, bookingId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Ticket cancellation failed."
                        );
                    }
                }

                // Step 3: Find the first passenger in waiting list
                int waitingId = -1;
                int waitingUserId = -1;

                try (PreparedStatement ps =
                             con.prepareStatement(waitingSql)) {

                    ps.setInt(1, trainId);
                    ps.setDate(2, journeyDate);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            waitingId = rs.getInt("waiting_id");
                            waitingUserId = rs.getInt("user_id");
                        }
                    }
                }

                String allocationMessage =
                        "\nNo waiting-list passenger is pending.";

                // Step 4: Allocate the cancelled seat if someone is waiting
                if (waitingId != -1) {

                    try (PreparedStatement ps =
                                 con.prepareStatement(seatSql)) {

                        ps.setInt(1, seatId);
                        ps.setInt(2, trainId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Cancelled seat was not found."
                                );
                            }

                            String seatStatus =
                                    rs.getString("seat_status");

                            if (seatStatus == null ||
                                    !seatStatus.equalsIgnoreCase("AVAILABLE")) {

                                throw new SQLException(
                                        "Cancelled seat is not available."
                                );
                            }
                        }
                    }

                    String newPNR = UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 12)
                            .toUpperCase();

                    int newBookingId;

                    // Create confirmed booking for first waiting passenger
                    try (PreparedStatement ps =
                                 con.prepareStatement(
                                         insertBookingSql,
                                         Statement.RETURN_GENERATED_KEYS
                                 )) {

                        ps.setInt(1, waitingUserId);
                        ps.setInt(2, trainId);
                        ps.setInt(3, seatId);
                        ps.setDate(4, journeyDate);
                        ps.setString(5, newPNR);
                        ps.setDouble(6, totalFare);

                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {

                            if (!keys.next()) {
                                throw new SQLException(
                                        "New booking ID was not generated."
                                );
                            }

                            newBookingId = keys.getInt(1);
                        }
                    }

                    // Update waiting-list entry
                    try (PreparedStatement ps =
                                 con.prepareStatement(updateWaitingSql)) {

                        ps.setInt(1, newBookingId);
                        ps.setInt(2, waitingId);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Waiting-list status update failed."
                            );
                        }
                    }

                    allocationMessage =
                            "\n\nSeat automatically allocated to waiting passenger!"
                            + "\nWaiting User ID: " + waitingUserId
                            + "\nNew PNR: " + newPNR
                            + "\nWaiting Status: ALLOCATED";
                }

                // Step 5: Commit cancellation and allocation together
                con.commit();

                ticketFound = false;
                cancelButton.setEnabled(false);

                JOptionPane.showMessageDialog(
                        this,
                        "TICKET CANCELLED SUCCESSFULLY!\n\n"
                                + "Cancelled PNR: " + currentPNR
                                + allocationMessage
                );

                searchTicket();

            } catch (Exception e) {

                con.rollback();

                JOptionPane.showMessageDialog(
                        this,
                        "Cancellation / Waiting List Allocation failed:\n"
                                + e.getMessage()
                                + "\n\nNo database changes were committed."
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

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new CancelTicket());
    }
}
