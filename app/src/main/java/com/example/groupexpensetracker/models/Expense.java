package com.example.groupexpensetracker.models;

import java.util.List;

public class Expense {
    private String firestoreId;
    private String roomId;
    private String title;
    private double amount;
    private String category;
    private String createdBy;
    private String paidBy;
    private String date;
    private String note;
    private List<String> participants; // ✅ NEW: emails of members involved in this expense

    public Expense() {}

    public Expense(String roomId, String title, double amount, String category,
                   String paidBy, String date, String note, List<String> participants) {
        this.roomId       = roomId;
        this.title        = title;
        this.amount       = amount;
        this.category     = category;
        this.paidBy       = paidBy;
        this.date         = date;
        this.note         = note;
        this.participants = participants;
    }

    public String       getCreatedBy()                        { return createdBy; }
    public void         setCreatedBy(String createdBy)        { this.createdBy = createdBy; }
    public String       getFirestoreId()                      { return firestoreId; }
    public void         setFirestoreId(String firestoreId)    { this.firestoreId = firestoreId; }
    public String       getRoomId()                           { return roomId; }
    public void         setRoomId(String roomId)              { this.roomId = roomId; }
    public String       getTitle()                            { return title; }
    public void         setTitle(String title)                { this.title = title; }
    public double       getAmount()                           { return amount; }
    public void         setAmount(double amount)              { this.amount = amount; }
    public String       getCategory()                         { return category; }
    public void         setCategory(String category)          { this.category = category; }
    public String       getPaidBy()                           { return paidBy; }
    public void         setPaidBy(String paidBy)              { this.paidBy = paidBy; }
    public String       getDate()                             { return date; }
    public void         setDate(String date)                  { this.date = date; }
    public String       getNote()                             { return note; }
    public void         setNote(String note)                  { this.note = note; }
    public List<String> getParticipants()                     { return participants; }
    public void         setParticipants(List<String> participants) { this.participants = participants; }
}
