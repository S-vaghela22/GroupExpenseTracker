package com.example.groupexpensetracker.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.firestore.FirestoreHelper;
import com.example.groupexpensetracker.models.Room;
import com.example.groupexpensetracker.utils.AppPrefs;
import com.example.groupexpensetracker.utils.RoomCodeGenerator;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateRoomActivity extends AppCompatActivity {

    private EditText etRoomName;
    private TextView tvRoomCode;
    private String generatedCode;
    private ProgressDialog progressDialog;
    private FirestoreHelper fs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_room);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Create Room");
        }

        fs = FirestoreHelper.getInstance();
        etRoomName = findViewById(R.id.et_room_name);
        tvRoomCode = findViewById(R.id.tv_room_code);

        generatedCode = RoomCodeGenerator.generate();
        tvRoomCode.setText(generatedCode);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating room…");
        progressDialog.setCancelable(false);

        findViewById(R.id.btn_regenerate).setOnClickListener(v -> {
            generatedCode = RoomCodeGenerator.generate();
            tvRoomCode.setText(generatedCode);
        });

        findViewById(R.id.btn_create).setOnClickListener(v -> createRoom());
    }

    private void createRoom() {
        String name = etRoomName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            etRoomName.setError("Room name is required"); return;
        }

        String userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();        String now = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        Room room = new Room(name, generatedCode, userEmail, now);

        progressDialog.show();

        fs.createRoom(room, userEmail, new FirestoreHelper.VoidCallback() {
            @Override public void onSuccess() {
                progressDialog.dismiss();
                Toast.makeText(CreateRoomActivity.this,
                        "Room created! Code: " + generatedCode, Toast.LENGTH_LONG).show();

                Intent intent = new Intent(CreateRoomActivity.this, RoomDetailActivity.class);
                intent.putExtra("room_id", room.getId());   // Firestore String ID
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
            @Override public void onError(Exception e) {
                progressDialog.dismiss();
                Toast.makeText(CreateRoomActivity.this,
                        "Failed to create room: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
