package hostel.dao;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    private static DataStore instance;
    private Map<String, Student> students; // Key: rollNo
    private List<Room> rooms;

    private DataStore() {
        students = new HashMap<>();
        rooms = new ArrayList<>();
        initializeRooms();
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    private void initializeRooms() {
        int roomNumber = 101;

        // Floor 1: AC rooms
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(roomNumber++, 1, "AC", "2 Share"));
        }
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(roomNumber++, 1, "AC", "4 Share"));
        }
        for (int i = 0; i < 3; i++) {
            rooms.add(new Room(roomNumber++, 1, "AC", "6 Share"));
        }

        // Floor 2: Non-AC rooms
        roomNumber = 201;
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(roomNumber++, 2, "Non-AC", "2 Share"));
        }
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(roomNumber++, 2, "Non-AC", "4 Share"));
        }
        for (int i = 0; i < 5; i++) {
            rooms.add(new Room(roomNumber++, 2, "Non-AC", "6 Share"));
        }

        // Floor 3: Mixed rooms
        roomNumber = 301;
        for (int i = 0; i < 3; i++) {
            rooms.add(new Room(roomNumber++, 3, "AC", "2 Share"));
        }
        for (int i = 0; i < 3; i++) {
            rooms.add(new Room(roomNumber++, 3, "AC", "4 Share"));
        }
        for (int i = 0; i < 2; i++) {
            rooms.add(new Room(roomNumber++, 3, "AC", "6 Share"));
        }
        for (int i = 0; i < 4; i++) {
            rooms.add(new Room(roomNumber++, 3, "Non-AC", "2 Share"));
        }
        for (int i = 0; i < 4; i++) {
            rooms.add(new Room(roomNumber++, 3, "Non-AC", "4 Share"));
        }
        for (int i = 0; i < 4; i++) {
            rooms.add(new Room(roomNumber++, 3, "Non-AC", "6 Share"));
        }
    }

    // Student operations
    public void addStudent(Student student) {
        students.put(student.getRollNo(), student);
    }

    public Student getStudent(String rollNo) {
        return students.get(rollNo);
    }

    public boolean isRegistered(String rollNo) {
        return students.containsKey(rollNo);
    }

    // Room operations
    public Room getAvailableRoom(String type, String shareType) {
        for (Room room : rooms) {
            if (!room.isOccupied() && room.getType().equals(type) && room.getShareType().equals(shareType)) {
                return room;
            }
        }
        return null;
    }

    public List<Room> getAvailableRooms(String type, String shareType) {
        List<Room> available = new ArrayList<>();
        for (Room room : rooms) {
            if (!room.isOccupied() && room.getType().equals(type) && room.getShareType().equals(shareType)) {
                available.add(room);
            }
        }
        return available;
    }

    public void occupyRoom(int roomNo) {
        for (Room room : rooms) {
            if (room.getRoomNo() == roomNo) {
                room.setOccupied(true);
                break;
            }
        }
    }

    /**
     * Find a room by its number.
     * 
     * @return the Room object, or null if not found
     */
    public Room getRoomByNo(int roomNo) {
        for (Room room : rooms) {
            if (room.getRoomNo() == roomNo) {
                return room;
            }
        }
        return null;
    }

    // Get price based on room type and share
    public static int getPrice(String type, String shareType) {
        if (type.equals("AC")) {
            switch (shareType) {
                case "2 Share":
                    return 120000;
                case "4 Share":
                    return 90000;
                case "6 Share": // Added 6-share AC price
                    return 75000;
                default:
                    return 0;
            }
        } else {
            switch (shareType) {
                case "2 Share":
                    return 80000;
                case "4 Share":
                    return 60000;
                case "6 Share":
                    return 45000;
                default:
                    return 0;
            }
        }
    }
}
