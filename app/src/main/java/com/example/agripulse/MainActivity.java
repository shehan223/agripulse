package com.example.agripulse;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvRecentTasks;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private DatabaseReference databaseReference;
    private ValueEventListener recentTasksListener;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Views
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        ImageView imgHeartSpace = findViewById(R.id.imgHeartSpace);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        MaterialButton btnAddNewTask = findViewById(R.id.btnAddNewTask);
        rvRecentTasks = findViewById(R.id.rvRecentTasks);

        // Mute sounds and add haptic feedback
        setupHapticAndMute(toolbar, imgHeartSpace, btnAddNewTask, bottomNavigation);

        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                recreate();
            });
        }

        if (imgHeartSpace != null) {
            imgHeartSpace.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                startActivity(new Intent(MainActivity.this, DevProfileActivity.class));
            });
        }

        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
            bottomNavigation.setOnItemSelectedListener(item -> {
                findViewById(R.id.bottomNavigation).performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    recreate();
                    return true;
                } else if (itemId == R.id.nav_tasks) {
                    startActivity(new Intent(MainActivity.this, AllTasksActivity.class));
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                    return true;
                }
                return false;
            });
        }

        if (btnAddNewTask != null) {
            btnAddNewTask.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
            });
        }

        taskList = new ArrayList<>();
        taskAdapter = new TaskAdapter(taskList);
        rvRecentTasks.setLayoutManager(new LinearLayoutManager(this));
        rvRecentTasks.setAdapter(taskAdapter);

        databaseReference = FirebaseDatabase.getInstance(DB_URL).getReference("tasks");
        fetchRecentTasks();
    }

    private void setupHapticAndMute(View... views) {
        for (View v : views) {
            if (v != null) {
                v.setSoundEffectsEnabled(false);
            }
        }
    }

    private void updateLastActiveTime() {
        SharedPreferences sharedPref = getSharedPreferences("AgriPulsePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putLong("last_active_time", System.currentTimeMillis());
        editor.apply();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Save timestamp when app goes to background
        updateLastActiveTime();
    }

    private void fetchRecentTasks() {
        recentTasksListener = databaseReference.orderByChild("timestamp").limitToLast(5).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();
                
                // 1. Add real tasks from Firebase
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Task task = dataSnapshot.getValue(Task.class);
                    if (task != null) {
                        taskList.add(0, task);
                    }
                }

                // 2. Fill with sample tasks if needed
                if (taskList.size() < 5) {
                    addSampleTasks(5 - taskList.size());
                }
                
                taskAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void addSampleTasks(int count) {
        String[] sampleNames = {
            "Water Plants in field A",
            "Apply Fertilizer to Crop",
            "Check Irrigation System",
            "Harvest Wheat Field",
            "Prepare Land for Planting"
        };
        int[] samplePriorities = {3, 4, 1, 2, 3};

        int startIdx = 5 - count;
        for (int i = startIdx; i < 5; i++) {
            taskList.add(new Task(
                "sample_" + i,
                sampleNames[i],
                "Farming sample task",
                "Today",
                System.currentTimeMillis(),
                samplePriorities[i],
                false,
                0
            ));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseReference != null && recentTasksListener != null) {
            databaseReference.removeEventListener(recentTasksListener);
        }
    }

    @Override
    public void onBackPressed() {
        // Stay on page
    }
}
