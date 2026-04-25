package com.example.groupexpensetracker.activities;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.adapters.ExpenseAdapter;
import com.example.groupexpensetracker.firestore.FirestoreHelper;
import com.example.groupexpensetracker.models.Expense;
import com.example.groupexpensetracker.models.Room;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class RoomDetailActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseDeleteListener {

    private String roomId;
    private Room currentRoom;
    private FirestoreHelper fs;
    private RecyclerView recyclerView;
    private TextView tvEmpty, tvTotal, tvRoomCode, tvMemberCount;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        fs = FirestoreHelper.getInstance();
        roomId = getIntent().getStringExtra("room_id");

        tvEmpty       = findViewById(R.id.tv_empty);
        tvTotal       = findViewById(R.id.tv_total);
        tvRoomCode    = findViewById(R.id.tv_room_code);
        tvMemberCount = findViewById(R.id.tv_member_count);
        recyclerView  = findViewById(R.id.recycler_expenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddExpenseActivity.class);
            intent.putExtra("room_id", roomId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRoomAndExpenses();
    }

    private void loadRoomAndExpenses() {
        progressDialog.setMessage("Loading…");
        progressDialog.show();

        fs.getRoomById(roomId, new FirestoreHelper.RoomCallback() {
            @Override public void onResult(Room room) {
                if (room == null) { progressDialog.dismiss(); finish(); return; }
                currentRoom = room;
                if (getSupportActionBar() != null) getSupportActionBar().setTitle(room.getName());
                tvRoomCode.setText("Room Code: " + room.getCode());
                tvMemberCount.setText(room.getMemberCount() + " members");

                // Now load expenses
                fs.getExpenses(roomId, new FirestoreHelper.ExpensesCallback() {
                    @Override public void onResult(List<Expense> expenses) {
                        progressDialog.dismiss();
                        double total = 0;
                        for (Expense e : expenses) total += e.getAmount();
                        tvTotal.setText(String.format("Total: \u20B9%.2f", total));

                        if (expenses.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                            recyclerView.setAdapter(new ExpenseAdapter(expenses, RoomDetailActivity.this));
                        }
                    }
                    @Override public void onError(Exception e) {
                        progressDialog.dismiss();
                        Toast.makeText(RoomDetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override public void onError(Exception e) {
                progressDialog.dismiss();
                Toast.makeText(RoomDetailActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    @Override
    public void onDeleteExpense(Expense expense) {

        String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        // ✅ Restrict delete
        if (!currentUserEmail.equals(expense.getCreatedBy())) {
            Toast.makeText(this, "Only creator can delete this expense", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Delete \"" + expense.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    progressDialog.setMessage("Deleting…");
                    progressDialog.show();

                    fs.deleteExpense(roomId, expense, new FirestoreHelper.VoidCallback() {
                        @Override public void onSuccess() {
                            progressDialog.dismiss();
                            Toast.makeText(RoomDetailActivity.this, "Expense deleted", Toast.LENGTH_SHORT).show();
                            loadRoomAndExpenses();
                        }

                        @Override public void onError(Exception e) {
                            progressDialog.dismiss();
                            Toast.makeText(RoomDetailActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.room_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_summary) {
            Intent i = new Intent(this, SummaryActivity.class);
            i.putExtra("room_id", roomId);
            startActivity(i);
            return true;
        }
        if (item.getItemId() == R.id.action_share_code && currentRoom != null) {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT,
                    "Join my room \"" + currentRoom.getName() + "\" on Group Expense Tracker!\nRoom Code: " + currentRoom.getCode());
            startActivity(Intent.createChooser(share, "Share Room Code"));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
