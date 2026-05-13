package com.example.agripulse;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private static final String DB_URL = "https://agripulse-99e7a-default-rtdb.firebaseio.com";

    public TaskAdapter(List<Task> taskList) {
        this.taskList = taskList;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTaskName.setText(task.getTaskName());
        holder.tvPriorityBadge.setText(String.valueOf(task.getPriority()));
        
        // Remove listener before setting state to avoid triggering it
        holder.cbTask.setOnCheckedChangeListener(null);
        holder.cbTask.setChecked(task.isCompleted());

        updateStrikethrough(holder.tvTaskName, task.isCompleted());

        holder.cbTask.setOnClickListener(v -> {
            boolean isChecked = holder.cbTask.isChecked();
            task.setCompleted(isChecked);
            updateStrikethrough(holder.tvTaskName, isChecked);
            
            // Only update Firebase if it's not a sample task
            if (!task.getTaskId().startsWith("sample_")) {
                FirebaseDatabase.getInstance(DB_URL)
                        .getReference("tasks")
                        .child(task.getTaskId())
                        .child("completed")
                        .setValue(isChecked);
            }
        });
    }

    private void updateStrikethrough(TextView textView, boolean isCompleted) {
        if (isCompleted) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName, tvPriorityBadge;
        CheckBox cbTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvPriorityBadge = itemView.findViewById(R.id.tvPriorityBadge);
            cbTask = itemView.findViewById(R.id.cbTask);
        }
    }
}
