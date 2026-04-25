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
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // If already signed in AND verified, skip login
        if (currentUser != null && currentUser.isEmailVerified()) {
            goHome(); return;
        }
        // If signed in but NOT verified, go to verification screen
        if (currentUser != null && !currentUser.isEmailVerified()) {
            startActivity(new Intent(this, EmailVerificationActivity.class));
            finishAffinity(); return;
        }

        setContentView(R.layout.activity_login);

        etEmail    = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Signing in…");
        progressDialog.setCancelable(false);

        ((Button) findViewById(R.id.btn_login)).setOnClickListener(v -> login());
        ((TextView) findViewById(R.id.tv_go_register)).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private void login() {
        String email    = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email))                              { etEmail.setError("Enter your email"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())     { etEmail.setError("Enter a valid email"); return; }
        if (TextUtils.isEmpty(password))                          { etPassword.setError("Enter your password"); return; }

        progressDialog.show();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        // ── EMAIL VERIFICATION CHECK ──────────────────────
                        if (user != null && !user.isEmailVerified()) {
                            progressDialog.dismiss();
                            // Sign them out so they can't access the app yet
                            mAuth.signOut();
                            Toast.makeText(this,
                                    "Please verify your email first.\nCheck your inbox for the verification link.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        // ─────────────────────────────────────────────────

                        String displayName = (user != null && user.getDisplayName() != null)
                                ? user.getDisplayName() : "";
                        AppPrefs.saveLoginSession(this, email, displayName);
                        progressDialog.dismiss();
                        Toast.makeText(this,
                                "Welcome back" + (displayName.isEmpty() ? "!" : ", " + displayName + "!"),
                                Toast.LENGTH_SHORT).show();
                        goHome();
                    } else {
                        progressDialog.dismiss();
                        String msg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed. Please try again.";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finishAffinity();
    }
}
