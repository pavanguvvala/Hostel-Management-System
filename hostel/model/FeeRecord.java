package hostel.model;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


/**
 * Model class representing a single fee term/installment.
 */
public class FeeRecord {

    private String termName;
    private int amount;
    private String status; // PAID, DUE
    private String paymentDate; // null if not paid

    public FeeRecord(String termName, int amount, String status, String paymentDate) {
        this.termName = termName;
        this.amount = amount;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    // Getters
    public String getTermName() {
        return termName;
    }

    public int getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    // Setters
    public void setTermName(String termName) {
        this.termName = termName;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }
}
