package com.example.studymate.models;

public class ScheduleEntry {
    private int id;
    private int dayOfWeek; // 0=Pon, 1=Uto, ... 6=Ned
    private String subjectName;
    private String timeFrom;
    private String timeTo;
    private String room;

    public ScheduleEntry() {}

    public ScheduleEntry(int dayOfWeek, String subjectName, String timeFrom, String timeTo, String room) {
        this.dayOfWeek = dayOfWeek;
        this.subjectName = subjectName;
        this.timeFrom = timeFrom;
        this.timeTo = timeTo;
        this.room = room;
    }

    public ScheduleEntry(int id, int dayOfWeek, String subjectName, String timeFrom, String timeTo, String room) {
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.subjectName = subjectName;
        this.timeFrom = timeFrom;
        this.timeTo = timeTo;
        this.room = room;
    }

    public int getId() { return id; }
    public int getDayOfWeek() { return dayOfWeek; }
    public String getSubjectName() { return subjectName; }
    public String getTimeFrom() { return timeFrom; }
    public String getTimeTo() { return timeTo; }
    public String getRoom() { return room; }

    public void setId(int id) { this.id = id; }
    public void setDayOfWeek(int dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public void setTimeFrom(String timeFrom) { this.timeFrom = timeFrom; }
    public void setTimeTo(String timeTo) { this.timeTo = timeTo; }
    public void setRoom(String room) { this.room = room; }
}
