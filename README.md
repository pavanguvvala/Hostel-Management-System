# 🏠 Hostel Management System

A comprehensive **Java Swing** desktop application for managing hostel operations, built with a **MySQL** backend. The system provides dedicated portals for both **Students** and **Wardens**, connected through a shared database for real-time, 360° communication.

---

## ✨ Features

### 🎓 Student Portal
| Feature | Description |
|---|---|
| **Profile** | View personal info, assigned room, and contact details |
| **Fee Payment** | View transaction history, check dues, and make payments |
| **Leave Application** | Apply for leave with date pickers; track approval status |
| **Complaints** | Raise and track complaints (Electrical, Plumbing, Furniture, etc.) |
| **Notice Board** | View official alerts and announcements from the warden |
| **Mess Menu** | Daily meal schedule (Breakfast, Lunch, Snacks, Dinner) |
| **Entry Log** | Record of hostel gate entry/exit timestamps |
| **Emergency Contacts** | Quick access to campus security, hospital, and ambulance numbers |

### 🛡️ Warden Portal
| Feature | Description |
|---|---|
| **Complaint Management** | Review all student complaints; update status (In Progress / Resolved) |
| **Leave Approvals** | Approve or reject student leave requests with reasoning |
| **Notice Board** | Post new notices and announcements to all students |
| **Entry Log Monitoring** | Monitor student movement via entry/exit data |

### 📝 Registration & Booking Flow
1. **Registration Form** — Name, Email, Phone, Date of Birth
2. **Room Selection** — Browse available rooms by floor, type (AC/Non-AC), and sharing (2/4/6 Share)
3. **Payment** — Professional pricing summary and secure fee payment
4. **Set Password** — Choose a password for future logins
5. **Acknowledgement** — Booking confirmation screen

---

## 🏗️ Architecture

```
Java_proj/
├── hostel/
│   ├── HostelManagementApp.java      # Application entry point
│   ├── model/                         # Data models (POJOs)
│   │   ├── User.java
│   │   ├── Student.java
│   │   ├── Room.java
│   │   ├── Complaint.java
│   │   ├── LeaveRequest.java
│   │   ├── FeeRecord.java
│   │   ├── EntryLog.java
│   │   ├── MessMenu.java
│   │   └── Notice.java
│   ├── dao/                           # Data Access Objects (JDBC)
│   │   ├── DBConnection.java
│   │   ├── DataStore.java
│   │   ├── UserDAO.java
│   │   ├── StudentDAO.java
│   │   ├── ComplaintDAO.java
│   │   ├── LeaveDAO.java
│   │   ├── FeeDAO.java
│   │   ├── EntryLogDAO.java
│   │   ├── MessMenuDAO.java
│   │   └── NoticeDAO.java
│   ├── ui/                            # Swing UI components (26 screens)
│   │   ├── LoginPage.java
│   │   ├── RegistrationPage.java
│   │   ├── DashboardPage.java
│   │   ├── RoomSelectionPage.java
│   │   ├── PaymentPage.java
│   │   ├── ProfilePanel.java
│   │   ├── FeePanel.java
│   │   ├── LeavePanel.java
│   │   ├── ComplaintPanel.java
│   │   ├── NoticePanel.java
│   │   ├── MessMenuPanel.java
│   │   ├── EntryLogPanel.java
│   │   ├── EmergencyPanel.java
│   │   ├── WardenDashboardPage.java
│   │   ├── WardenComplaintPanel.java
│   │   ├── WardenLeavePanel.java
│   │   ├── WardenNoticePanel.java
│   │   ├── WardenEntryLogPanel.java
│   │   └── ... (more UI components)
│   ├── db/
│   │   └── schema.sql
│   └── resources/
│       └── logo.png
├── lib/
│   └── mysql-connector-j-9.6.0.jar    # MySQL JDBC driver
├── db_creation.sql                     # Full database setup script
├── db_insertion_records.sql            # Sample data records
└── README.md
```

The project follows a clean **MVC (Model-View-Controller)** pattern:
- **Model** — Java POJOs representing database entities
- **View** — Java Swing UI screens and panels
- **Controller/DAO** — Data Access Objects handling all JDBC operations

