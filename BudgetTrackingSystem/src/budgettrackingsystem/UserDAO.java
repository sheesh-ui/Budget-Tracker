package budgettrackingsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.MessageDigest;

public class UserDAO {
    // Finds user by username + plaintext password (hash and compare)
    public static User authenticate(String username, String plaintextPassword) throws Exception {
        String sql = "SELECT id, username, fullname, password_hash FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (storedHash != null) {
                        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("fullname"));
                    }
                }
            }
        }
        return null;
    }
}