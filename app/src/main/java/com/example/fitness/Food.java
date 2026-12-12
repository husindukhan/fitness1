package com.example.fitness;

import java.io.Serializable;

public class Food implements Serializable {
    private String foodId;
    private String name;
    private int calories;
    private double protein;
    private double carbs;
    private double fats;
    private String imageUrl;

    public Food() {}

    public Food(String foodId, String name, int calories, double protein, double carbs, double fats, String imageUrl) {
        this.foodId = foodId;
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
        this.imageUrl = imageUrl;
    }

    public String getFoodId() { return foodId; }
    public void setFoodId(String foodId) { this.foodId = foodId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }

    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }

    public double getFats() { return fats; }
    public void setFats(double fats) { this.fats = fats; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
