package com.example.groupexpensetracker.firestore;

import com.example.groupexpensetracker.models.Expense;
import com.example.groupexpensetracker.models.Member;
import com.example.groupexpensetracker.models.Room;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized Firestore helper.
 *
 * Firestore structure:
 *   rooms/{roomId}
 *     name, code, createdBy, createdAt, memberEmails[], totalAmount
 *
 *   rooms/{roomId}/members/{memberId}
 *     email, joinedAt
 *
 *   rooms/{roomId}/expenses/{expenseId}
 *     title, amount, category, paidBy, date, note, createdBy,
 *     participants[]  ← ✅ NEW: List<String> of lowercase emails
 */
public class FirestoreHelper {

    // ── Callbacks ────────────────────────────────────────────────────────────
    public interface RoomsCallback   { void onResult(List<Room> rooms);       void onError(Exception e); }
    public interface RoomCallback    { void onResult(Room room);              void onError(Exception e); }
    public interface MembersCallback { void onResult(List<Member> members);   void onError(Exception e); }
    public interface ExpensesCallback{ void onResult(List<Expense> expenses); void onError(Exception e); }
    public interface VoidCallback    { void onSuccess();                      void onError(Exception e); }
    public interface BoolCallback    { void onResult(boolean value);          void onError(Exception e); }

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static FirestoreHelper instance;
    private final  FirebaseFirestore db;

    public static FirestoreHelper getInstance() {
        if (instance == null) instance = new FirestoreHelper();
        return instance;
    }
    private FirestoreHelper() { db = FirebaseFirestore.getInstance(); }

    // ── ROOMS ─────────────────────────────────────────────────────────────────

    public void createRoom(Room room, String userEmail, VoidCallback cb) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", room.getName());
        data.put("code", room.getCode());
        data.put("createdBy", userEmail);
        data.put("createdAt", room.getCreatedAt());
        data.put("memberEmails", new ArrayList<String>() {{ add(userEmail); }});
        data.put("totalAmount", 0.0);

