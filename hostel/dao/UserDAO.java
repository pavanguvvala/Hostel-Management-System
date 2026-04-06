package hostel.dao;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO for user operations against the MySQL database.
 * Uses PreparedStatement and try-with-resources for safe resource management.
 */
public class UserDAO {

    /**
     * Validate login credentials.
     *
     * @return the User object if credentials match, null otherwise
     */
    public User validateLogin(String rollNo, String password) {
        String sql = "SELECT * FROM users WHERE roll_no = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieve a user by their roll number.
     *
     * @return the User object if found, null otherwise
     */
    public User getUserByRollNo(String rollNo) {
        String sql = "SELECT * FROM users WHERE roll_no = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Register a new user in the database.
     *
     * @return true if the user was inserted successfully
     */
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (roll_no, name, email, phone, password, department, year, role, room_no) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getRollNo());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getPassword());
            ps.setString(6, user.getDepartment());
            ps.setString(7, user.getYear());
            ps.setString(8, user.getRole());
            ps.setInt(9, user.getRoomNo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper to map a ResultSet row to a User object.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setRollNo(rs.getString("roll_no"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setPassword(rs.getString("password"));
        user.setDepartment(rs.getString("department"));
        user.setYear(rs.getString("year"));
        user.setRole(rs.getString("role"));
        user.setRoomNo(rs.getInt("room_no"));
        return user;
    }
}
