package com.example.agripulse;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Session Timeout Logic (2 Minutes = 120,000ms)
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        
        if (currentUser != null) {
            SharedPreferences sharedPref = getSharedPreferences("AgriPulsePrefs", Context.MODE_PRIVATE);
            long lastActiveTime = sharedPref.getLong("last_active_time", 0);
            long currentTime = System.currentTimeMillis();
            long timeoutMillis = 120000; 

            if (lastActiveTime != 0 && (currentTime - lastActiveTime) < timeoutMillis) {
                // Within 2 minutes, proceed to MainActivity
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
                return;
            } else {
                // Timeout exceeded, logout user
                mAuth.signOut();
                if (lastActiveTime != 0) {
                    Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
                }
            }
        }

        setContentView(R.layout.activity_splash);

        MaterialButton btnGetStarted = findViewById(R.id.btnGetStarted);

        if (btnGetStarted != null) {
            btnGetStarted.setSoundEffectsEnabled(false);
            btnGetStarted.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                    startActivity(intent);
                }
            });
        }
    }
}
