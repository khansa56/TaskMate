package com.studenttask.manager.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;

/** One document in users/{uid}/assignments. */
public class Assignment {
    public static final String PENDING = "Pending";
    public static final String IN_PROGRESS = "In Progress";
    public static final String COMPLETED = "Completed";
    public static final String[] STATUSES = {PENDING, IN_PROGRESS, COMPLETED};
    public static final String[] PRIORITIES = {"Low", "Medium", "High"};

    @DocumentId
    private String id;
    private String title;
    private String subject;
    private String description;
    private String priority;
    private String status;
    private long dueAt;     // epoch milliseconds
    private long createdAt;

    public Assignment() { }  // required by Firestore

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getDueAt() { return dueAt; }
    public void setDueAt(long dueAt) { this.dueAt = dueAt; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Exclude
    public boolean isCompleted() { return COMPLETED.equals(status); }

    /** Overdue is calculated from the clock, so it is never stored. */
    @Exclude
    public boolean isOverdue() { return !isCompleted() && dueAt < System.currentTimeMillis(); }
}
