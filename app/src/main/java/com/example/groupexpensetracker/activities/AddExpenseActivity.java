package com.example.groupexpensetracker.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.adapters.ParticipantAdapter;
import com.example.groupexpensetracker.firestore.FirestoreHelper;
import com.example.groupexpensetracker.models.Expense;
import com.example.groupexpensetracker.models.Member;
import com.example.groupexpensetracker.models.MemberCheckboxItem;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText             etTitle, etAmount, etDate, etNote;
    private AutoCompleteTextView actvCategory, actvPaidBy;
    private RecyclerView         rvParticipants;
    private Chip                 chipSelectAll;
    private TextView             tvParticipantHint;

    private Calendar             calendar;
    private String               roomId;
    private FirestoreHelper      fs;
    private ProgressDialog       progressDialog;
    private ParticipantAdapter   participantAdapter;
    private boolean              allSelected = false;

    private final String[] CATEGORIES = {
            "Food & Dining", "Transport", "Hotel / Stay", "Shopping",
            "Entertainment", "Fuel", "Tickets", "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Expense");
        }

        fs       = FirestoreHelper.getInstance();
        roomId   = getIntent().getStringExtra("room_id");
        calendar = Calendar.getInstance();

        etTitle           = findViewById(R.id.et_title);
        etAmount          = findViewById(R.id.et_amount);
        etDate            = findViewById(R.id.et_date);
        etNote            = findViewById(R.id.et_note);
        actvCategory      = findViewById(R.id.actv_category);
        actvPaidBy        = findViewById(R.id.actv_paid_by);
        rvParticipants    = findViewById(R.id.rv_participants);
        chipSelectAll     = findViewById(R.id.chip_select_all);
        tvParticipantHint = findViewById(R.id.tv_participant_hint);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Saving expense…");
        progressDialog.setCancelable(false);

        // Category dropdown
        actvCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, CATEGORIES));

        // Date picker
        updateDateField();
        etDate.setOnClickListener(v ->
                new DatePickerDialog(this, (view, y, m, d) -> {
                    calendar.set(y, m, d);
                    updateDateField();
                }, calendar.get(Calendar.YEAR),
                   calendar.get(Calendar.MONTH),
                   calendar.get(Calendar.DAY_OF_MONTH)).show());

        // Select All / Clear All chip
        chipSelectAll.setOnClickListener(v -> {
            allSelected = !allSelected;
            if (participantAdapter != null) participantAdapter.setAllSelected(allSelected);
            chipSelectAll.setText(allSelected ? "Clear All" : "Select All");
            updateParticipantHint();
        });

        loadMembers();
        findViewById(R.id.btn_save).setOnClickListener(v -> saveExpense());
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void loadMembers() {
        fs.getMembers(roomId, new FirestoreHelper.MembersCallback() {
            @Override
            public void onResult(List<Member> members) {

                List<String> emailList = new ArrayList<>();
                for (Member m : members) {
                    if (m.getEmail() != null && !m.getEmail().isEmpty()) {
                        emailList.add(m.getEmail().trim());
                    }
                }

                // Paid By dropdown — default to current user
                actvPaidBy.setAdapter(new ArrayAdapter<>(
                        AddExpenseActivity.this,
                        android.R.layout.simple_dropdown_item_1line,
                        emailList));
                String currentEmail = FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getEmail() : "";
                if (currentEmail != null) actvPaidBy.setText(currentEmail.trim(), false);

                List<MemberCheckboxItem> checkboxItems = new ArrayList<>();
                for (String email : emailList) {
                    checkboxItems.add(new MemberCheckboxItem(email, false));
                }

                participantAdapter = new ParticipantAdapter(checkboxItems);
                rvParticipants.setLayoutManager(
                        new LinearLayoutManager(AddExpenseActivity.this));
                rvParticipants.setAdapter(participantAdapter);
                rvParticipants.setNestedScrollingEnabled(false);

                // Chip label matches initial state (none selected)
                chipSelectAll.setText("Select All");
                allSelected = false;
                updateParticipantHint();
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(AddExpenseActivity.this,
                        "Error loading members: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void updateDateField() {
        etDate.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(calendar.getTime()));
    }

    private void updateParticipantHint() {
        if (participantAdapter == null) return;
        int count = participantAdapter.getSelectedEmails().size();
        tvParticipantHint.setText(count == 0
                ? "No one selected — tap names to pick who used this expense"
                : count + " person(s) used this expense");
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void saveExpense() {

        String title     = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category  = actvCategory.getText().toString().trim();
        String paidBy    = actvPaidBy.getText().toString().trim();
        String date      = etDate.getText().toString().trim();
        String note      = etNote.getText().toString().trim();

        if (TextUtils.isEmpty(title))    { etTitle.setError("Required");    return; }
        if (TextUtils.isEmpty(amountStr)){ etAmount.setError("Required");   return; }
        if (TextUtils.isEmpty(paidBy))   { actvPaidBy.setError("Required"); return; }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            etAmount.setError("Invalid number");
            return;
        }
        if (amount <= 0) { etAmount.setError("Must be > 0"); return; }

        List<String> participants = participantAdapter != null
                ? participantAdapter.getSelectedEmails()
                : new ArrayList<>();

        if (participants.isEmpty()) {
            Toast.makeText(this,
                    "Select at least one person who used this expense",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        Expense expense = new Expense(
                roomId, title, amount, category,
                paidBy, date, note, participants);

        fs.addExpense(roomId, expense, new FirestoreHelper.VoidCallback() {
            @Override
            public void onSuccess() {
                progressDialog.dismiss();
                Toast.makeText(AddExpenseActivity.this,
                        "Expense added!", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onError(Exception e) {
                progressDialog.dismiss();
                Toast.makeText(AddExpenseActivity.this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
