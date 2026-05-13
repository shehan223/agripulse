package com.example.agripulse;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private TextInputEditText etTaskName, etNote, etDueDate;
    private MaterialButton btnSaveTask;
    private long selectedDateLong = 0;
    private String existingTaskId = null;
    private boolean isEditMode = false;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Initialize Views
        etTaskName = findViewById(R.id.etTaskName);
        etNote = findViewById(R.id.etNote);
        etDueDate = findViewById(R.id.etDueDate);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        ImageView imgHeartSpace = findViewById(R.id.imgHeartSpace);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        // Check for Intent Extras (Edit Mode)
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("taskId")) {
            isEditMode = true;
            existingTaskId = intent.getStringExtra("taskId");
            etTaskName.setText(intent.getStringExtra("taskName"));
            etNote.setText(intent.getStringExtra("note"));
            etDueDate.setText(intent.getStringExtra("dueDate"));
            selectedDateLong = intent.getLongExtra("dueDateLong", 0);
            
            btnSaveTask.setText("Update Task");
            TextView tvTitle = findViewById(R.id.tvToolbarTitle);
            if (tvTitle != null) tvTitle.setText("Edit Task");
        }

        // 1. Combined Picker logic (Date followed by Time)
        if (etDueDate != null) {
            etDueDate.setOnClickListener(v -> showDatePicker());
        }

        // 2. Toolbar logic - Back arrow returns to previous activity
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        // 3. Heart Icon Navigation to DevProfileActivity
        if (imgHeartSpace != null) {
            imgHeartSpace.setOnClickListener(v -> {
                startActivity(new Intent(AddTaskActivity.this, DevProfileActivity.class));
            });
        }

        // 4. Save/Update Task Logic
        if (btnSaveTask != null) {
            btnSaveTask.setOnClickListener(v -> saveTask());
        }

        // 5. Bottom Navigation Logic
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(AddTaskActivity.this, MainActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_tasks) {
                    startActivity(new Intent(AddTaskActivity.this, AllTasksActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(AddTaskActivity.this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        if (selectedDateLong > 0) {
            calendar.setTimeInMillis(selectedDateLong);
        }
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year1);
                    calendar.set(Calendar.MONTH, monthOfYear);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showTimePicker(calendar);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void showTimePicker(Calendar calendar) {
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteOfHour) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minuteOfHour);
                    calendar.set(Calendar.SECOND, 0);
                    calendar.set(Calendar.MILLISECOND, 0);
                    
                    selectedDateLong = calendar.getTimeInMillis();
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault());
                    etDueDate.setText(sdf.format(calendar.getTime()));
                }, hour, minute, false);
        timePickerDialog.show();
    }

    private void saveTask() {
        String name = etTaskName.getText().toString().trim();
        String note = etNote.getText().toString().trim();
        String dateStr = etDueDate.getText().toString().trim();

        if (name.isEmpty()) {
            etTaskName.setError("Task name is required");
            etTaskName.requestFocus();
            return;
        }

        if (dateStr.isEmpty()) {
            etDueDate.setError("Due date and time are required");
            etDueDate.requestFocus();
            return;
        }

        DatabaseReference dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("tasks");
        String taskId = isEditMode ? existingTaskId : dbRef.push().getKey();
        
        long timestamp = isEditMode ? getIntent().getLongExtra("timestamp", System.currentTimeMillis()) : System.currentTimeMillis();
        int priority = isEditMode ? getIntent().getIntExtra("priority", 1) : 1;
        boolean completed = isEditMode ? getIntent().getBooleanExtra("completed", false) : false;

        Task task = new Task(taskId, name, note, dateStr, selectedDateLong, priority, completed, timestamp);

        if (taskId != null) {
            dbRef.child(taskId).setValue(task).addOnCompleteListener(t -> {
                if (t.isSuccessful()) {
                    String message = isEditMode ? "Task Updated Successfully!" : "Task Added Successfully!";
                    Toast.makeText(AddTaskActivity.this, message, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddTaskActivity.this, "Error: " + t.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
