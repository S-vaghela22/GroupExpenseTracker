package com.example.groupexpensetracker.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.groupexpensetracker.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class EmailVerificationActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_verification);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Checking…");
        progressDialog.setCancelable(false);

        // Show which email the verification was sent to
        if (user != null) {
            TextView tvEmail = findViewById(R.id.tv_verification_email);
            tvEmail.setText("We sent a verification link to:\n" + user.getEmail());
        }

        // "I've verified — Continue" button
        Button btnContinue = findViewById(R.id.btn_verified);
        btnContinue.setOnClickListener(v -> checkVerification());

        // "Resend email" button
        Button btnResend = findViewById(R.id.btn_resend);
        btnResend.setOnClickListener(v -> resendEmail());

        // "Logout / use different account" link
        TextView tvLogout = findViewById(R.id.tv_logout);
        tvLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });
    }

    private void checkVerification() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
            return;
        }

        progressDialog.show();
        // Reload user to get latest email-verified status from Firebase
        user.reload().addOnCompleteListener(task -> {
            progressDialog.dismiss();
            if (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().isEmailVerified()) {
                Toast.makeText(this, "Email verified! Welcome 🎉", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, HomeActivity.class));
                finishAffinity();
            } else {
                Toast.makeText(this,
                        "Email not verified yet. Please check your inbox and click the link.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void resendEmail() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;
        user.sendEmailVerification()
                .addOnSuccessListener(v ->
                        Toast.makeText(this, "Verification email resent!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to resend: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public void onBackPressed() {
        // Prevent going back to registration — user must verify or logout
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finishAffinity();
    }
}
