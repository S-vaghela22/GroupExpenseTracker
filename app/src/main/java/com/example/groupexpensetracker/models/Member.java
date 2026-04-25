package com.example.groupexpensetracker.models;

public class Member {
    private String firestoreId; // Firestore document ID
    private String roomId;      // parent room's Firestore ID
    private String name;
    private String joinedAt;
    private String email;

    public Member() {}

    public Member(String roomId, String name, String joinedAt) {
        this.roomId   = roomId;
        this.name     = name;
        this.joinedAt = joinedAt;
    }
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public String getFirestoreId() { return firestoreId; }
    public String getRoomId()      { return roomId; }
    public String getName()        { return name; }
    public String getJoinedAt()    { return joinedAt; }

    public void setFirestoreId(String firestoreId) { this.firestoreId = firestoreId; }
    public void setRoomId(String roomId)           { this.roomId = roomId; }
    public void setName(String name)               { this.name = name; }
    public void setJoinedAt(String joinedAt)       { this.joinedAt = joinedAt; }
}
