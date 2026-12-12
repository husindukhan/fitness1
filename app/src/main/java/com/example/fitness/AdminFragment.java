package com.example.fitness;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentReference;

public class AdminFragment extends Fragment {

    private FIrebaseServices fbs;
    private EditText etWorkoutName, etWorkoutType, etWorkoutMuscle, etWorkoutDesc, etWorkoutImg1;
    private EditText etFoodName, etFoodCalories, etFoodProtein;
    private Button btnAddWorkout, btnAddFood;

    public AdminFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        etWorkoutName = view.findViewById(R.id.etAdminWorkoutName);
        etWorkoutType = view.findViewById(R.id.etAdminWorkoutType);
        etWorkoutMuscle = view.findViewById(R.id.etAdminMuscleGroup);
        etWorkoutDesc = view.findViewById(R.id.etAdminWorkoutDesc);
        etWorkoutImg1 = view.findViewById(R.id.etAdminWorkoutImg1);
        btnAddWorkout = view.findViewById(R.id.btnAddWorkoutAdmin);

        etFoodName = view.findViewById(R.id.etAdminFoodName);
        etFoodCalories = view.findViewById(R.id.etAdminFoodCalories);
        etFoodProtein = view.findViewById(R.id.etAdminFoodProtein);
        btnAddFood = view.findViewById(R.id.btnAddFoodAdmin);

        btnAddWorkout.setOnClickListener(v -> {
            String name = etWorkoutName.getText().toString().trim();
            String type = etWorkoutType.getText().toString().trim();
            String muscle = etWorkoutMuscle.getText().toString().trim();
            String desc = etWorkoutDesc.getText().toString().trim();
            String img = etWorkoutImg1.getText().toString().trim();

            if (name.isEmpty() || type.isEmpty() || muscle.isEmpty() || desc.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in all workout fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (img.isEmpty()) {
                img = "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b";
            }

            DocumentReference doc = fbs.getDb().collection("workouts").document();
            Workout workout = new Workout(doc.getId(), name, type, desc, muscle, img, img);
            doc.set(workout)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "New Workout Added!", Toast.LENGTH_SHORT).show();
                        etWorkoutName.setText("");
                        etWorkoutType.setText("");
                        etWorkoutMuscle.setText("");
                        etWorkoutDesc.setText("");
                        etWorkoutImg1.setText("");
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        btnAddFood.setOnClickListener(v -> {
            String name = etFoodName.getText().toString().trim();
            String calStr = etFoodCalories.getText().toString().trim();
            String proStr = etFoodProtein.getText().toString().trim();

            if (name.isEmpty() || calStr.isEmpty() || proStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in all food fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int calories = Integer.parseInt(calStr);
            double protein = Double.parseDouble(proStr);

            DocumentReference doc = fbs.getDb().collection("foods").document();
            Food food = new Food(doc.getId(), name, calories, protein, 20.0, 5.0, "https://images.unsplash.com/photo-1604908176997-125f2596f378");
            doc.set(food)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "New Food Added!", Toast.LENGTH_SHORT).show();
                        etFoodName.setText("");
                        etFoodCalories.setText("");
                        etFoodProtein.setText("");
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}
