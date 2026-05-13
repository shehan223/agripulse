package com.example.agripulse;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgProfilePic;
    private TextView tvProfileName;
    private TextInputEditText etUsername, etEmail;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String userId;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Initialize Views
        imgProfilePic = findViewById(R.id.imgProfilePic);
        tvProfileName = findViewById(R.id.tvProfileName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        MaterialButton btnEditProfile = findViewById(R.id.btnEditProfile);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        ImageView imgHeartSpace = findViewById(R.id.imgHeartSpace);

        // Firebase Initialization
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            userId = user.getUid();
            mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference("users").child(userId);
        }

        // 2. Setup Toolbar: Back arrow to finish
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // 3. Heart Icon Navigation to DevProfileActivity
        if (imgHeartSpace != null) {
            imgHeartSpace.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, DevProfileActivity.class);
                startActivity(intent);
            });
        }

        // 4. Setup Bottom Navigation
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_profile);
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_tasks) {
                    startActivity(new Intent(ProfileActivity.this, AllTasksActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    return true;
                }
                return false;
            });
        }

        // 5. Edit Profile Navigation
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                startActivity(intent);
            });
        }

        // 6. Logout Logic
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                // Sign out from Firebase
                FirebaseAuth.getInstance().signOut();
                
                Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
                
                // Navigate to SplashActivity and clear the backstack
                Intent intent = new Intent(ProfileActivity.this, SplashActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        if (mDatabase == null) return;

        mDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("fullName").getValue(String.class);
                    String photoUrl = snapshot.child("photoUrl").getValue(String.class);
                    String email = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getEmail() : "";

                    if (etUsername != null) etUsername.setText(name);
                    if (tvProfileName != null) tvProfileName.setText(name);
                    if (etEmail != null) etEmail.setText(email);
                
                    // Load Profile Image
                    if (photoUrl != null && !photoUrl.isEmpty()) {
                        Glide.with(ProfileActivity.this)
                                .load(Uri.parse(photoUrl))
                                .placeholder(R.drawable.pic_profile)
                                .error(R.drawable.pic_profile)
                                .into(imgProfilePic);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
