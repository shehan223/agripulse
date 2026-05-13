package com.example.agripulse;

import android.content.Intent;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AllTasksActivity extends AppCompatActivity {

    private RecyclerView rvAllTasks;
    private AllTasksAdapter adapter;
    private List<Object> displayList;
    private DatabaseReference dbRef;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_tasks);

        // 1. Initialize Views
        rvAllTasks = findViewById(R.id.rvAllTasks);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        ImageView imgHeartSpace = findViewById(R.id.imgHeartSpace);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        // Disable sounds and setup haptics
        setupHapticAndMute(toolbar, imgHeartSpace, bottomNavigation);

        // 2. Setup RecyclerView
        displayList = new ArrayList<>();
        adapter = new AllTasksAdapter(this, displayList);
        rvAllTasks.setLayoutManager(new LinearLayoutManager(this));
        rvAllTasks.setAdapter(adapter);

        // 3. Toolbar Logic
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                onBackPressed();
            });
        }

        // 4. Heart Icon Navigation
        if (imgHeartSpace != null) {
            imgHeartSpace.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                startActivity(new Intent(AllTasksActivity.this, DevProfileActivity.class));
            });
        }

        // 5. Bottom Navigation Logic
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_tasks);
            bottomNavigation.setOnItemSelectedListener(item -> {
                findViewById(R.id.bottomNavigation).performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(AllTasksActivity.this, MainActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_tasks) {
                    fetchTasks(); // Refresh
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(AllTasksActivity.this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }

        // 6. Firebase Real-time Sync
        dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("tasks");
        fetchTasks();
    }

    private void setupHapticAndMute(View... views) {
        for (View v : views) {
            if (v != null) {
                v.setSoundEffectsEnabled(false);
            }
        }
    }

    private void fetchTasks() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> allTasks = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Task task = ds.getValue(Task.class);
                    if (task != null) {
                        allTasks.add(task);
                    }
                }
                categorizeAndDisplay(allTasks);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void categorizeAndDisplay(List<Task> allTasks) {
        displayList.clear();

        List<Task> overdue = new ArrayList<>();
        List<Task> today = new ArrayList<>();
        List<Task> thisWeek = new ArrayList<>();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();
        
        cal.add(Calendar.DAY_OF_YEAR, 1);
        long todayEnd = cal.getTimeInMillis();
        
        cal.add(Calendar.DAY_OF_YEAR, 6);
        long weekEnd = cal.getTimeInMillis();

        for (Task task : allTasks) {
            long taskTime = task.getDueDateLong();
            if (taskTime < todayStart && !task.isCompleted()) {
                overdue.add(task);
            } else if (taskTime >= todayStart && taskTime < todayEnd) {
                today.add(task);
            } else if (taskTime >= todayEnd && taskTime < weekEnd) {
                thisWeek.add(task);
            }
        }

        // Sort real tasks
        Comparator<Task> timeComparator = (t1, t2) -> Long.compare(t1.getDueDateLong(), t2.getDueDateLong());
        Collections.sort(today, timeComparator);
        Collections.sort(thisWeek, timeComparator);

        // Add Sample Data if empty (as per requirements)
        if (overdue.isEmpty()) {
            overdue.add(new Task("sample_ov_1", "Repair fence", "Sample", "Yesterday", todayStart - 3600000, 3, false, 0));
            overdue.add(new Task("sample_ov_2", "Fix water pump", "Sample", "Yesterday", todayStart - 7200000, 4, false, 0));
        }
        
        if (today.isEmpty()) {
            today.add(new Task("sample_td_1", "Seed tray inspection", "Sample", "Today, 02:00 PM", todayStart + 14 * 3600000, 1, false, 0));
        }

        if (thisWeek.isEmpty()) {
            thisWeek.add(new Task("sample_wk_1", "Fertilizer stock check", "Sample", "Tomorrow", todayEnd + 3600000, 2, false, 0));
            thisWeek.add(new Task("sample_wk_2", "Equipment maintenance", "Sample", "Friday", todayEnd + 86400000, 3, false, 0));
        }

        // Add to display list with headers
        displayList.add("Overdue");
        displayList.addAll(overdue);
        displayList.add("Today");
        displayList.addAll(today);
        displayList.add("This Week");
        displayList.addAll(thisWeek);

        adapter.notifyDataSetChanged();
    }
}
