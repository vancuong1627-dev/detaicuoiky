package common.model;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private int memberId;
    private String fullName;
    private String phone;
    private String email;
    private String memberType;
    private double totalSpent;
    private String createdAt;

    public Member() {}

    public Member(String fullName, String phone, String email, String memberType) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.memberType = memberType;
    }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMemberType() { return memberType; }
    public void setMemberType(String memberType) { this.memberType = memberType; }
    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isVip() { return "VIP".equals(memberType); }

    @Override
    public String toString() { return fullName + " - " + phone; }
}
