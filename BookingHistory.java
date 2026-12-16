
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BookingHistory extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public BookingHistory() {

        setTitle("My Booking History");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("MY BOOKING HISTORY", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        model = new DefaultTableModel(
            new String[]{"Booking ID", "Train ID", "Seat ID",
                "Journey Date", "PNR", "Status", "Fare"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);

        JButton refreshButton = new JButton("REFRESH");
        JButton backButton = new JButton("BACK TO DASHBOARD");

        refreshButton.addActionListener(e -> loadBookings());

        backButton.addActionListener(e -> {
            dispose();
            new Dashboard();
        });

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(backButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        add(panel);

        loadBookings();
        setVisible(true);
    }

    private void loadBookings() {

        model.setRowCount(0);

        String sql = "SELECT booking_id, train_id, seat_id, " +
                "journey_date, pnr_number, booking_status, total_fare " +
                "FROM bookings WHERE user_id = ? ORDER BY booking_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, UserSession.getUserId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getInt("train_id"),
                        rs.getInt("seat_id"),
                        rs.getDate("journey_date"),
                        rs.getString("pnr_number"),
                        rs.getString("booking_status"),
                        rs.getDouble("total_fare")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Database Error: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingHistory());
    }
}
