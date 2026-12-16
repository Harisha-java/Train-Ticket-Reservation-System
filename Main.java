
import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    public Main() {

        setTitle("Train Ticket Reservation System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new BorderLayout());

        // Title bar
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(15, 45, 85));
        titlePanel.setPreferredSize(new Dimension(1000, 75));

        JLabel title = new JLabel("TRAIN TICKET RESERVATION SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(Color.WHITE);

        titlePanel.add(title);
        background.add(titlePanel, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel welcome =
                new JLabel("Welcome to Online Train Booking");

        welcome.setFont(new Font("Arial", Font.BOLD, 30));
        welcome.setForeground(Color.WHITE);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle =
                new JLabel("Book Your Journey Easily and Comfortably");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(welcome);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(subtitle);
        centerPanel.add(Box.createVerticalStrut(40));

        JButton loginButton = createButton("LOGIN");
        JButton registerButton = createButton("REGISTER");
        JButton searchButton = createButton("SEARCH TRAINS");

        centerPanel.add(loginButton);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(registerButton);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(searchButton);
        centerPanel.add(Box.createVerticalGlue());

        background.add(centerPanel, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel(
                "Your Journey, Our Responsibility",
                SwingConstants.CENTER
        );

        footer.setForeground(Color.WHITE);
        footer.setFont(new Font("Arial", Font.ITALIC, 15));
        footer.setBorder(
                BorderFactory.createEmptyBorder(15, 0, 20, 0)
        );

        background.add(footer, BorderLayout.SOUTH);

        // Login navigation
        loginButton.addActionListener(e -> {
            dispose();
            new Login();
        });

        // Register navigation
        registerButton.addActionListener(e -> {
            dispose();
            new Register();
        });

        // Search Train navigation
        searchButton.addActionListener(e -> {
            dispose();
            new SearchTrain();
        });

        add(background);
        setVisible(true);
    }

    // Button design
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 17));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 90, 160));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(230, 48));
        button.setPreferredSize(new Dimension(230, 48));

        return button;
    }

    // Background image panel
    class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        public BackgroundPanel() {

            backgroundImage =
                    new ImageIcon("train.jpg").getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (backgroundImage != null &&
                    backgroundImage.getWidth(this) > 0) {

                g.drawImage(
                        backgroundImage,
                        0, 0,
                        getWidth(), getHeight(),
                        this
                );

            } else {

                g.setColor(new Color(45, 65, 85));
                g.fillRect(
                        0, 0,
                        getWidth(), getHeight()
                );
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(0, 0, 0, 125));
            g2.fillRect(
                    0, 0,
                    getWidth(), getHeight()
            );

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Main());
    }
}
