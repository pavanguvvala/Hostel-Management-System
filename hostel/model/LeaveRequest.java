package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model class representing a leave request.
 */
public class LeaveRequest {

    private int id;
    private String rollNo;
    private String fromDate;
    private String toDate;
    private String reason;
    private String status; // PENDING, APPROVED, REJECTED
    private String appliedOn;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public LeaveRequest(String rollNo, String fromDate, String toDate, String reason) {
        this.rollNo = rollNo;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = "PENDING";
        this.appliedOn = LocalDateTime.now().format(FMT);
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getFromDate() {
        return fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public String getReason() {
        return reason;
    }

    public String getStatus() {
        return status;
    }

    public String getAppliedOn() {
        return appliedOn;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAppliedOn(String appliedOn) {
        this.appliedOn = appliedOn;
    }
}
