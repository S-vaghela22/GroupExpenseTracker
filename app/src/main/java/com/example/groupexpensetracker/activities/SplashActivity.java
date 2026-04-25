package com.example.groupexpensetracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.example.groupexpensetracker.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

            if (user != null && user.isEmailVerified()) {
                // Fully authenticated and verified
                startActivity(new Intent(this, HomeActivity.class));
            } else if (user != null) {
                // Signed in but not yet verified
                startActivity(new Intent(this, EmailVerificationActivity.class));
            } else {
                // Not signed in
                startActivity(new Intent(this, RegisterActivity.class));
            }
            finish();
        }, 2000);
    }
}
