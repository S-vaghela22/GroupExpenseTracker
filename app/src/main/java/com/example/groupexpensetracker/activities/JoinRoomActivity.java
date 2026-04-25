package com.example.groupexpensetracker.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.firestore.FirestoreHelper;
import com.example.groupexpensetracker.models.Member;
import com.example.groupexpensetracker.models.Room;
import com.example.groupexpensetracker.utils.AppPrefs;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JoinRoomActivity extends AppCompatActivity {

    private EditText etCode;
    private ProgressDialog progressDialog;
    private FirestoreHelper fs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_room);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Join Room");
        }

        fs = FirestoreHelper.getInstance();
        etCode = findViewById(R.id.et_room_code);

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        findViewById(R.id.btn_join).setOnClickListener(v -> joinRoom());
    }

    private void joinRoom() {
        String code = etCode.getText().toString().trim().toUpperCase();
        if (TextUtils.isEmpty(code))  { etCode.setError("Enter a room code"); return; }
        if (code.length() != 6)       { etCode.setError("Code must be 6 characters"); return; }

        progressDialog.setMessage("Finding room…");
        progressDialog.show();

        fs.getRoomByCode(code, new FirestoreHelper.RoomCallback() {
            @Override public void onResult(Room room) {
                if (room == null) {
                    progressDialog.dismiss();
                    etCode.setError("Room not found. Please check the code.");
                    Toast.makeText(JoinRoomActivity.this,
                            "Room not found. Please check the code.", Toast.LENGTH_LONG).show();
                    return;
                }

                String userName = AppPrefs.getUserName(JoinRoomActivity.this);
                String userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
                String now = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                progressDialog.setMessage("Joining room…");

                // Check if already a member
                fs.addMember(room.getId(), userEmail, new FirestoreHelper.VoidCallback() {
                    @Override public void onSuccess() {
                        progressDialog.dismiss();
                        Toast.makeText(JoinRoomActivity.this,
                                "Joined \"" + room.getName() + "\"!", Toast.LENGTH_SHORT).show();
                        openRoom(room.getId());
                    }

                    @Override public void onError(Exception e) {
                        progressDialog.dismiss();
                        Toast.makeText(JoinRoomActivity.this,
                                "Failed to join: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });            }
            @Override public void onError(Exception e) {
                progressDialog.dismiss();
                Toast.makeText(JoinRoomActivity.this,
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openRoom(String roomId) {
        Intent intent = new Intent(this, RoomDetailActivity.class);
        intent.putExtra("room_id", roomId);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
