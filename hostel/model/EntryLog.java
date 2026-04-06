package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


/**
 * Model class representing a hostel gate entry/exit log.
 */
public class EntryLog {

    private int id;
    private String rollNo;
    private String entryTime;
    private String exitTime;

    public EntryLog(int id, String rollNo, String entryTime, String exitTime) {
        this.id = id;
        this.rollNo = rollNo;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    public int getId() {
        return id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getEntryTime() {
        return entryTime;
    }

    public String getExitTime() {
        return exitTime;
    }
}
