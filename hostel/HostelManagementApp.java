package hostel;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;

import javax.swing.*;

public class HostelManagementApp {

    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); 
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize the data store (creates rooms)
        DataStore.getInstance();

        System.out.println("============================================");
        System.out.println("   HOSTEL MANAGEMENT SYSTEM");
        System.out.println("   Starting Application...");
        System.out.println("============================================");

        // Launch Login Page on Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginPage();
            }
        });
    }
}
