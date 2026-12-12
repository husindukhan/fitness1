package com.example.fitness;

import java.io.Serializable;
import java.util.ArrayList;

public class Workout implements Serializable {
    private String workoutId;
    private String id;
    private String name;
    private String description;
    private String difficulty;
    private String type;
    private String muscleGroup;
    private String imageUrl;
    private String imageUrl2;
    private ArrayList<Exercise> exercises;

    public Workout() {
        this.exercises = new ArrayList<>();
    }

    public Workout(String workoutId, String name, String type, String description, String muscleGroup, String imageUrl, String imageUrl2) {
        this.workoutId = workoutId;
        this.id = workoutId;
        this.name = name;
        this.type = type;
        this.description = description;
        this.muscleGroup = muscleGroup;
        this.imageUrl = imageUrl;
        this.imageUrl2 = imageUrl2;
        this.difficulty = "Intermediate";
        this.exercises = new ArrayList<>();
    }

    public String getWorkoutId() { return workoutId != null ? workoutId : id; }
    public void setWorkoutId(String workoutId) { this.workoutId = workoutId; this.id = workoutId; }

    public String getId() { return id != null ? id : workoutId; }
    public void setId(String id) { this.id = id; this.workoutId = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMuscleGroup() { return muscleGroup; }
    public void setMuscleGroup(String muscleGroup) { this.muscleGroup = muscleGroup; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getImageUrl2() { return imageUrl2; }
    public void setImageUrl2(String imageUrl2) { this.imageUrl2 = imageUrl2; }

    public ArrayList<Exercise> getExercises() { return exercises; }
    public void setExercises(ArrayList<Exercise> exercises) { this.exercises = exercises; }
}