        db.collection("rooms").add(data)
                .addOnSuccessListener(docRef -> {
                    room.setId(docRef.getId());
                    Map<String, Object> memberData = new HashMap<>();
                    memberData.put("email",    userEmail);
                    memberData.put("joinedAt", room.getCreatedAt());
                    docRef.collection("members").add(memberData)
                            .addOnSuccessListener(m -> cb.onSuccess())
                            .addOnFailureListener(cb::onError);
                })
                .addOnFailureListener(cb::onError);
    }

    public void getRoomsForUser(String userEmail, RoomsCallback cb) {
        db.collection("rooms")
                .whereArrayContains("memberEmails", userEmail)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Room> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) list.add(docToRoom(doc));
                    cb.onResult(list);
                })
                .addOnFailureListener(cb::onError);
    }

    public void getRoomByCode(String code, RoomCallback cb) {
        db.collection("rooms")
                .whereEqualTo("code", code.trim().toUpperCase())
                .limit(1).get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) cb.onResult(null);
                    else cb.onResult(docToRoom(snap.getDocuments().get(0)));
                })
                .addOnFailureListener(cb::onError);
    }

    public void getRoomById(String roomId, RoomCallback cb) {
        db.collection("rooms").document(roomId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) cb.onResult(docToRoom(doc));
                    else cb.onResult(null);
                })
                .addOnFailureListener(cb::onError);
    }

    public void deleteRoom(String roomId, VoidCallback cb) {
        DocumentReference roomRef = db.collection("rooms").document(roomId);
        roomRef.collection("members").get().addOnSuccessListener(memberSnap ->
            roomRef.collection("expenses").get().addOnSuccessListener(expSnap -> {
                WriteBatch batch = db.batch();
                for (DocumentSnapshot d : memberSnap.getDocuments()) batch.delete(d.getReference());
                for (DocumentSnapshot d : expSnap.getDocuments())    batch.delete(d.getReference());
                batch.delete(roomRef);
                batch.commit()
                        .addOnSuccessListener(v -> cb.onSuccess())
                        .addOnFailureListener(cb::onError);
            }).addOnFailureListener(cb::onError)
        ).addOnFailureListener(cb::onError);
    }

    // ── MEMBERS ───────────────────────────────────────────────────────────────

    public void addMember(String roomId, String userEmail, VoidCallback cb) {
        DocumentReference roomRef = db.collection("rooms").document(roomId);
        Map<String, Object> data = new HashMap<>();
        data.put("email",    userEmail);
        data.put("joinedAt", System.currentTimeMillis());
        roomRef.collection("members").add(data)
                .addOnSuccessListener(doc ->
                    roomRef.update("memberEmails", FieldValue.arrayUnion(userEmail))
                            .addOnSuccessListener(v -> cb.onSuccess())
                            .addOnFailureListener(cb::onError))
                .addOnFailureListener(cb::onError);
    }

    public void getMembers(String roomId, MembersCallback cb) {
        db.collection("rooms").document(roomId).collection("members")
                .get()
                .addOnSuccessListener(snap -> {
                    List<Member> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Member m = new Member();
                        m.setFirestoreId(doc.getId());
                        m.setRoomId(roomId);
                        m.setEmail(doc.getString("email"));
                        Object joinedAt = doc.get("joinedAt");
                        m.setJoinedAt(joinedAt != null ? joinedAt.toString() : "");
                        list.add(m);
                    }
                    cb.onResult(list);
                })
                .addOnFailureListener(cb::onError);
    }

    public void memberExists(String roomId, String name, BoolCallback cb) {
        db.collection("rooms").document(roomId).collection("members")
                .whereEqualTo("name", name).limit(1).get()
                .addOnSuccessListener(snap -> cb.onResult(!snap.isEmpty()))
                .addOnFailureListener(cb::onError);
    }

    // ── EXPENSES ──────────────────────────────────────────────────────────────

    /**
     * Saves an expense including the participants list.
     * ✅ participants are stored as lowercase-trimmed email strings.
     */
    public void addExpense(String roomId, Expense expense, VoidCallback cb) {
        DocumentReference roomRef = db.collection("rooms").document(roomId);

        // Normalise participant emails before persisting
        List<String> normParticipants = new ArrayList<>();
        if (expense.getParticipants() != null) {
            for (String email : expense.getParticipants()) {
                if (email != null && !email.trim().isEmpty()) {
                    normParticipants.add(email.trim().toLowerCase());
                }
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("title",        expense.getTitle());
        data.put("amount",       expense.getAmount());
        data.put("category",     expense.getCategory());
        data.put("paidBy",       expense.getPaidBy() != null
                                     ? expense.getPaidBy().trim().toLowerCase() : "");
        data.put("date",         expense.getDate());
        data.put("note",         expense.getNote());
        data.put("createdBy",    FirebaseAuth.getInstance().getCurrentUser() != null
                                     ? FirebaseAuth.getInstance().getCurrentUser().getEmail() : "");
        data.put("participants", normParticipants); // ✅ stored in Firestore

        roomRef.collection("expenses").add(data)
                .addOnSuccessListener(doc ->
                    roomRef.update("totalAmount", FieldValue.increment(expense.getAmount()))
                            .addOnSuccessListener(v -> cb.onSuccess())
                            .addOnFailureListener(cb::onError))
                .addOnFailureListener(cb::onError);
    }

    /**
     * Reads expenses from Firestore and maps the participants field.
     * ✅ Null-safe: old expenses without participants will have null → fallback in SummaryActivity.
     */
    public void getExpenses(String roomId, ExpensesCallback cb) {
        db.collection("rooms").document(roomId).collection("expenses")
                .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Expense> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Expense e = new Expense();
                        e.setFirestoreId(doc.getId());
                        e.setRoomId(roomId);
                        e.setCreatedBy(doc.getString("createdBy"));
                        e.setTitle(doc.getString("title"));
                        Double amt = doc.getDouble("amount");
                        e.setAmount(amt != null ? amt : 0.0);
                        e.setCategory(doc.getString("category"));
                        e.setPaidBy(doc.getString("paidBy"));
                        e.setDate(doc.getString("date"));
                        e.setNote(doc.getString("note"));

                        // ✅ Read participants — null-safe for old expenses
                        List<?> raw = (List<?>) doc.get("participants");
                        if (raw != null && !raw.isEmpty()) {
                            List<String> parts = new ArrayList<>();
                            for (Object o : raw) {
                                if (o != null) parts.add(o.toString().trim().toLowerCase());
                            }
                            e.setParticipants(parts);
                        }
                        // If null/empty → getParticipants() returns null → SummaryActivity falls back to all members

                        list.add(e);
                    }
                    cb.onResult(list);
                })
                .addOnFailureListener(cb::onError);
    }

    public void deleteExpense(String roomId, Expense expense, VoidCallback cb) {
        DocumentReference roomRef = db.collection("rooms").document(roomId);
        roomRef.collection("expenses").document(expense.getFirestoreId()).delete()
                .addOnSuccessListener(v ->
                    roomRef.update("totalAmount", FieldValue.increment(-expense.getAmount()))
                            .addOnSuccessListener(vv -> cb.onSuccess())
                            .addOnFailureListener(cb::onError))
                .addOnFailureListener(cb::onError);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Room docToRoom(DocumentSnapshot doc) {
        Room r = new Room();
        r.setId(doc.getId());
        r.setName(doc.getString("name"));
        r.setCode(doc.getString("code"));
        r.setCreatedBy(doc.getString("createdBy"));
        r.setCreatedAt(doc.getString("createdAt"));
        Double total = doc.getDouble("totalAmount");
        r.setTotalAmount(total != null ? total : 0.0);
        List<?> emails = (List<?>) doc.get("memberEmails");
        r.setMemberCount(emails != null ? emails.size() : 0);
        return r;
    }
}
