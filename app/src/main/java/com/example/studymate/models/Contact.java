package com.example.studymate.models;

public class Contact {
    private int id;
    private String name;
    private String email;
    private String subject;
    private String imageRes; // Naziv drawable resursa npr. "prof_default"

    public Contact() {}

    public Contact(String name, String email, String subject, String imageRes) {
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.imageRes = imageRes;
    }

    public Contact(int id, String name, String email, String subject, String imageRes) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.imageRes = imageRes;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getSubject() { return subject; }
    public String getImageRes() { return imageRes; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setImageRes(String imageRes) { this.imageRes = imageRes; }
}
