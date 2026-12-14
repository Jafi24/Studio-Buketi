package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRepository {

    public UserRepository() {
        ensureAdminExists();
    }

    // Създава админ акаунт по подразбиране (admin / admin123), ако няма такъв в базата
    private void ensureAdminExists() {
        try {
            if (!usernameExists("admin")) {
                String sql = "INSERT INTO Users (Username, Password, FullName, Phone, City, Address, Role) VALUES (?, ?, ?, ?, ?, ?, 'ADMIN')";
                Connection conn = Connect.getConnection();
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, "admin");
                    stmt.setString(2, "admin123");
                    stmt.setString(3, "Администратор");
                    stmt.setString(4, "0888000000");
                    stmt.setString(5, "Варна");
                    stmt.setString(6, "Офис Студио Букети");
                    stmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User login(String username, char[] password) throws SQLException {
        String sql = "SELECT UserId, Username, FullName, Phone, City, Address, Role FROM Users WHERE Username = ? AND Password = ?";
        Connection conn = Connect.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, new String(password));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("UserId"),
                            rs.getString("Username"),
                            rs.getString("FullName"),
                            rs.getString("Phone"),
                            rs.getString("City"),
                            rs.getString("Address"),
                            rs.getString("Role")
                    );
                }
            }
        }
        return null;
    }

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users WHERE LOWER(Username) = LOWER(?)";
        Connection conn = Connect.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int registerClient(String username, String password, String fullName, String phone, String city, String address) throws SQLException {
        String sql = "INSERT INTO Users (Username, Password, FullName, Phone, City, Address, Role) VALUES (?, ?, ?, ?, ?, ?, 'CLIENT')";
        Connection conn = Connect.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, fullName);
            stmt.setString(4, phone);
            stmt.setString(5, city);
            stmt.setString(6, address);
            return stmt.executeUpdate();
        }
    }

    public int updateProfile(User user) throws SQLException {
        String sql = "UPDATE Users SET FullName = ?, Phone = ?, City = ?, Address = ? WHERE UserId = ?";
        Connection conn = Connect.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getPhone());
            stmt.setString(3, user.getCity());
            stmt.setString(4, user.getAddress());
            stmt.setInt(5, user.getUserId());
            return stmt.executeUpdate();
        }
    }
}