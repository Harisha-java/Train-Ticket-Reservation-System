
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class Login extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private boolean passwordVisible = false;

    public Login() {

        setTitle("Train Ticket Reservation - Login");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        RoundedPanel outerCard =
                new RoundedPanel(28, new Color(12, 31, 65));

        outerCard.setLayout(new BorderLayout());
        outerCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        outerCard.setPreferredSize(new Dimension(460, 520));

        RoundedPanel card =
                new RoundedPanel(18, Color.WHITE);

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 28, 20, 28));

        JLabel heading = new JLabel("USER LOGIN");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(15, 35, 75));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome Back!");
        welcome.setFont(new Font("Arial", Font.PLAIN, 16));
        welcome.setForeground(Color.GRAY);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(5));
        card.add(welcome);
        card.add(Box.createVerticalStrut(25));

        addLeftLabel(card, "Email Address");

        JPanel emailBox = createInputBox();

        JLabel emailIcon = new JLabel(new MailIcon());
        emailIcon.setBorder(new EmptyBorder(0, 10, 0, 10));

        emailField = new JTextField();
        emailField.setFont(new Font("Arial", Font.PLAIN, 15));
        emailField.setBorder(new EmptyBorder(8, 5, 8, 8));

        emailBox.add(emailIcon, BorderLayout.WEST);
        emailBox.add(emailField, BorderLayout.CENTER);

        card.add(emailBox);
        card.add(Box.createVerticalStrut(16));

        addLeftLabel(card, "Password");

        JPanel passwordBox = createInputBox();

        JLabel lockIcon = new JLabel(new LockIcon());
        lockIcon.setBorder(new EmptyBorder(0, 10, 0, 10));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 15));
        passwordField.setBorder(new EmptyBorder(8, 5, 8, 5));

        JButton showButton = new JButton("Show");
        showButton.setFont(new Font("Arial", Font.PLAIN, 12));
        showButton.setFocusPainted(false);
        showButton.setBorderPainted(false);
        showButton.setBackground(Color.WHITE);

        showButton.addActionListener(e -> togglePassword(showButton));

        passwordBox.add(lockIcon, BorderLayout.WEST);
        passwordBox.add(passwordField, BorderLayout.CENTER);
        passwordBox.add(showButton, BorderLayout.EAST);

        card.add(passwordBox);

        JPanel forgotPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 5));

        forgotPanel.setOpaque(false);
        forgotPanel.setMaximumSize(new Dimension(350, 30));

        JButton forgotButton = new JButton("Forgot Password?");
        forgotButton.setFont(new Font("Arial", Font.PLAIN, 12));
        forgotButton.setForeground(new Color(35, 90, 180));
        forgotButton.setBorderPainted(false);
        forgotButton.setContentAreaFilled(false);
        forgotButton.setFocusPainted(false);
        forgotButton.addActionListener(e -> {
        dispose();
        new ForgotPassword();
        });
        forgotPanel.add(forgotButton);
        card.add(forgotPanel);

        JButton loginButton = new JButton("LOGIN");

        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(new Color(35, 95, 190));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setMaximumSize(new Dimension(350, 46));
        loginButton.setPreferredSize(new Dimension(350, 46));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(e -> loginUser());

        card.add(Box.createVerticalStrut(8));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(15));

        JLabel accountText =
                new JLabel("Don't have an account?");

        accountText.setFont(new Font("Arial", Font.PLAIN, 13));
        accountText.setForeground(Color.DARK_GRAY);
        accountText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerButton =
                new JButton("Create New Account / Register");

        registerButton.setFont(new Font("Arial", Font.BOLD, 13));
        registerButton.setForeground(new Color(35, 95, 190));
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setFocusPainted(false);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        registerButton.addActionListener(e -> {
            dispose();
            new Register();
        });

        card.add(accountText);
        card.add(registerButton);

        outerCard.add(card, BorderLayout.CENTER);
        background.add(outerCard);

        setVisible(true);
    }

    // Left aligned labels
    private void addLeftLabel(JPanel panel, String text) {

        JPanel labelPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        labelPanel.setOpaque(false);
        labelPanel.setMaximumSize(new Dimension(350, 25));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(new Color(35, 45, 65));

        labelPanel.add(label);

        panel.add(labelPanel);
        panel.add(Box.createVerticalStrut(6));
    }

    // Input box design
    private JPanel createInputBox() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Color.WHITE);
        panel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(190, 195, 205), 1
                )
        );

        panel.setMaximumSize(new Dimension(350, 46));
        panel.setPreferredSize(new Dimension(350, 46));

        return panel;
    }

    // Login backend with UserSession
    private void loginUser() {

        String email = emailField.getText().trim();
        char[] password = passwordField.getPassword();

        try {

            if (email.isEmpty() || password.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter Email and Password."
                );
                return;
            }

            String sql =
                    "SELECT user_id, name, email, password FROM users WHERE email = ?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Database connection failed."
                    );
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, email);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            int userId = rs.getInt("user_id");
                            String userName = rs.getString("name");
                            String userEmail = rs.getString("email");
                            String storedHash = rs.getString("password");

                            if (verifyPassword(password, storedHash)) {

                                // Save logged-in user details
                                UserSession.setUser(
                                        userId,
                                        userName,
                                        userEmail
                                );

                                JOptionPane.showMessageDialog(
                                        this,
                                        "Login Successful!\nWelcome, "
                                                + userName + "!"
                                );

                               dispose();
                               new Dashboard();

                            } else {

                                JOptionPane.showMessageDialog(
                                        this,
                                        "Incorrect Email or Password."
                                );
                            }

                        } else {

                            JOptionPane.showMessageDialog(
                                    this,
                                    "Incorrect Email or Password."
                            );
                        }
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login failed: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {

            java.util.Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    // Verify PBKDF2 password
    private boolean verifyPassword(
            char[] password, String storedHash) throws Exception {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);

        if (iterations < 1 || iterations > 1000000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

        if (salt.length != 16 || expectedHash.length != 32) {
            return false;
        }

        PBEKeySpec spec =
                new PBEKeySpec(password, salt, iterations, 256);

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);

        } finally {
            spec.clearPassword();
        }
    }

    // Password show and hide
    private void togglePassword(JButton showButton) {

        if (passwordVisible) {

            passwordField.setEchoChar('•');
            showButton.setText("Show");
            passwordVisible = false;

        } else {

            passwordField.setEchoChar((char) 0);
            showButton.setText("Hide");
            passwordVisible = true;
        }
    }

    // Rounded panel
    static class RoundedPanel extends JPanel {

        private int radius;
        private Color panelColor;

        RoundedPanel(int radius, Color panelColor) {

            this.radius = radius;
            this.panelColor = panelColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(panelColor);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    radius, radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // Email icon
    static class MailIcon implements Icon {

        public int getIconWidth() {
            return 20;
        }

        public int getIconHeight() {
            return 18;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(40, 70, 120));
            g2.setStroke(new BasicStroke(1.8f));

            g2.drawRoundRect(x + 1, y + 3, 17, 12, 2, 2);
            g2.drawLine(x + 2, y + 4, x + 10, y + 10);
            g2.drawLine(x + 18, y + 4, x + 10, y + 10);

            g2.dispose();
        }
    }

    // Password lock icon
    static class LockIcon implements Icon {

        public int getIconWidth() {
            return 20;
        }

        public int getIconHeight() {
            return 20;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(40, 70, 120));
            g2.setStroke(new BasicStroke(2f));

            g2.drawRoundRect(x + 5, y + 1, 10, 11, 7, 7);
            g2.fillRoundRect(x + 3, y + 9, 14, 10, 3, 3);

            g2.setColor(Color.WHITE);
            g2.fillOval(x + 9, y + 12, 3, 3);

            g2.dispose();
        }
    }

    // Background image with dark overlay
    class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        BackgroundPanel() {

            File imageFile = new File("train.jpg");

            if (imageFile.exists()) {
                backgroundImage =
                        new ImageIcon(imageFile.getPath()).getImage();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            if (backgroundImage != null) {

                g2.drawImage(
                        backgroundImage,
                        0, 0,
                        getWidth(), getHeight(),
                        this
                );

            } else {

                g2.setColor(new Color(35, 55, 85));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            // Dark overlay
            g2.setColor(new Color(0, 0, 0, 125));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Login());
    }
}
