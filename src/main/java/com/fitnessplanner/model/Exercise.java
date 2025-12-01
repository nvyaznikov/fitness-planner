package com.fitnessplanner.model;

public class Exercise {
    private int id;
    private int workoutId;
    private String name;
    private int sets;
    private int reps;
    private double weight;

    public Exercise(){}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getWorkoutId() { return workoutId; }
    public void setWorkoutId(int workoutId) { this.workoutId = workoutId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }
    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
}
