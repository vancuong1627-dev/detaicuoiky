package common.model;

import java.io.Serializable;

public class Court implements Serializable {
    private static final long serialVersionUID = 1L;

    private int courtId;
    private String courtName;
    private String courtType;
    private double pricePerHour;
    private String status;
    private String description;

    public Court() {}

    public int getCourtId() { return courtId; }
    public void setCourtId(int courtId) { this.courtId = courtId; }
    public String getCourtName() { return courtName; }
    public void setCourtName(String courtName) { this.courtName = courtName; }
    public String getCourtType() { return courtType; }
    public void setCourtType(String courtType) { this.courtType = courtType; }
    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isBadminton() { return "BADMINTON".equals(courtType); }
    public boolean isFootball() { return "FOOTBALL".equals(courtType); }
    public boolean isAvailable() { return "AVAILABLE".equals(status); }

    @Override
    public String toString() { return courtName; }
}
