package edu.univ.erp.service;
import edu.univ.erp.auth.Session;
import edu.univ.erp.auth.User;
import edu.univ.erp.data.DBConnection;
import edu.univ.erp.util.PasswordHash;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
//Authentication service.
public final class AuthService {
    private AuthService() {}
    public static boolean login(String username, String passwordPlain) throws Exception {
        if (username==null || passwordPlain==null) return false;
        username=username.trim();
        if (username.isEmpty() || passwordPlain.isEmpty()) return false;
        final String sql="SELECT user_id, username, role, status, pwd_hash FROM users_auth WHERE username = ? LIMIT 1";
        try (Connection c=DBConnection.getConnection();
             PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) return false;
                long id=rs.getLong("user_id");
                String uname=rs.getString("username");
                String role=rs.getString("role");
                String status=rs.getString("status");
                String hash=rs.getString("pwd_hash");
                if (!"ACTIVE".equalsIgnoreCase(status)) return false;
                if (hash==null || hash.trim().isEmpty()) return false;
                boolean ok=PasswordHash.verify(passwordPlain, hash);
                if (!ok) return false;
                Session.setCurrent(new User(id, uname, role, status));
                return true;
            }
        }
    }
    public static void logout() {
        Session.clear();
    }
    public static User getCurrentUser() {
        return Session.getCurrent();
    }
    public static String getCurrentRole() {
        return Session.getCurrentRole();
    }
    public static boolean isAuthenticated() {
        return Session.isAuthenticated();
    }
    // Create a new user in auth DB. Returns generated user_id or -1.
    public static long createUser(String username, String role, String passwordPlain) throws Exception {
        if (username==null || role==null || passwordPlain==null) return -1;
        String hash=PasswordHash.hash(passwordPlain);
        final String sql="INSERT INTO users_auth (username, role, pwd_hash, status) VALUES (?, ?, ?, 'ACTIVE')";
        try (Connection c=DBConnection.getConnection();
             PreparedStatement ps=c.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username.trim());
            ps.setString(2, role.trim().toUpperCase());
            ps.setString(3, hash);
            int affected=ps.executeUpdate();
            if (affected==0) return -1;
            try (ResultSet keys=ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return -1;
        }
    }
}
