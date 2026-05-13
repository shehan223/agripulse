package com.example.agripulse;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AllTasksAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_TASK = 1;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    private List<Object> items;
    private Context context;

    public AllTasksAdapter(Context context, List<Object> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) {
            return TYPE_HEADER;
        } else {
            return TYPE_TASK;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task_all, parent, false);
            return new TaskViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String title = (String) items.get(position);
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.tvHeaderTitle.setText(title);
            
            if (title.equals("Overdue")) {
                headerHolder.tvHeaderTitle.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F"));
            } else {
                headerHolder.tvHeaderTitle.setBackgroundColor(android.graphics.Color.parseColor("#4A90E2"));
            }
        } else if (holder instanceof TaskViewHolder) {
            Task task = (Task) items.get(position);
            TaskViewHolder taskHolder = (TaskViewHolder) holder;

            taskHolder.tvTaskName.setText(task.getTaskName());
            taskHolder.tvTaskDateTime.setText(formatDateTime(task.getDueDateLong(), task.getDueDate()));
            
            taskHolder.cbComplete.setOnCheckedChangeListener(null);
            taskHolder.cbComplete.setChecked(task.isCompleted());

            if (task.isCompleted()) {
                taskHolder.tvTaskName.setPaintFlags(taskHolder.tvTaskName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                taskHolder.tvTaskName.setPaintFlags(taskHolder.tvTaskName.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }

            // Task Categorization Logic for Actions
            String currentHeader = "";
            for (int i = position; i >= 0; i--) {
                if (items.get(i) instanceof String) {
                    currentHeader = (String) items.get(i);
                    break;
                }
            }

            if (currentHeader.equals("Overdue")) {
                taskHolder.ivEdit.setVisibility(View.GONE);
            } else {
                taskHolder.ivEdit.setVisibility(View.VISIBLE);
            }

            // UX: Mute sounds and Haptic Feedback
            taskHolder.cbComplete.setSoundEffectsEnabled(false);
            taskHolder.ivDelete.setSoundEffectsEnabled(false);
            taskHolder.ivEdit.setSoundEffectsEnabled(false);

            // Actions
            taskHolder.cbComplete.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                boolean isChecked = taskHolder.cbComplete.isChecked();
                task.setCompleted(isChecked);
                if (isChecked) {
                    taskHolder.tvTaskName.setPaintFlags(taskHolder.tvTaskName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                } else {
                    taskHolder.tvTaskName.setPaintFlags(taskHolder.tvTaskName.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                }
                
                if (!task.getTaskId().startsWith("sample_")) {
                    DatabaseReference dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("tasks").child(task.getTaskId());
                    dbRef.child("completed").setValue(isChecked);
                }
            });

            taskHolder.ivDelete.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (!task.getTaskId().startsWith("sample_")) {
                    DatabaseReference dbRef = FirebaseDatabase.getInstance(DB_URL).getReference("tasks").child(task.getTaskId());
                    dbRef.removeValue();
                } else {
                    // Logic to remove sample task from list if needed, but Firebase sync will usually handle it
                    items.remove(position);
                    notifyItemRemoved(position);
                }
            });

            taskHolder.ivEdit.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                Intent intent = new Intent(context, AddTaskActivity.class);
                intent.putExtra("taskId", task.getTaskId());
                intent.putExtra("taskName", task.getTaskName());
                intent.putExtra("note", task.getNote());
                intent.putExtra("dueDate", task.getDueDate());
                intent.putExtra("dueDateLong", task.getDueDateLong());
                intent.putExtra("priority", task.getPriority());
                intent.putExtra("completed", task.isCompleted());
                intent.putExtra("timestamp", task.getTimestamp());
                context.startActivity(intent);
            });
        }
    }

    private String formatDateTime(long dateLong, String originalDate) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();
        
        cal.add(Calendar.DAY_OF_YEAR, 1);
        long tomorrowStart = cal.getTimeInMillis();
        
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        String time = timeFormat.format(new Date(dateLong));
        
        if (dateLong >= todayStart && dateLong < tomorrowStart) {
            return "Today, " + time;
        } else if (dateLong < todayStart) {
            cal.add(Calendar.DAY_OF_YEAR, -2); // Go back to yesterday
            long yesterdayStart = cal.getTimeInMillis();
            if (dateLong >= yesterdayStart) {
                return "Yesterday, " + time;
            }
        }
        
        return originalDate;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvHeaderTitle;
        HeaderViewHolder(View itemView) {
            super(itemView);
            tvHeaderTitle = itemView.findViewById(R.id.tvHeaderTitle);
        }
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbComplete;
        TextView tvTaskName, tvTaskDateTime;
        ImageView ivDelete, ivEdit;

        TaskViewHolder(View itemView) {
            super(itemView);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvTaskDateTime = itemView.findViewById(R.id.tvTaskDateTime);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            ivEdit = itemView.findViewById(R.id.ivEdit);
        }
    }
}
