

public class UserSession {

    private static int userId;
    private static String userName;
    private static String userEmail;

    // Store logged-in user details
    public static void setUser(int id, String name, String email) {
        userId = id;
        userName = name;
        userEmail = email;
    }

    // Get logged-in user ID
    public static int getUserId() {
        return userId;
    }

    // Get logged-in user's name
    public static String getUserName() {
        return userName;
    }

    // Get logged-in user's email
    public static String getUserEmail() {
        return userEmail;
    }

    // Clear session during logout
    public static void clearSession() {
        userId = 0;
        userName = null;
        userEmail = null;
    }
}
