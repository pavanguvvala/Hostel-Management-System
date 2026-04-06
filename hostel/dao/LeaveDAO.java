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
 * DAO for leave request operations.
 * Backed by the 'leave_requests' table in MySQL.
 */
public class LeaveDAO {

    /**
     * Submit a new leave request to the database.
     * 
     * @return true on success
     */
    public boolean applyLeave(LeaveRequest request) {
        String sql = "INSERT INTO leave_requests (roll_no, from_date, to_date, reason, status, applied_on) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, request.getRollNo());
            ps.setString(2, request.getFromDate());
            ps.setString(3, request.getToDate());
            ps.setString(4, request.getReason());
            ps.setString(5, request.getStatus());
            ps.setString(6, request.getAppliedOn());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all leave requests for a specific student from the database.
     * 
     * @return list of leave requests, newest first
     */
    public List<LeaveRequest> getLeaveHistory(String rollNo) {
        List<LeaveRequest> result = new ArrayList<>();
        String sql = "SELECT id, roll_no, from_date, to_date, reason, status, applied_on " +
                "FROM leave_requests WHERE roll_no = ? ORDER BY applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LeaveRequest lr = new LeaveRequest(
                            rs.getString("roll_no"),
                            rs.getString("from_date"),
                            rs.getString("to_date"),
                            rs.getString("reason"));
                    lr.setId(rs.getInt("id"));
                    lr.setStatus(rs.getString("status"));
                    lr.setAppliedOn(rs.getString("applied_on"));
                    result.add(lr);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Get ALL leave requests across all students (for warden view).
     */
    public List<LeaveRequest> getAllLeaveRequests() {
        List<LeaveRequest> result = new ArrayList<>();
        String sql = "SELECT id, roll_no, from_date, to_date, reason, status, applied_on " +
                "FROM leave_requests ORDER BY applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LeaveRequest lr = new LeaveRequest(
                        rs.getString("roll_no"),
                        rs.getString("from_date"),
                        rs.getString("to_date"),
                        rs.getString("reason"));
                lr.setId(rs.getInt("id"));
                lr.setStatus(rs.getString("status"));
                lr.setAppliedOn(rs.getString("applied_on"));
                result.add(lr);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Update the status of a leave request (APPROVED / REJECTED).
     */
    public boolean updateLeaveStatus(int id, String newStatus) {
        String sql = "UPDATE leave_requests SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
