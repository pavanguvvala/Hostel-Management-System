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
 * DAO for complaint operations.
 * Backed by the 'complaints' table in MySQL.
 */
public class ComplaintDAO {

    /**
     * Submit a new complaint to the database.
     * 
     * @return true on success
     */
    public boolean submitComplaint(Complaint complaint) {
        String sql = "INSERT INTO complaints (roll_no, type, description, status, submitted_on, updated_on) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, complaint.getRollNo());
            ps.setString(2, complaint.getType());
            ps.setString(3, complaint.getDescription());
            ps.setString(4, complaint.getStatus());
            ps.setString(5, complaint.getSubmittedOn());
            ps.setString(6, complaint.getUpdatedOn());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all complaints for a specific student from the database.
     * 
     * @return list of complaints, newest first
     */
    public List<Complaint> getComplaintsByStudent(String rollNo) {
        List<Complaint> result = new ArrayList<>();
        String sql = "SELECT id, roll_no, type, description, status, submitted_on, updated_on " +
                "FROM complaints WHERE roll_no = ? ORDER BY submitted_on DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Complaint c = new Complaint(rs.getString("roll_no"),
                            rs.getString("type"),
                            rs.getString("description"));
                    c.setId(rs.getInt("id"));
                    c.setStatus(rs.getString("status"));
                    c.setSubmittedOn(rs.getString("submitted_on"));
                    c.setUpdatedOn(rs.getString("updated_on"));
                    result.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Get ALL complaints across all students (for warden view).
     * Joins with users table to get room_no.
     */
    public List<Complaint> getAllComplaints() {
        List<Complaint> result = new ArrayList<>();
        String sql = "SELECT c.id, c.roll_no, u.room_no, c.type, c.description, " +
                "c.submitted_on, c.status, c.updated_on " +
                "FROM complaints c LEFT JOIN users u ON c.roll_no = u.roll_no " +
                "ORDER BY c.submitted_on DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Complaint c = new Complaint(rs.getString("roll_no"),
                        rs.getString("type"),
                        rs.getString("description"));
                c.setId(rs.getInt("id"));
                c.setRoomNo(rs.getInt("room_no"));
                c.setStatus(rs.getString("status"));
                c.setSubmittedOn(rs.getString("submitted_on"));
                c.setUpdatedOn(rs.getString("updated_on"));
                result.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Update the status of a complaint (IN_PROGRESS / RESOLVED).
     */
    public boolean updateComplaintStatus(int id, String newStatus) {
        String sql = "UPDATE complaints SET status = ?, updated_on = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
