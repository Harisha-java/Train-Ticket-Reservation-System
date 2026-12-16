import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {

        setTitle("Train Ticket Reservation - Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Dark Blue Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(10, 25, 75));
        header.setPreferredSize(new Dimension(1000, 85));

        JLabel title = new JLabel("Welcome, " + UserSession.getUserName(),SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 30));

        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Background Panel
        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout());

        // Transparent Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(0, 22));
        contentPanel.setOpaque(false);
        contentPanel.setPreferredSize(new Dimension(440, 260));
        // Four Small Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 18));
        buttonPanel.setOpaque(false);

        JButton searchButton = createButton("SEARCH TRAIN", 65);
        JButton bookButton = createButton("BOOK TICKET", 65);
        JButton cancelButton = createButton("CANCEL TICKET", 65);
        JButton historyButton = createButton("BOOKING HISTORY", 65);

        buttonPanel.add(searchButton);
        buttonPanel.add(bookButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(historyButton);

        // Bigger Logout Button
        RoundedButton logoutButton = createButton("LOGOUT", 52);
        logoutButton.setButtonColor(new Color(180, 35, 55));

        contentPanel.add(buttonPanel, BorderLayout.CENTER);
        contentPanel.add(logoutButton, BorderLayout.SOUTH);

        backgroundPanel.add(contentPanel);
        add(backgroundPanel, BorderLayout.CENTER);

        // Button Actions
        searchButton.addActionListener(e -> {
            new SearchTrain().setVisible(true);
            dispose();
        });

        bookButton.addActionListener(e -> {
            new SearchTrain().setVisible(true);
            dispose();
        });

        cancelButton.addActionListener(e -> {
            new CancelTicket().setVisible(true);
            dispose();
        });

        historyButton.addActionListener(e -> {
            new BookingHistory().setVisible(true);
            dispose();
        });

        logoutButton.addActionListener(e -> {
            UserSession.clearSession();
            new Main().setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    // Rounded Button Design
    private RoundedButton createButton(String text, int height) {

        RoundedButton button = new RoundedButton(text);

        button.setPreferredSize(new Dimension(200, height));
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setButtonColor(new Color(20, 75, 150));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Custom Rounded Button
    class RoundedButton extends JButton {

        private Color buttonColor;

        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        public void setButtonColor(Color color) {
            buttonColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(buttonColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);

            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // Background Image
    class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        public BackgroundPanel() {
            backgroundImage =
                new ImageIcon("dashboard_train.jpg").getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.drawImage(
                backgroundImage,
                0, 0,
                getWidth(),
                getHeight(),
                this
            );

            g2.setColor(new Color(0, 0, 0, 65));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Dashboard());
    }
}
