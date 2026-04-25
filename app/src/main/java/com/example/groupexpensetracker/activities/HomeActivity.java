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
import com.example.groupexpensetracker.adapters.RoomAdapter;
import com.example.groupexpensetracker.firestore.FirestoreHelper;
import com.example.groupexpensetracker.models.Room;
import com.example.groupexpensetracker.utils.AppPrefs;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

public class HomeActivity extends AppCompatActivity implements RoomAdapter.OnRoomClickListener {

    private RecyclerView recyclerView;
    private TextView tvEmpty, tvUserName;
    private ProgressDialog progressDialog;
    private String currentFullName;
    private FirestoreHelper fs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !user.isEmailVerified()) {
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity(); return;
        }

        setContentView(R.layout.activity_home);

        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));

        fs = FirestoreHelper.getInstance();

        recyclerView = findViewById(R.id.recycler_rooms);
        tvEmpty      = findViewById(R.id.tv_empty);
        tvUserName   = findViewById(R.id.tv_username);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading rooms…");
        progressDialog.setCancelable(false);

        currentFullName = (user.getDisplayName() != null && !user.getDisplayName().isEmpty())
                ? user.getDisplayName()
                : AppPrefs.getUserName(this);

        tvUserName.setText("Hi, " + currentFullName + " \uD83D\uDC4B");

        findViewById(R.id.btn_create_room).setOnClickListener(v ->
                startActivity(new Intent(this, CreateRoomActivity.class)));
        findViewById(R.id.btn_join_room).setOnClickListener(v ->
                startActivity(new Intent(this, JoinRoomActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        loadRooms();
    }

    private void loadRooms() {
        progressDialog.show();
        String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        fs.getRoomsForUser(currentUserEmail, new FirestoreHelper.RoomsCallback() {
            @Override public void onResult(List<Room> rooms) {
                progressDialog.dismiss();
                if (rooms.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    recyclerView.setAdapter(new RoomAdapter(rooms, currentUserEmail, HomeActivity.this));
                }
            }
            @Override public void onError(Exception e) {
                progressDialog.dismiss();
                Toast.makeText(HomeActivity.this, "Error loading rooms: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (d, w) -> {
                        FirebaseAuth.getInstance().signOut();
                        AppPrefs.logout(this);
                        startActivity(new Intent(this, LoginActivity.class));
                        finishAffinity();
                    })
                    .setNegativeButton("Cancel", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onRoomClick(Room room) {
        Intent intent = new Intent(this, RoomDetailActivity.class);
        intent.putExtra("room_id", room.getId());  // String Firestore ID
        startActivity(intent);
    }

    @Override
    public void onRoomDelete(Room room) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Room")
                .setMessage("Delete \"" + room.getName() + "\" and all its expenses?")
                .setPositiveButton("Delete", (d, w) -> {
                    progressDialog.setMessage("Deleting…");
                    progressDialog.show();
                    fs.deleteRoom(room.getId(), new FirestoreHelper.VoidCallback() {
                        @Override public void onSuccess() {
                            progressDialog.dismiss();
                            Toast.makeText(HomeActivity.this, "Room deleted", Toast.LENGTH_SHORT).show();
                            loadRooms();
                        }
                        @Override public void onError(Exception e) {
                            progressDialog.dismiss();
                            Toast.makeText(HomeActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null).show();
    }
}
