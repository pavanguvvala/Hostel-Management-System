package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


/**
 * Model class representing a day's mess menu.
 */
public class MessMenu {

    private int id;
    private String date; // format: yyyy-MM-dd
    private String lunchItems;
    private String dinnerItems;

    public MessMenu() {
    }

    public MessMenu(int id, String date, String lunchItems, String dinnerItems) {
        this.id = id;
        this.date = date;
        this.lunchItems = lunchItems;
        this.dinnerItems = dinnerItems;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public String getLunchItems() {
        return lunchItems;
    }

    public String getDinnerItems() {
        return dinnerItems;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setLunchItems(String lunchItems) {
        this.lunchItems = lunchItems;
    }

    public void setDinnerItems(String dinnerItems) {
        this.dinnerItems = dinnerItems;
    }
}
