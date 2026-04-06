package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


/**
 * Model class representing a user in the system.
 * Maps to the 'users' table in the database.
 */
public class User {

    private String rollNo;
    private String name;
    private String email;
    private String phone;
    private String password;
    private String department;
    private String year;
    private String role; // "STUDENT" or "WARDEN"
    private int roomNo;

    public User() {
    }

    public User(String rollNo, String name, String email, String phone,
            String password, String department, String year, String role, int roomNo) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.department = department;
        this.year = year;
        this.role = role;
        this.roomNo = roomNo;
    }

    // Getters
    public String getRollNo() {
        return rollNo;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    public String getDepartment() {
        return department;
    }

    public String getYear() {
        return year;
    }

    public String getRole() {
        return role;
    }

    public int getRoomNo() {
        return roomNo;
    }

    // Setters
    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setRoomNo(int roomNo) {
        this.roomNo = roomNo;
    }

    @Override
    public String toString() {
        return "User{rollNo='" + rollNo + "', name='" + name + "', role='" + role + "', room=" + roomNo + "}";
    }
}
