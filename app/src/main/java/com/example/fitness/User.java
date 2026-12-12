package com.example.fitness;

import java.io.Serializable;
import java.util.ArrayList;

public class User implements Serializable {
    private String username;
    private String id;
    private ArrayList<Workout> workouts;
    private ArrayList<Plan> plans;

    public User() {
        this.workouts = new ArrayList<>();
        this.plans = new ArrayList<>();
    }

    public User(String username, String id, ArrayList<Workout> workouts, ArrayList<Plan> plans) {
        this.username = username;
        this.id = id;
        this.workouts = workouts != null ? workouts : new ArrayList<>();
        this.plans = plans != null ? plans : new ArrayList<>();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ArrayList<Workout> getWorkouts() { return workouts; }
    public void setWorkouts(ArrayList<Workout> workouts) { this.workouts = workouts; }

    public ArrayList<Plan> getPlans() { return plans; }
    public void setPlans(ArrayList<Plan> plans) { this.plans = plans; }
}
