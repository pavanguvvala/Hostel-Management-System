package hostel.dao;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for notice board operations.
 * Backed by the 'notices' table in MySQL.
 * Falls back to hardcoded notices if the DB table is empty.
 */
public class NoticeDAO {

        /**
         * Get all notices from the database (newest first).
         * If no records exist in DB, returns hardcoded sample notices.
         */
        public List<Notice> getAllNotices() {
                List<Notice> notices = new ArrayList<>();
                String sql = "SELECT id, title, content, posted_on FROM notices ORDER BY id DESC";
                try (Connection conn = DBConnection.getConnection();
                                PreparedStatement ps = conn.prepareStatement(sql);
                                ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                                notices.add(new Notice(
                                                rs.getInt("id"),
                                                rs.getString("title"),
                                                rs.getString("content"),
                                                rs.getString("posted_on")));
                        }
                } catch (SQLException e) {
                        e.printStackTrace();
                }

                // If DB is empty, return hardcoded sample notices
                if (notices.isEmpty()) {
                        notices.add(new Notice(1, "Hostel Fee Payment Reminder",
                                        "All students are reminded to pay their hostel fees for the current semester by March 15, 2026. "
                                                        + "Late payment will attract a fine of \u20B9500. Pay online via the university portal or at the accounts office.",
                                        "02/03/2026"));
                        notices.add(new Notice(2, "Water Supply Maintenance",
                                        "The water supply will be temporarily disrupted on March 5th from 9:00 AM to 2:00 PM due to tank cleaning. "
                                                        + "Students are advised to store water in advance. We apologize for the inconvenience.",
                                        "01/03/2026"));
                        notices.add(new Notice(3, "Annual Hostel Day Celebration",
                                        "The Annual Hostel Day will be celebrated on March 20, 2026. Cultural performances, sports events, and a "
                                                        + "special dinner are planned. Registration for events is open at the common room. Last date: March 12.",
                                        "28/02/2026"));
                }

                return notices;
        }

        /**
         * Add a new notice to the database.
         * 
         * @return true on success
         */
        public boolean addNotice(String title, String content, String postedOn) {
                String sql = "INSERT INTO notices (title, content, posted_on) VALUES (?, ?, ?)";
                try (Connection conn = DBConnection.getConnection();
                                PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, title);
                        ps.setString(2, content);
                        ps.setString(3, postedOn);
                        return ps.executeUpdate() > 0;
                } catch (SQLException e) {
                        e.printStackTrace();
                        return false;
                }
        }

        /**
         * Delete a notice by its ID.
         *
         * @return true if the notice was deleted successfully
         */
        public boolean deleteNotice(int id) {
                String sql = "DELETE FROM notices WHERE id = ?";
                try (Connection conn = DBConnection.getConnection();
                                PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, id);
                        return ps.executeUpdate() > 0;
                } catch (SQLException e) {
                        e.printStackTrace();
                        return false;
                }
        }
}
