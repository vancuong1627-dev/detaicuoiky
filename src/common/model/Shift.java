package common.model;

import java.io.Serializable;

public class Shift implements Serializable {
    private static final long serialVersionUID = 1L;

    private int userId;
    private String userName;
    private String date;
    private String shiftType; // MORNING, AFTERNOON, EVENING
    private String startTime;
    private String endTime;

    public Shift() {}

    public Shift(int userId, String userName, String date, String shiftType, String startTime, String endTime) {
        this.userId = userId;
        this.userName = userName;
        this.date = date;
        this.shiftType = shiftType;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getShiftType() { return shiftType; }
    public void setShiftType(String shiftType) { this.shiftType = shiftType; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getShiftLabel() {
        switch (shiftType) {
            case "MORNING": return "Sang (06:00-14:00)";
            case "AFTERNOON": return "Chieu (14:00-22:00)";
            case "EVENING": return "Toi (22:00-06:00)";
            default: return shiftType;
        }
    }
}
