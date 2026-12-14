package exam;

final class Users {
    /** Returns why the details cannot be used, or null when they are fine. */
    static String problem(String name, String email, String password) {
        if (name.length() < 2 || name.length() > 60) return "Enter a name between 2 and 60 letters.";
        if (email.length() > 100 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "Enter a valid email address.";
        if (password.length() < 6) return "Use a password with at least 6 characters.";
        if (Db.one("SELECT id FROM users WHERE email=?", email) != null) return "This email already has an account.";
        return null;
    }

    static int create(String name, String email, String password, String role) {
        return Db.insert("INSERT INTO users(name,email,password_hash,role) VALUES(?,?,?,?)",
                name, email, Passwords.hash(password), role);
    }

    /** Returns why the new password cannot be used, or null when it is fine. */
    static String passwordProblem(String password, String confirm) {
        if (password.length() < 6 || password.length() > 100) return "Use a new password of 6 to 100 characters.";
        if (!password.equals(confirm)) return "The two new passwords do not match.";
        return null;
    }

    static void setPassword(int userId, String password) {
        Db.run("UPDATE users SET password_hash=?, failed_logins=0, locked_until=0 WHERE id=?",
                Passwords.hash(password), userId);
    }
}
