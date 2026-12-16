
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import java.util.Arrays;
import java.util.regex.Pattern;

public class Register extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    public Register() {

        setTitle("Train Ticket Reservation - Register");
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
        outerCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        outerCard.setPreferredSize(new Dimension(490, 590));

        RoundedPanel card = new RoundedPanel(18, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(15, 28, 12, 28));

        JLabel heading = new JLabel("CREATE ACCOUNT");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(15, 35, 75));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Join us for your journey!");
        welcome.setFont(new Font("Arial", Font.PLAIN, 15));
        welcome.setForeground(Color.GRAY);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(welcome);
        card.add(Box.createVerticalStrut(14));

        addLabel(card, "Full Name");
        nameField = new JTextField();
        addInput(card, nameField, new UserIcon());

        addLabel(card, "Email Address");
        emailField = new JTextField();
        addInput(card, emailField, new MailIcon());

        addLabel(card, "Phone Number");
        phoneField = new JTextField();
        addInput(card, phoneField, new PhoneIcon());

        addLabel(card, "Password");
        passwordField = new JPasswordField();
        addInput(card, passwordField, new LockIcon());

        addLabel(card, "Confirm Password");
        confirmField = new JPasswordField();
        addInput(card, confirmField, new LockIcon());

        JButton registerButton = new JButton("REGISTER");

        registerButton.setFont(new Font("Arial", Font.BOLD, 16));
        registerButton.setForeground(Color.WHITE);
        registerButton.setBackground(new Color(35, 95, 190));
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setMaximumSize(new Dimension(350, 42));
        registerButton.setPreferredSize(new Dimension(350, 42));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        registerButton.addActionListener(e -> registerUser());

        card.add(Box.createVerticalStrut(12));
        card.add(registerButton);
        card.add(Box.createVerticalStrut(7));

        JLabel accountText =
                new JLabel("Already have an account?");

        accountText.setFont(new Font("Arial", Font.PLAIN, 12));
        accountText.setForeground(Color.DARK_GRAY);
        accountText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginButton = new JButton("Login Here");

        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setForeground(new Color(35, 95, 190));
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(e -> {
            dispose();
            new Login();
        });

        card.add(accountText);
        card.add(loginButton);

        outerCard.add(card, BorderLayout.CENTER);
        background.add(outerCard);

        setVisible(true);
    }

    // Label design
    private void addLabel(JPanel panel, String text) {

        JPanel labelPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        labelPanel.setOpaque(false);
        labelPanel.setMaximumSize(new Dimension(350, 21));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(35, 45, 65));

        labelPanel.add(label);

        panel.add(labelPanel);
        panel.add(Box.createVerticalStrut(3));
    }

    // Input field design
    private void addInput(JPanel card, JTextField field, Icon icon) {

        JPanel inputBox = new JPanel(new BorderLayout());

        inputBox.setBackground(Color.WHITE);
        inputBox.setBorder(BorderFactory.createLineBorder(
                new Color(190, 195, 205), 1));

        inputBox.setMaximumSize(new Dimension(350, 38));
        inputBox.setPreferredSize(new Dimension(350, 38));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setBorder(new EmptyBorder(0, 10, 0, 10));

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new EmptyBorder(6, 5, 6, 8));

        inputBox.add(iconLabel, BorderLayout.WEST);
        inputBox.add(field, BorderLayout.CENTER);

        card.add(inputBox);
        card.add(Box.createVerticalStrut(7));
    }

    // Register user in MySQL
    private void registerUser() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        char[] password = passwordField.getPassword();
        char[] confirm = confirmField.getPassword();

        try {

            if (name.isEmpty() || email.isEmpty()
                    || phone.isEmpty() || password.length == 0
                    || confirm.length == 0) {

                JOptionPane.showMessageDialog(
                        this, "Please fill all the fields."
                );
                return;
            }

            if (name.length() > 100) {
                JOptionPane.showMessageDialog(
                        this, "Name must be within 100 characters."
                );
                return;
            }

            if (!Pattern.matches(
                    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                    email)) {

                JOptionPane.showMessageDialog(
                        this, "Please enter a valid email address."
                );
                return;
            }

            if (email.length() > 100) {
                JOptionPane.showMessageDialog(
                        this, "Email must be within 100 characters."
                );
                return;
            }

            if (!phone.matches("[0-9]{10,15}")) {

                JOptionPane.showMessageDialog(
                        this, "Enter a valid phone number (10-15 digits)."
                );
                return;
            }

            if (password.length < 8) {

                JOptionPane.showMessageDialog(
                        this, "Password must contain at least 8 characters."
                );
                return;
            }

            if (!Arrays.equals(password, confirm)) {

                JOptionPane.showMessageDialog(
                        this, "Passwords do not match."
                );
                return;
            }

            String hashedPassword = hashPassword(password);

            String sql =
                    "INSERT INTO users (name, email, password, phone) "
                    + "VALUES (?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {

                    JOptionPane.showMessageDialog(
                            this, "Database connection failed."
                    );
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, hashedPassword);
                    ps.setString(4, phone);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(
                            this,
                            "Registration Successful!\nWelcome, " + name + "!"
                    );

                    nameField.setText("");
                    emailField.setText("");
                    phoneField.setText("");
                    passwordField.setText("");
                    confirmField.setText("");
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "This email is already registered. Please use another email."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Registration failed: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {

            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    // Password hashing using PBKDF2
    private String hashPassword(char[] password) throws Exception {

        int iterations = 120000;
        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        KeySpec spec = new PBEKeySpec(
                password, salt, iterations, 256
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return "PBKDF2$" + iterations + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Rounded panel
    static class RoundedPanel extends JPanel {

        private int radius;
        private Color panelColor;

        RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.panelColor = color;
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
                    0, 0, getWidth(), getHeight(),
                    radius, radius
            );

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Email icon
    static class MailIcon implements Icon {

        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 18; }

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

    // Lock icon
    static class LockIcon implements Icon {

        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 20; }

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

    // User icon
    static class UserIcon implements Icon {

        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 20; }

        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(40, 70, 120));
            g2.setStroke(new BasicStroke(1.8f));

            g2.drawOval(x + 7, y + 1, 7, 7);
            g2.drawArc(x + 3, y + 9, 15, 11, 0, 180);

            g2.dispose();
        }
    }

    // Phone icon
    static class PhoneIcon implements Icon {

        public int getIconWidth() { return 20; }
        public int getIconHeight() { return 20; }

        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(40, 70, 120));
            g2.setStroke(new BasicStroke(2f));

            g2.drawRoundRect(x + 5, y + 1, 10, 18, 3, 3);
            g2.drawLine(x + 8, y + 15, x + 12, y + 15);

            g2.dispose();
        }
    }

    // Background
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
                        0, 0, getWidth(), getHeight(), this
                );

            } else {

                g2.setColor(new Color(35, 55, 85));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            g2.setColor(new Color(0, 0, 0, 125));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Register());
    }
}
