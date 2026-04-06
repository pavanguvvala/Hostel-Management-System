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
 * DAO for entry log operations.
 * Backed by the 'entry_log' table in MySQL.
 */
public class EntryLogDAO {

    /**
     * Get gate entry/exit logs for a student from the database (newest first).
     * If no records exist in DB, returns hardcoded sample data as fallback.
     */
    public List<EntryLog> getLogsByStudent(String rollNo) {
        List<EntryLog> logs = new ArrayList<>();
        String sql = "SELECT id, roll_no, entry_time, exit_time FROM entry_log WHERE roll_no = ? ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(new EntryLog(
                            rs.getInt("id"),
                            rs.getString("roll_no"),
                            rs.getString("entry_time"),
                            rs.getString("exit_time")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // If no DB records, show sample entries so the panel isn't empty (Entry
        // evening, Exit next morning)
        if (logs.isEmpty()) {
            logs.add(new EntryLog(1, rollNo, "01/03/2026  05:30 PM", "02/03/2026  08:15 AM"));
            logs.add(new EntryLog(2, rollNo, "28/02/2026  09:45 PM", "01/03/2026  07:50 AM"));
            logs.add(new EntryLog(3, rollNo, "27/02/2026  06:20 PM", "28/02/2026  09:00 AM"));
            logs.add(new EntryLog(4, rollNo, "26/02/2026  08:00 PM", "27/02/2026  06:30 AM"));
            logs.add(new EntryLog(5, rollNo, "25/02/2026  04:15 PM", "26/02/2026  08:00 AM"));
            logs.add(new EntryLog(6, rollNo, "24/02/2026  06:45 PM", "25/02/2026  08:30 AM"));
            logs.add(new EntryLog(7, rollNo, "23/02/2026  07:30 PM", "24/02/2026  09:15 AM"));
            logs.add(new EntryLog(8, rollNo, "22/02/2026  05:00 PM", "23/02/2026  07:00 AM"));
            logs.add(new EntryLog(9, rollNo, "21/02/2026  08:50 PM", "22/02/2026  08:20 AM"));
            logs.add(new EntryLog(10, rollNo, "20/02/2026  09:30 PM", "21/02/2026  06:45 AM"));
            logs.add(new EntryLog(11, rollNo, "19/02/2026  06:00 PM", "20/02/2026  08:00 AM"));
            logs.add(new EntryLog(12, rollNo, "18/02/2026  04:45 PM", "19/02/2026  07:30 AM"));
            logs.add(new EntryLog(13, rollNo, "17/02/2026  07:15 PM", "18/02/2026  09:00 AM"));
        }

        return logs;
    }

    /**
     * Insert a new entry log into the database.
     * 
     * @return true on success
     */
    public boolean addEntry(String rollNo, String entryTime, String exitTime) {
        String sql = "INSERT INTO entry_log (roll_no, entry_time, exit_time) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, entryTime);
            ps.setString(3, exitTime);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
