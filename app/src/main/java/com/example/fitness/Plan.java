package com.example.fitness;

import java.io.Serializable;
import java.util.ArrayList;

public class Plan implements Serializable {
    private String planId;
    private String name;
    private int duration;
    private String goal;
    private ArrayList<Workout> workouts;

    public Plan() {
        this.workouts = new ArrayList<>();
    }

    public Plan(String planId, String name, int duration, String goal, ArrayList<Workout> workouts) {
        this.planId = planId;
        this.name = name;
        this.duration = duration;
        this.goal = goal;
        this.workouts = workouts != null ? workouts : new ArrayList<>();
    }

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public ArrayList<Workout> getWorkouts() { return workouts; }
    public void setWorkouts(ArrayList<Workout> workouts) { this.workouts = workouts; }
}
