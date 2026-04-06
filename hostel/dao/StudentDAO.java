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
 * Data Access Object for Student profile operations.
 * Uses PreparedStatement only — no raw SQL queries.
 */
public class StudentDAO {

    /**
     * Fetch a student profile from the database by roll number.
     * Returns null if not found.
     */
    public Student getStudentByRollNo(String rollNo) {
        String sql = "SELECT roll_no, name, email, phone, dob, department, year, address, " +
                "room_no, room_type, share_type, floor_no, booking_date, password FROM student WHERE roll_no = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student(
                            rs.getString("name"),
                            rs.getString("roll_no"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("dob"));
                    student.setDepartment(rs.getString("department"));
                    student.setYear(rs.getInt("year"));
                    student.setAddress(rs.getString("address"));
                    student.setRoomNo(rs.getInt("room_no"));
                    student.setRoomType(rs.getString("room_type"));
                    student.setShareType(rs.getString("share_type"));
                    student.setFloorNo(rs.getInt("floor_no"));
                    student.setBookingDate(rs.getString("booking_date"));
                    student.setPassword(rs.getString("password"));
                    return student;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update the student's editable profile fields in the database.
     * Roll number is used as the WHERE key and is NOT updated.
     * 
     * @return true if update succeeded, false otherwise
     */
    public boolean updateStudentProfile(Student student) {
        String sql = "UPDATE student SET name = ?, email = ?, phone = ?, department = ?, year = ?, address = ? WHERE roll_no = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getMobileNo());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getYear());
            ps.setString(6, student.getAddress());
            ps.setString(7, student.getRollNo());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Insert a new student into the database.
     * Includes room booking details (room_type, share_type, floor_no,
     * booking_date).
     * 
     * @return true if insert succeeded, false otherwise
     */
    public boolean insertStudent(Student student) {
        String sql = "INSERT INTO student (roll_no, name, email, phone, dob, department, year, address, " +
                "room_no, room_type, share_type, floor_no, booking_date, password) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getRollNo());
            ps.setString(2, student.getName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getMobileNo());
            ps.setString(5, student.getDob());
            ps.setString(6, student.getDepartment());
            ps.setInt(7, student.getYear());
            ps.setString(8, student.getAddress());
            ps.setInt(9, student.getRoomNo());
            ps.setString(10, student.getRoomType());
            ps.setString(11, student.getShareType());
            ps.setInt(12, student.getFloorNo());
            ps.setString(13, student.getBookingDate());
            ps.setString(14, student.getPassword());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update the room's occupied count in the rooms table.
     * Increments the 'occupied' column by 1.
     * 
     * @return true if update succeeded
     */
    public boolean incrementRoomOccupancy(int roomNo) {
        String sql = "UPDATE rooms SET occupied = occupied + 1 WHERE room_no = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomNo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check if a room still has capacity available.
     * 
     * @return true if room has space
     */
    public boolean isRoomAvailable(int roomNo) {
        String sql = "SELECT occupied, capacity FROM rooms WHERE room_no = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("occupied") < rs.getInt("capacity");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get all rooms of a given type and share type that still have capacity.
     * Queries the DB 'rooms' table where occupied < capacity.
     *
     * @return list of available Room objects
     */
    public List<Room> getAvailableRoomsByTypeAndShare(String type, String shareType) {
        List<Room> available = new ArrayList<>();
        String sql = "SELECT room_no, floor_no, type, share_type FROM rooms " +
                "WHERE type = ? AND share_type = ? AND occupied < capacity ORDER BY room_no";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, shareType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    available.add(new Room(
                            rs.getInt("room_no"),
                            rs.getInt("floor_no"),
                            rs.getString("type"),
                            rs.getString("share_type")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return available;
    }
}
