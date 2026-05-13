package com.example.agripulse;

import android.content.Intent;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DevProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dev_profile);

        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView btnFavorite = findViewById(R.id.btnFavorite);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        // Mute sounds
        if (btnBack != null) btnBack.setSoundEffectsEnabled(false);
        if (btnFavorite != null) btnFavorite.setSoundEffectsEnabled(false);
        if (bottomNavigation != null) bottomNavigation.setSoundEffectsEnabled(false);

        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    onBackPressed();
                }
            });
        }

        if (btnFavorite != null) {
            btnFavorite.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    Intent intent = new Intent(DevProfileActivity.this, ProfileActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_profile); 
            bottomNavigation.setOnItemSelectedListener(item -> {
                bottomNavigation.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(DevProfileActivity.this, MainActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_tasks) {
                    startActivity(new Intent(DevProfileActivity.this, AllTasksActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(DevProfileActivity.this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }
}
