package com.example.fitness;

import java.io.Serializable;

public class Exercise implements Serializable {
    private String exerciseId;
    private String name;
    private String description;
    private String muscleGroup;
    private String equipment;
    private int sets;
    private int reps;
    private String imageUrl;

    public Exercise() {}

    public Exercise(String exerciseId, String name, String description, String muscleGroup, String equipment, int sets, int reps, String imageUrl) {
        this.exerciseId = exerciseId;
        this.name = name;
        this.description = description;
        this.muscleGroup = muscleGroup;
        this.equipment = equipment;
        this.sets = sets;
        this.reps = reps;
        this.imageUrl = imageUrl;
    }

    public String getExerciseId() { return exerciseId; }
    public void setExerciseId(String exerciseId) { this.exerciseId = exerciseId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMuscleGroup() { return muscleGroup; }
    public void setMuscleGroup(String muscleGroup) { this.muscleGroup = muscleGroup; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
