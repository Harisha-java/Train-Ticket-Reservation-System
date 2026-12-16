
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class ForgotPassword extends JFrame {

    private JTextField emailField, otpField;
    private JPasswordField newPasswordField;
    private String generatedOTP;
    private long otpExpiry;
    private String verifiedEmail;

    public ForgotPassword() {
        setTitle("Forgot Password");
        setSize(430, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        JLabel heading = new JLabel("RESET PASSWORD");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        emailField = new JTextField();
        otpField = new JTextField();
        newPasswordField = new JPasswordField();

        addField(panel, "Registered Email", emailField);
        JButton sendButton = new JButton("Send OTP");
        sendButton.addActionListener(e -> sendOTP());

        addField(panel, "Enter OTP", otpField);
        JButton verifyButton = new JButton("Verify OTP");
        verifyButton.addActionListener(e -> verifyOTP());

        addField(panel, "New Password", newPasswordField);
        JButton resetButton = new JButton("Reset Password");
        resetButton.addActionListener(e -> resetPassword());

        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        panel.add(sendButton);
        panel.add(verifyButton);
        panel.add(resetButton);

        add(panel);
        setVisible(true);
    }

    private void addField(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label));
        field.setMaximumSize(new Dimension(350, 35));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void sendOTP() {
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your email.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT email FROM users WHERE email = ?"
            );
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this,
                    "Email not registered.");
                return;
            }

            generatedOTP = String.format("%06d",
                new SecureRandom().nextInt(1000000));

            otpExpiry = System.currentTimeMillis() + 5 * 60 * 1000;
            verifiedEmail = null;

            String apiKey = System.getenv("RESEND_API_KEY");

            if (apiKey == null || apiKey.isBlank()) {
                generatedOTP = null;
                JOptionPane.showMessageDialog(this,
                    "Resend API key is not configured.");
                return;
            }

            String json = "{"
                + "\"from\":\"onboarding@resend.dev\","
                + "\"to\":[\"" + email + "\"],"
                + "\"subject\":\"Password Reset OTP\","
                + "\"text\":\"Your OTP is " + generatedOTP
                + ". It expires in 5 minutes.\""
                + "}";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.resend.com/emails"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200
                    || response.statusCode() == 201) {
                JOptionPane.showMessageDialog(this,
                    "OTP sent successfully to your email.");
            } else {
                generatedOTP = null;
                JOptionPane.showMessageDialog(this,
                    "Email sending failed. Check Resend settings.\n"
                    + response.body());
            }

        } catch (Exception ex) {
            generatedOTP = null;
            JOptionPane.showMessageDialog(this,
                "Error: " + ex.getMessage());
        }
    }

    private void verifyOTP() {
        if (generatedOTP == null) {
            JOptionPane.showMessageDialog(this,
                "Please send OTP first.");
            return;
        }

        if (System.currentTimeMillis() > otpExpiry) {
            generatedOTP = null;
            JOptionPane.showMessageDialog(this, "OTP expired.");
            return;
        }

        if (generatedOTP.equals(otpField.getText().trim())) {
            verifiedEmail = emailField.getText().trim();
            generatedOTP = null;
            JOptionPane.showMessageDialog(this,
                "OTP verified successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Invalid OTP.");
        }
    }

    private void resetPassword() {
        if (verifiedEmail == null) {
            JOptionPane.showMessageDialog(this,
                "Verify OTP first.");
            return;
        }

        char[] password = newPasswordField.getPassword();

        if (password.length < 8) {
            JOptionPane.showMessageDialog(this,
                "Password must contain at least 8 characters.");
            return;
        }

        try {
            String hashedPassword = hashPassword(password);

            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET password = ? WHERE email = ?"
                );
                ps.setString(1, hashedPassword);
                ps.setString(2, verifiedEmail);

                int updated = ps.executeUpdate();

                if (updated > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Password reset successful!");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Password update failed.");
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error: " + ex.getMessage());
        } finally {
            java.util.Arrays.fill(password, '\0');
            newPasswordField.setText("");
        }
    }

    private String hashPassword(char[] password) throws Exception {
        int iterations = 120000;
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password, salt, iterations, 256);

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$" + iterations + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
        } finally {
            spec.clearPassword();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ForgotPassword());
    }
}
