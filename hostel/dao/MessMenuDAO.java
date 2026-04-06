package hostel.dao;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Data Access Object for mess menu operations.
 * Uses PreparedStatement only.
 */
public class MessMenuDAO {

    /**
     * Fetch today's mess menu from the database.
     * Returns null if no entry exists for today.
     */
    public MessMenu getTodayMenu() {
        String sql = "SELECT id, date, lunch_items, dinner_items FROM mess_menu WHERE date = ?";
        String today = LocalDate.now().toString(); // yyyy-MM-dd

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, today);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new MessMenu(
                            rs.getInt("id"),
                            rs.getString("date"),
                            rs.getString("lunch_items"),
                            rs.getString("dinner_items"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
