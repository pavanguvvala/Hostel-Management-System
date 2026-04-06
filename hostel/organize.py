import os
import shutil

base_dir = r"c:\Users\ASUS\OneDrive\Desktop\Java_proj\hostel"

categories = {
    "ui": [
        "AcknowledgementPage.java", "ComplaintPanel.java", "DashboardPage.java", 
        "DateChooser.java", "EmergencyPanel.java", "EntryLogPanel.java", 
        "FeePanel.java", "FeePaymentDialog.java", "LeaveDateChooser.java", 
        "LeavePanel.java", "LoginPage.java", "MessMenuPanel.java", 
        "NoticePanel.java", "PaymentPage.java", "ProfilePanel.java", 
        "RegistrationPage.java", "RoomSelectionPage.java", "SetPasswordPage.java", 
        "TermsPage.java", "ThemedDialog.java", "WardenComplaintPanel.java", 
        "WardenDashboardPage.java", "WardenEntryLogPanel.java", 
        "WardenLeavePanel.java", "WardenNoticePanel.java", "WindowState.java"
    ],
    "model": [
        "Complaint.java", "EntryLog.java", "FeeRecord.java", "LeaveRequest.java", 
        "MessMenu.java", "Notice.java", "Room.java", "Student.java", "User.java"
    ],
    "dao": [
        "ComplaintDAO.java", "DBConnection.java", "DataStore.java", 
        "EntryLogDAO.java", "FeeDAO.java", "LeaveDAO.java", "MessMenuDAO.java", 
        "NoticeDAO.java", "StudentDAO.java", "UserDAO.java"
    ],
    "db": [
        "schema.sql"
    ]
}

# Create dirs
for cat in categories:
    os.makedirs(os.path.join(base_dir, cat), exist_ok=True)

for cat, files in categories.items():
    for f in files:
        src = os.path.join(base_dir, f)
        if os.path.exists(src):
            dst = os.path.join(base_dir, cat, f)
            shutil.move(src, dst)

# Now update package declarations and imports
def update_java_file(filepath, cat):
    with open(filepath, "r", encoding="utf-8") as f:
        content = f.read()
    
    old_pkg = "package hostel;"
    new_pkg = f"package hostel.{cat};" if cat else "package hostel;"
    
    if old_pkg in content:
        content = content.replace(old_pkg, new_pkg)
        
        # Insert imports for all common packages just after package declaration
        # We also need to add standard imports if they already existed, but we are just inserting.
        # It's safely appended right after the new package declaration.
        imports = "\nimport hostel.model.*;\nimport hostel.dao.*;\nimport hostel.ui.*;\n"
        content = content.replace(new_pkg, new_pkg + imports)
    
    with open(filepath, "w", encoding="utf-8") as f:
        f.write(content)

for cat, files in categories.items():
    if cat == "db": continue
    for f in files:
        filepath = os.path.join(base_dir, cat, f)
        if os.path.exists(filepath):
            update_java_file(filepath, cat)

# Also update HostelManagementApp.java
app_path = os.path.join(base_dir, "HostelManagementApp.java")
if os.path.exists(app_path):
    update_java_file(app_path, "")

print("Done organizing files.")
