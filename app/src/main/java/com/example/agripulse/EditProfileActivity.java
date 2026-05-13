package com.example.agripulse;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    private ImageView imgEditProfilePic;
    private FloatingActionButton btnEditPhoto;
    private TextInputEditText etEditFullName, etEditEmail, etEditPhone;
    private MaterialButton btnSaveChanges;
    private ProgressBar progressBar;
    private MaterialToolbar toolbar;

    private Uri imageUri;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            userId = user.getUid();
            mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference("users").child(userId);
        } else {
            finish();
            return;
        }

        // Initialize Views
        toolbar = findViewById(R.id.toolbar);
        imgEditProfilePic = findViewById(R.id.imgEditProfilePic);
        btnEditPhoto = findViewById(R.id.btnEditPhoto);
        etEditFullName = findViewById(R.id.etEditFullName);
        etEditEmail = findViewById(R.id.etEditEmail);
        etEditPhone = findViewById(R.id.etEditPhone);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        progressBar = findViewById(R.id.progressBar);

        // Toolbar setup
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Load initial data
        loadUserData();

        // Button listeners
        btnEditPhoto.setOnClickListener(v -> openImagePicker());
        btnSaveChanges.setOnClickListener(v -> saveProfileChanges());
    }

    private void loadUserData() {
        mDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("fullName").getValue(String.class);
                    String email = mAuth.getCurrentUser().getEmail();
                    String phone = snapshot.child("phone").getValue(String.class);
                    String localPhotoUri = snapshot.child("photoUrl").getValue(String.class);

                    etEditFullName.setText(name);
                    etEditEmail.setText(email);
                    etEditPhone.setText(phone);

                    if (localPhotoUri != null && !localPhotoUri.isEmpty()) {
                        // Load from local URI string
                        Glide.with(EditProfileActivity.this)
                                .load(Uri.parse(localPhotoUri))
                                .placeholder(R.drawable.pic_profile)
                                .into(imgEditProfilePic);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditProfileActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            
            // Take persistable permission to ensure the URI works after reboot
            try {
                getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException e) {
                e.printStackTrace();
            }

            imgEditProfilePic.setImageURI(imageUri);
        }
    }

    private void saveProfileChanges() {
        String name = etEditFullName.getText().toString().trim();
        String phone = etEditPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etEditFullName.setError("Name is required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Update database with local URI string if available
        String photoUriString = (imageUri != null) ? imageUri.toString() : null;
        updateUserData(name, phone, photoUriString);
    }

    private void updateUserData(String name, String phone, @Nullable String photoUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", name);
        updates.put("phone", phone);
        if (photoUrl != null) {
            updates.put("photoUrl", photoUrl);
        }

        mDatabase.updateChildren(updates).addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                Toast.makeText(EditProfileActivity.this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(EditProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
