package hostel.dao;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for fee operations.
 * Splits the total hostel fee into 3 equal terms.
 * Term 1 is auto-paid at booking. Terms 2 & 3 are DUE.
 * Backed by the 'fees' table in MySQL.
 */
public class FeeDAO {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Get the fee breakdown for a student from the database.
     * If no records exist yet (first time), initializes them.
     */
    public List<FeeRecord> getFeeDetails(Student student) {
        List<FeeRecord> fees = getFeesByRollNo(student.getRollNo());
        if (fees.isEmpty()) {
            initializeFees(student);
            fees = getFeesByRollNo(student.getRollNo());
        }
        return fees;
    }

    /**
     * Fetch fee records from the database for a student.
     */
    private List<FeeRecord> getFeesByRollNo(String rollNo) {
        List<FeeRecord> fees = new ArrayList<>();
        String sql = "SELECT term_name, amount, status, payment_date FROM fees WHERE roll_no = ? ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    fees.add(new FeeRecord(
                            rs.getString("term_name"),
                            rs.getInt("amount"),
                            rs.getString("status"),
                            rs.getString("payment_date")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fees;
    }

    /**
     * Pay a specific term for a student.
     * 
     * @return true on success
     */
    public boolean payTerm(String rollNo, int termIndex) {
        // Get the term name for this index
        List<FeeRecord> fees = getFeesByRollNo(rollNo);
        if (termIndex < 0 || termIndex >= fees.size())
            return false;

        FeeRecord record = fees.get(termIndex);
        if (!"DUE".equals(record.getStatus()))
            return false;

        String payDate = LocalDate.now().format(FMT);
        String sql = "UPDATE fees SET status = 'PAID', payment_date = ? WHERE roll_no = ? AND term_name = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payDate);
            ps.setString(2, rollNo);
            ps.setString(3, record.getTermName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Calculate total paid amount for a student.
     */
    public int getTotalPaid(String rollNo) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM fees WHERE roll_no = ? AND status = 'PAID'";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Calculate total due amount for a student.
     */
    public int getTotalDue(String rollNo) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM fees WHERE roll_no = ? AND status = 'DUE'";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get overall payment status.
     */
    public String getOverallStatus(String rollNo) {
        int due = getTotalDue(rollNo);
        int paid = getTotalPaid(rollNo);
        if (due == 0)
            return "PAID";
        if (paid > 0)
            return "PARTIAL";
        return "DUE";
    }

    /**
     * Initialize 3-term fee records for a newly registered student.
     * Term 1 is auto-marked as PAID (admission fee).
     */
    public void initializeFees(Student student) {
        int totalFee = DataStore.getPrice(student.getRoomType(), student.getShareType());
        int termAmount = totalFee / 3;
        int remainder = totalFee - (termAmount * 3);

        String bookingDate = student.getBookingDate() != null ? student.getBookingDate() : LocalDate.now().format(FMT);

        String sql = "INSERT INTO fees (roll_no, term_name, amount, status, payment_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            // Term 1: PAID at booking
            ps.setString(1, student.getRollNo());
            ps.setString(2, "Term 1 (Admission)");
            ps.setInt(3, termAmount + remainder);
            ps.setString(4, "PAID");
            ps.setString(5, bookingDate);
            ps.addBatch();

            // Term 2: DUE
            ps.setString(1, student.getRollNo());
            ps.setString(2, "Term 2 (Mid-Semester)");
            ps.setInt(3, termAmount);
            ps.setString(4, "DUE");
            ps.setString(5, null);
            ps.addBatch();

            // Term 3: DUE
            ps.setString(1, student.getRollNo());
            ps.setString(2, "Term 3 (Final)");
            ps.setInt(3, termAmount);
            ps.setString(4, "DUE");
            ps.setString(5, null);
            ps.addBatch();

            ps.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
