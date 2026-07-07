package com.example.studymate.models;

public class Task {
    private int id;
    private String title;
    private String description;
    private String deadline;
    private String priority; // "low", "medium", "high"
    private boolean isDone;

    public Task() {}

    public Task(String title, String description, String deadline, String priority) {
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.priority = priority;
        this.isDone = false;
    }

    public Task(int id, String title, String description, String deadline, String priority, boolean isDone) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.priority = priority;
        this.isDone = isDone;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDeadline() { return deadline; }
    public String getPriority() { return priority; }
    public boolean isDone() { return isDone; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDone(boolean done) { isDone = done; }
}
