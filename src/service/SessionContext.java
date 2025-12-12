package service;

import model.User;

public class SessionContext {
    private static User currentUser;

    public static void set(User u) { currentUser = u; }
    public static User get() { return currentUser; }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }
    public static boolean isInstructorOrAdmin() {
        return currentUser != null &&
                ("INSTRUCTOR".equalsIgnoreCase(currentUser.getRole()) ||
                        "ADMIN".equalsIgnoreCase(currentUser.getRole()));
    }
}
