package ir.ac.kntu.domain.model;

import java.sql.Timestamp;

public class OrderHistory {
    private int orderHisId;
    private String status;
    private Timestamp changedAt;
    private String note;

    public int getId() {
        return orderHisId;
    }

    public void setId(int orderHisId) {
        this.orderHisId = orderHisId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Timestamp changedAt) {
        this.changedAt = changedAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
