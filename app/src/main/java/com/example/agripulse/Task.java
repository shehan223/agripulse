package com.example.agripulse;

public class Task {
    private String taskId;
    private String taskName;
    private String note;
    private String dueDate;
    private long dueDateLong;
    private int priority;
    private boolean completed;
    private long timestamp;

    public Task() {
        // Default constructor required for calls to DataSnapshot.getValue(Task.class)
    }

    public Task(String taskId, String taskName, String note, String dueDate, long dueDateLong, int priority, boolean completed, long timestamp) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.note = note;
        this.dueDate = dueDate;
        this.dueDateLong = dueDateLong;
        this.priority = priority;
        this.completed = completed;
        this.timestamp = timestamp;
    }

    public String getTaskId() { return taskId; }
    public String getTaskName() { return taskName; }
    public String getNote() { return note; }
    public String getDueDate() { return dueDate; }
    public long getDueDateLong() { return dueDateLong; }
    public int getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public long getTimestamp() { return timestamp; }

    public void setCompleted(boolean completed) { this.completed = completed; }
}
