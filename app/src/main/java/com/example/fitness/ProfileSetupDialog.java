package com.example.fitness;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.HashMap;
import java.util.Map;

public class ProfileSetupDialog extends DialogFragment {

    public interface OnProfileSavedListener {
        void onProfileSaved();
    }

    private EditText etAge, etWeight, etHeight;
    private Spinner spinnerGoal, spinnerWeightUnit;
    private OnProfileSavedListener listener;
    private String passedUsername = "";

    public void setOnProfileSavedListener(OnProfileSavedListener listener) {
        this.listener = listener;
    }

    public void setUsername(String username) {
        this.passedUsername = username;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        setCancelable(false);
        return inflater.inflate(R.layout.dialog_profile_setup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etAge = view.findViewById(R.id.etSetupAge);
        etWeight = view.findViewById(R.id.etSetupWeight);
        etHeight = view.findViewById(R.id.etSetupHeight);
        spinnerGoal = view.findViewById(R.id.spinnerSetupGoal);
        spinnerWeightUnit = view.findViewById(R.id.spinnerWeightUnit);
        Button btnSaveProfile = view.findViewById(R.id.btnSaveProfileSetup);

        // Populate Goal Spinner
        String[] goals = {
                "Lean Bulk",
                "Dirty Bulk",
                "Cutting / Weight Loss",
                "Muscle Hypertrophy",
                "Maintain Weight / General Fitness"
        };
        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, goals);
        spinnerGoal.setAdapter(goalAdapter);

        // Populate Weight Unit Spinner
        String[] units = {"kg", "lbs"};
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, units);
        spinnerWeightUnit.setAdapter(unitAdapter);

        btnSaveProfile.setOnClickListener(v -> {
            String ageStr = etAge.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();
            String heightStr = etHeight.getText().toString().trim();
            String unit = spinnerWeightUnit.getSelectedItem().toString();
            String goal = spinnerGoal.getSelectedItem().toString();

            if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in all personal info fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int age;
            double weight, height;
            try {
                age = Integer.parseInt(ageStr);
                weight = Double.parseDouble(weightStr);
                height = Double.parseDouble(heightStr);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show();
                return;
            }

            // Realistic validations
            if (age < 9 || age > 90) {
                Toast.makeText(getContext(), "Please enter a realistic age between 9 and 90", Toast.LENGTH_SHORT).show();
                return;
            }

            if (unit.equals("kg")) {
                if (weight < 20 || weight > 300) {
                    Toast.makeText(getContext(), "Please enter a realistic weight between 20 kg and 300 kg", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                if (weight < 44 || weight > 660) {
                    Toast.makeText(getContext(), "Please enter a realistic weight between 44 lbs and 660 lbs", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            if (height < 50 || height > 250) {
                Toast.makeText(getContext(), "Please enter a realistic height between 50 cm and 250 cm", Toast.LENGTH_SHORT).show();
                return;
            }

            String finalWeightFormatted = weightStr + " " + unit;
            String userId = FIrebaseServices.getInstance().getAuth().getCurrentUser().getUid();
            String email = FIrebaseServices.getInstance().getAuth().getCurrentUser().getEmail();
            String finalUsername = (passedUsername != null && !passedUsername.isEmpty()) ? passedUsername : email;

            Map<String, Object> profileData = new HashMap<>();
            profileData.put("id", userId);
            profileData.put("username", finalUsername);
            profileData.put("email", email);
            profileData.put("age", ageStr);
            profileData.put("weight", finalWeightFormatted);
            profileData.put("height", heightStr + " cm");
            profileData.put("goal", goal);

            FIrebaseServices.getInstance().getDb()
                    .collection("users").document(userId)
                    .set(profileData)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "Profile setup complete!", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onProfileSaved();
                        dismiss();
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Error saving profile: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
