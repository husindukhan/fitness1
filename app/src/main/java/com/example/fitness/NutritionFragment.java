package com.example.fitness;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class NutritionFragment extends Fragment {

    private FIrebaseServices fbs;
    private EditText etSearchFood;
    private Button btnSearchFood;
    private RecyclerView rvFood;
    private FoodAdapter adapter;
    private List<Food> foodList;

    public NutritionFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nutrition, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        etSearchFood = view.findViewById(R.id.etSearchFood);
        btnSearchFood = view.findViewById(R.id.btnSearchFood);
        rvFood = view.findViewById(R.id.rvFood);

        rvFood.setLayoutManager(new LinearLayoutManager(getContext()));
        foodList = new ArrayList<>();
        adapter = new FoodAdapter(getContext(), foodList, food -> 
            Toast.makeText(getContext(), "Selected: " + food.getName() + " (" + food.getCalories() + " kcal)", Toast.LENGTH_SHORT).show()
        );
        rvFood.setAdapter(adapter);

        loadFoods();

        btnSearchFood.setOnClickListener(v -> {
            String query = etSearchFood.getText().toString().trim();
            if (query.isEmpty()) {
                loadFoods();
                return;
            }
            fbs.getDb().collection("foods")
                    .whereEqualTo("name", query)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        foodList.clear();
                        for (DocumentSnapshot doc : snapshots) {
                            Food food = doc.toObject(Food.class);
                            if (food != null) {
                                food.setFoodId(doc.getId());
                                foodList.add(food);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        if (foodList.isEmpty()) {
                            Toast.makeText(getContext(), "No food found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Filter locally if search fails
                        List<Food> filtered = new ArrayList<>();
                        for (Food f : foodList) {
                            if (f.getName() != null && f.getName().toLowerCase().contains(query.toLowerCase())) {
                                filtered.add(f);
                            }
                        }
                        foodList.clear();
                        foodList.addAll(filtered);
                        adapter.notifyDataSetChanged();
                    });
        });
    }

    private void loadFoods() {
        fbs.getDb().collection("foods").get()
                .addOnSuccessListener(result -> {
                    foodList.clear();
                    if (result.isEmpty()) {
                        seedDefaultFoods();
                    } else {
                        for (DocumentSnapshot doc : result.getDocuments()) {
                            Food food = doc.toObject(Food.class);
                            if (food != null) {
                                food.setFoodId(doc.getId());
                                foodList.add(food);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> loadLocalDefaultFoods());
    }

    private void loadLocalDefaultFoods() {
        if (!isAdded()) return;
        foodList.clear();
        foodList.add(new Food("1", "Grilled Chicken Breast", 320, 45.0, 0.0, 7.0, "https://images.unsplash.com/photo-1604908176997-125f2596f378"));
        foodList.add(new Food("2", "Oatmeal & Banana Bowl", 280, 10.0, 55.0, 4.0, "https://images.unsplash.com/photo-1517673132405-a56a62b18caf"));
        foodList.add(new Food("3", "Brown Rice (1 cup)", 215, 5.0, 45.0, 1.8, "https://images.unsplash.com/photo-1516684732162-798a0062be99"));
        foodList.add(new Food("4", "Whey Protein Shake", 160, 30.0, 4.0, 2.0, "https://images.unsplash.com/photo-1579722821273-0f6c73a83c3e"));
        foodList.add(new Food("5", "Salmon Fillet (200g)", 412, 40.0, 0.0, 26.0, "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2"));
        foodList.add(new Food("6", "Greek Yogurt (1 cup)", 130, 20.0, 9.0, 4.0, "https://images.unsplash.com/photo-1488477181946-6428a0291777"));
        foodList.add(new Food("7", "Sweet Potato (medium)", 112, 2.0, 26.0, 0.1, "https://images.unsplash.com/photo-1596040033229-a9821ebd058d"));
        foodList.add(new Food("8", "Whole Eggs (2 large)", 144, 12.0, 1.0, 10.0, "https://images.unsplash.com/photo-1516448357486-1e69c6f4413a"));
        adapter.notifyDataSetChanged();
    }

    private void seedDefaultFoods() {
        List<Food> defaults = new ArrayList<>();
        defaults.add(new Food("", "Grilled Chicken Breast", 320, 45.0, 0.0, 7.0, "https://images.unsplash.com/photo-1604908176997-125f2596f378"));
        defaults.add(new Food("", "Oatmeal & Banana Bowl", 280, 10.0, 55.0, 4.0, "https://images.unsplash.com/photo-1517673132405-a56a62b18caf"));
        defaults.add(new Food("", "Brown Rice (1 cup)", 215, 5.0, 45.0, 1.8, "https://images.unsplash.com/photo-1516684732162-798a0062be99"));
        defaults.add(new Food("", "Whey Protein Shake", 160, 30.0, 4.0, 2.0, "https://images.unsplash.com/photo-1579722821273-0f6c73a83c3e"));
        defaults.add(new Food("", "Salmon Fillet (200g)", 412, 40.0, 0.0, 26.0, "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2"));
        defaults.add(new Food("", "Greek Yogurt (1 cup)", 130, 20.0, 9.0, 4.0, "https://images.unsplash.com/photo-1488477181946-6428a0291777"));
        defaults.add(new Food("", "Sweet Potato (medium)", 112, 2.0, 26.0, 0.1, "https://images.unsplash.com/photo-1596040033229-a9821ebd058d"));
        defaults.add(new Food("", "Whole Eggs (2 large)", 144, 12.0, 1.0, 10.0, "https://images.unsplash.com/photo-1516448357486-1e69c6f4413a"));

        for (Food f : defaults) {
            DocumentReference doc = fbs.getDb().collection("foods").document();
            f.setFoodId(doc.getId());
            doc.set(f);
        }
        loadFoods();
    }
}
