package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


public class Student {
    private String name;
    private String rollNo;
    private String mobileNo;
    private String email;
    private String dob;
    private String password;
    private int roomNo;
    private String roomType; // "AC" or "Non-AC"
    private String shareType; // "2 Share", "4 Share", "6 Share"
    private int floorNo;
    private String bookingDate;
    private String department;
    private int year;
    private String address;

    public Student(String name, String rollNo, String mobileNo, String email, String dob) {
        this.name = name;
        this.rollNo = rollNo;
        this.mobileNo = mobileNo;
        this.email = email;
        this.dob = dob;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public String getEmail() {
        return email;
    }

    public String getDob() {
        return dob;
    }

    public String getPassword() {
        return password;
    }

    public int getRoomNo() {
        return roomNo;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getShareType() {
        return shareType;
    }

    public int getFloorNo() {
        return floorNo;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public String getDepartment() {
        return department;
    }

    public int getYear() {
        return year;
    }

    public String getAddress() {
        return address;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRoomNo(int roomNo) {
        this.roomNo = roomNo;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public void setShareType(String shareType) {
        this.shareType = shareType;
    }

    public void setFloorNo(int floorNo) {
        this.floorNo = floorNo;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Student{name='" + name + "', rollNo='" + rollNo + "', room=" + roomNo +
                ", type='" + roomType + "', share='" + shareType + "', floor=" + floorNo + "}";
    }
}
