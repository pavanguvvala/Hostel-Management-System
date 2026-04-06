package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


public class Room {
    private int roomNo;
    private int floorNo;
    private String type;       // "AC" or "Non-AC"
    private String shareType;  // "2 Share", "4 Share", "6 Share"
    private boolean occupied;

    public Room(int roomNo, int floorNo, String type, String shareType) {
        this.roomNo = roomNo;
        this.floorNo = floorNo;
        this.type = type;
        this.shareType = shareType;
        this.occupied = false;
    }

    // Getters
    public int getRoomNo() { return roomNo; }
    public int getFloorNo() { return floorNo; }
    public String getType() { return type; }
    public String getShareType() { return shareType; }
    public boolean isOccupied() { return occupied; }

    // Setters
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    @Override
    public String toString() {
        return "Room " + roomNo + " (Floor " + floorNo + ", " + type + " - " + shareType + ")";
    }
}
