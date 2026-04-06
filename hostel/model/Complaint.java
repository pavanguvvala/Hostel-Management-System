package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model class representing a hostel complaint.
 */
public class Complaint {

    private int id;
    private String rollNo;
    private int roomNo;
    private String type;
    private String description;
    private String status; // SUBMITTED, IN_PROGRESS, RESOLVED
    private String submittedOn;
    private String updatedOn;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Complaint(String rollNo, String type, String description) {
        this.rollNo = rollNo;
        this.type = type;
        this.description = description;
        this.status = "SUBMITTED";
        this.submittedOn = LocalDateTime.now().format(FMT);
        this.updatedOn = this.submittedOn;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public int getRoomNo() {
        return roomNo;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getSubmittedOn() {
        return submittedOn;
    }

    public String getUpdatedOn() {
        return updatedOn;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setRoomNo(int roomNo) {
        this.roomNo = roomNo;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSubmittedOn(String submittedOn) {
        this.submittedOn = submittedOn;
    }

    public void setUpdatedOn(String updatedOn) {
        this.updatedOn = updatedOn;
    }
}
