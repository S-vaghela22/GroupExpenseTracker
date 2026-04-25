package com.example.groupexpensetracker.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.utils.AppPrefs;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().isEmailVerified()) {
            goHome(); return;
        }

        setContentView(R.layout.activity_register);

        etFullName        = findViewById(R.id.et_full_name);
        etEmail           = findViewById(R.id.et_email);
        etPassword        = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating account…");
        progressDialog.setCancelable(false);

        findViewById(R.id.btn_register).setOnClickListener(v -> register());
        ((TextView) findViewById(R.id.tv_go_login)).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void register() {
        String fullName        = etFullName.getText().toString().trim();
        String email           = etEmail.getText().toString().trim().toLowerCase();
        String password        = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(fullName))         { etFullName.setError("Full name is required"); return; }
        if (TextUtils.isEmpty(email))            { etEmail.setError("Email address is required"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("Enter a valid email"); return; }
        if (TextUtils.isEmpty(password))         { etPassword.setError("Password is required"); return; }
        if (password.length() < 6)               { etPassword.setError("Minimum 6 characters"); return; }
        if (!password.equals(confirmPassword))   { etConfirmPassword.setError("Passwords do not match"); return; }

        progressDialog.show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Save display name in Firebase profile
                        String finalFullName = fullName;
                        UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                                .setDisplayName(fullName).build();
                        mAuth.getCurrentUser().updateProfile(profileUpdate)
                                .addOnCompleteListener(profileTask -> {
                                    // Send verification email
                                    mAuth.getCurrentUser().sendEmailVerification()
                                            .addOnCompleteListener(emailTask -> {
                                                progressDialog.dismiss();
                                                AppPrefs.saveLoginSession(this, email, finalFullName);
                                                // Go to verification screen (NOT home)
                                                startActivity(new Intent(this, EmailVerificationActivity.class));
                                                finishAffinity();
                                            });
                                });
                    } else {
                        progressDialog.dismiss();
                        String msg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed. Please try again.";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finishAffinity();
    }
}
