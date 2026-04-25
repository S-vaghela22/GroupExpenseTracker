package com.example.groupexpensetracker.models;

public class Room {
    private String id;          // Firestore document ID
    private String name;
    private String code;
    private String createdBy;
    private String createdAt;
    private int    memberCount; // denormalized — pre-loaded for list display
    private double totalAmount; // denormalized — pre-loaded for list display

    public Room() {}

    public Room(String name, String code, String createdBy, String createdAt) {
        this.name = name;
        this.code = code;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public String getId()          { return id; }
    public String getName()        { return name; }
    public String getCode()        { return code; }
    public String getCreatedBy()   { return createdBy; }
    public String getCreatedAt()   { return createdAt; }
    public int    getMemberCount() { return memberCount; }
    public double getTotalAmount() { return totalAmount; }

    public void setId(String id)                { this.id = id; }
    public void setName(String name)            { this.name = name; }
    public void setCode(String code)            { this.code = code; }
    public void setCreatedBy(String createdBy)  { this.createdBy = createdBy; }
    public void setCreatedAt(String createdAt)  { this.createdAt = createdAt; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }
    public void setTotalAmount(double total)    { this.totalAmount = total; }
}
