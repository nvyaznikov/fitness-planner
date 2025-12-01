package com.fitnessplanner.model;

import java.util.ArrayList;
import java.util.List;

public class Workout {
    private int id;
    private int userId;
    private String date; // ISO yyyy-MM-dd
    private String time; // HH:mm
    private String type;
    private String notes;
    private List<Exercise> exercises = new ArrayList<>();

    public Workout(){}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<Exercise> getExercises() { return exercises; }
    public void setExercises(List<Exercise> exercises) { this.exercises = exercises; }
}