---

## 🗄️ Database Schema

The system uses **MySQL** with the following **9 tables**:

| Table | Purpose |
|---|---|
| `users` | Authentication & role management (Student / Warden) |
| `rooms` | Room inventory with floor, type (AC/Non-AC), sharing, and occupancy |
| `student` | Extended student profile with room booking details |
| `leave_requests` | Student leave applications with approval workflow |
| `complaints` | Student complaints with resolution tracking |
| `fees` | Term-wise fee records (Paid / Due) |
| `entry_log` | Gate entry/exit timestamps |
| `notices` | Hostel notice board |
| `mess_menu` | Daily mess menu (Lunch & Dinner) |

**Pre-populated data**: 48 rooms across 3 floors + sample notices.

---

## 🚀 Getting Started

### Prerequisites
- **Java JDK** 8 or higher
- **MySQL** 5.7+ or 8.0+
- **MySQL Workbench** (recommended for database setup)

### 1. Clone the Repository
```bash
git clone https://github.com/pavanguvvala/Hostel-Management-System.git
cd Hostel-Management-System
```

### 2. Set Up the Database
Open MySQL Workbench and run the database setup script:
```sql
SOURCE db_creation.sql;
```
This will create the `hostel_management` database, all tables, and pre-populate rooms and sample notices.

Optionally, load sample student records:
```sql
SOURCE db_insertion_records.sql;
```

### 3. Configure Database Connection
Update the database credentials in `hostel/dao/DBConnection.java` to match your MySQL setup:
```java
private static final String URL = "jdbc:mysql://localhost:3306/hostel_management";
private static final String USER = "root";
private static final String PASSWORD = "your_password";
```

### 4. Compile & Run

**Using Command Line:**
```bash
# Compile all Java files
javac -cp "lib/mysql-connector-j-9.6.0.jar" hostel/model/*.java hostel/dao/*.java hostel/ui/*.java hostel/HostelManagementApp.java

# Run the application
java -cp ".;lib/mysql-connector-j-9.6.0.jar" hostel.HostelManagementApp
```
> **Note:** On Linux/Mac, use `:` instead of `;` in the classpath separator.

**Using an IDE (IntelliJ / Eclipse / VS Code):**
1. Import the project folder
2. Add `lib/mysql-connector-j-9.6.0.jar` to your project's classpath
3. Run `hostel.HostelManagementApp` as the main class

### 5. Default Warden Login
```
Username: WARDEN001
Password: warden123
Role: Warden
```

---

## 🔄 How it Works — 360° Connectivity

The Student and Warden portals communicate in real-time through the shared MySQL database:

```
Student Action          →  Database  →  Warden View
─────────────────────────────────────────────────────
Files a complaint       →  Stored    →  Appears in Warden's list
Applies for leave       →  Stored    →  Shows in pending approvals

Warden Action           →  Database  →  Student View
─────────────────────────────────────────────────────
Resolves complaint      →  Updated   →  Status shows "Resolved"
Approves/Rejects leave  →  Updated   →  Student sees the decision
Posts a notice          →  Stored    →  Visible on student Notice Board
```

---

## 🛠️ Tech Stack

| Component | Technology |
|---|---|
| **Language** | Java (JDK 8+) |
| **GUI Framework** | Java Swing |
| **Database** | MySQL |
| **JDBC Driver** | MySQL Connector/J 9.6.0 |
| **Architecture** | MVC Pattern with DAO Layer |

---

## 📸 Modules Overview

- **Login Page** — Role-based login (Student / Warden) with registration link
- **Student Dashboard** — Sidebar navigation with 8 feature panels
- **Warden Dashboard** — Management interface for overseeing hostel operations
- **Room Selection** — Visual room picker with real-time availability
- **Payment Page** — Fee breakdown with secure payment flow
- **Themed Dialogs** — Consistent, professional dialog boxes throughout

---

## 📄 License

This project is open source and available for educational purposes.

---

## 👤 Author

**Pavan Guvvala**

- GitHub: [@pavanguvvala](https://github.com/pavanguvvala)
