package com.example.groupexpensetracker.activities;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.adapters.SummaryAdapter;
import com.example.groupexpensetracker.firestore.FirestoreHelper;
import com.example.groupexpensetracker.models.Expense;
import com.example.groupexpensetracker.models.Member;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummaryActivity extends AppCompatActivity {

    private FirestoreHelper fs;
    private ProgressDialog  progressDialog;
    private String          roomId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Expense Summary");
        }

        fs     = FirestoreHelper.getInstance();
        roomId = getIntent().getStringExtra("room_id");

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading summary…");
        progressDialog.setCancelable(false);

        loadSummary();
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void loadSummary() {
        progressDialog.show();
        fs.getMembers(roomId, new FirestoreHelper.MembersCallback() {
            @Override
            public void onResult(List<Member> members) {
                fs.getExpenses(roomId, new FirestoreHelper.ExpensesCallback() {
                    @Override
                    public void onResult(List<Expense> expenses) {
                        progressDialog.dismiss();
                        renderSummary(members, expenses);
                    }
                    @Override
                    public void onError(Exception e) {
                        progressDialog.dismiss();
                        Toast.makeText(SummaryActivity.this,
                                "Expense error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override
            public void onError(Exception e) {
                progressDialog.dismiss();
                Toast.makeText(SummaryActivity.this,
                        "Member error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────


    private void renderSummary(List<Member> members, List<Expense> expenses) {

        if (members  == null) members  = new ArrayList<>();
        if (expenses == null) expenses = new ArrayList<>();

        // Build normalised email map:  lowercase-trimmed → original display string
        Map<String, String> memberMap = new HashMap<>();
        for (Member m : members) {
            if (m.getEmail() != null && !m.getEmail().isEmpty()) {
                memberMap.put(m.getEmail().trim().toLowerCase(), m.getEmail().trim());
            }
        }
        List<String> allMemberNorm = new ArrayList<>(memberMap.keySet());

        // Initialise every member's balance at 0
        Map<String, Double> balance = new HashMap<>();
        for (String norm : allMemberNorm) balance.put(norm, 0.0);

        double grandTotal = 0;

        for (Expense e : expenses) {
            double amount = e.getAmount();
            grandTotal += amount;

            // Who used this expense?
            List<String> participants = resolveParticipants(e, allMemberNorm);
            if (participants.isEmpty()) continue;

            double share = Math.round((amount / participants.size()) * 100.0) / 100.0;

            // ✅ Credit full amount to payer
            String payerNorm = e.getPaidBy() != null
                    ? e.getPaidBy().trim().toLowerCase() : "";
            if (balance.containsKey(payerNorm)) {
                balance.put(payerNorm, balance.get(payerNorm) + amount);
            }

            // ✅ Debit each participant's share (payer included only if they are in participants)
            for (String pNorm : participants) {
                if (balance.containsKey(pNorm)) {
                    balance.put(pNorm, balance.get(pNorm) - share);
                }
            }
        }

        // Header totals
        ((TextView) findViewById(R.id.tv_summary_total))
                .setText(String.format("Total: ₹%.2f", grandTotal));
        double avg = !members.isEmpty()
                ? Math.round((grandTotal / members.size()) * 100.0) / 100.0 : 0;
        ((TextView) findViewById(R.id.tv_summary_per_person))
                .setText(String.format("Avg per Person: ₹%.2f", avg));

        // Build one row per member, preserving list order
        List<String[]> summaryRows = new ArrayList<>();
        for (Member m : members) {
            if (m.getEmail() == null || m.getEmail().isEmpty()) continue;

            String norm = m.getEmail().trim().toLowerCase();
            double bal  = Math.round(
                    (balance.containsKey(norm) ? balance.get(norm) : 0.0) * 100.0) / 100.0;

            // Total actually paid by this member (for display)
            double paid = 0;
            for (Expense e : expenses) {
                if (e.getPaidBy() != null &&
                        e.getPaidBy().trim().equalsIgnoreCase(norm)) {
                    paid += e.getAmount();
                }
            }

            String balText = bal > 0
                    ? String.format("Gets ₹%.2f", bal)
                    : bal < 0
                    ? String.format("Owes ₹%.2f", Math.abs(bal))
                    : "Settled ₹0.00";

            summaryRows.add(new String[]{
                    m.getEmail().trim(),
                    String.format("%.2f", paid),
                    balText
            });
        }

        RecyclerView rv = findViewById(R.id.recycler_summary);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new SummaryAdapter(summaryRows));
    }


    private List<String> resolveParticipants(Expense expense, List<String> allMemberNorm) {
        List<String> saved = expense.getParticipants();
        if (saved != null && !saved.isEmpty()) return saved;
        return new ArrayList<>(allMemberNorm); // legacy fallback
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
