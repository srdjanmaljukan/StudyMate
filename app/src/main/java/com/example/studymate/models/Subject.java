package com.example.studymate.models;

public class Subject {
    private int id;
    private String name;
    private String professor;
    private int semester;
    private boolean isFinalized;
    private int finalGrade;
    private int totalPoints;

    public Subject() {}

    public Subject(String name, String professor, int semester) {
        this.name = name;
        this.professor = professor;
        this.semester = semester;
        this.isFinalized = false;
        this.finalGrade = 0;
        this.totalPoints = 0;
    }

    public Subject(int id, String name, String professor, int semester, boolean isFinalized, int finalGrade) {
        this.id = id;
        this.name = name;
        this.professor = professor;
        this.semester = semester;
        this.isFinalized = isFinalized;
        this.finalGrade = finalGrade;
        this.totalPoints = 0;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getProfessor() { return professor; }
    public int getSemester() { return semester; }
    public boolean isFinalized() { return isFinalized; }
    public int getFinalGrade() { return finalGrade; }
    public int getTotalPoints() { return totalPoints; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setProfessor(String professor) { this.professor = professor; }
    public void setSemester(int semester) { this.semester = semester; }
    public void setFinalized(boolean finalized) { isFinalized = finalized; }
    public void setFinalGrade(int finalGrade) { this.finalGrade = finalGrade; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    @Override
    public String toString() { return name; }
}