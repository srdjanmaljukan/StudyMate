package com.example.studymate.models;

public class Grade {
    private int id;
    private int subjectId;
    private String subjectName;
    private int points;        // 0-100 bodova
    private String description; // npr. "Kolokvijum 1", "Projekat"
    private String date;

    public Grade() {}

    public Grade(int subjectId, int points, String description, String date) {
        this.subjectId = subjectId;
        this.points = points;
        this.description = description;
        this.date = date;
    }

    public Grade(int id, int subjectId, String subjectName, int points, String description, String date) {
        this.id = id;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.points = points;
        this.description = description;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public int getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public int getPoints() { return points; }
    public String getDescription() { return description; }
    public String getDate() { return date; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public void setPoints(int points) { this.points = points; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
}