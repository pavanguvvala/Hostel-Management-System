package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


/**
 * Model class representing a hostel notice.
 */
public class Notice {

    private int id;
    private String title;
    private String content;
    private String postedOn;

    public Notice(int id, String title, String content, String postedOn) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.postedOn = postedOn;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getPostedOn() {
        return postedOn;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setPostedOn(String postedOn) {
        this.postedOn = postedOn;
    }
}
