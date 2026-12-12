package com.example.fitness;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseUser;

public class PlanFragment extends Fragment {

    private FIrebaseServices fbs;
    private TextView tvSubtitle, tvWorkoutDetails, tvDietDetails;

    public PlanFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_plan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        tvSubtitle = view.findViewById(R.id.tvPlanGoalSubtitle);
        tvWorkoutDetails = view.findViewById(R.id.tvPlanWorkoutDetails);
        tvDietDetails = view.findViewById(R.id.tvPlanDietDetails);

        FirebaseUser user = fbs.getAuth().getCurrentUser();
        if (user != null) {
            fbs.getDb().collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (!isAdded()) return;
                        if (doc.exists()) {
                            String goal = doc.getString("goal");
                            if (goal != null) {
                                tvSubtitle.setText("Tailored for your goal: " + goal);
                                if (goal.toLowerCase().contains("bulk")) {
                                    tvWorkoutDetails.setText("• Day 1: Heavy Chest & Triceps (Hypertrophy Focus)\n\n• Day 2: Back & Biceps (High Volume)\n\n• Day 3: Heavy Legs & Shoulders\n\n• Day 4: Rest & Surplus Nutrition");
                                    tvDietDetails.setText("• Calorie Target: Maintenance + 350 kcal (Surplus)\n\n• Protein Target: 2.2g per kg bodyweight\n\n• Recommended: Grilled Chicken, Rice, Protein Shakes, Peanut Butter");
                                } else if (goal.toLowerCase().contains("cut") || goal.toLowerCase().contains("loss")) {
                                    tvWorkoutDetails.setText("• Day 1: Upper Body Strength & HIIT\n\n• Day 2: Lower Body & Core Cardio\n\n• Day 3: Full Body Circuit\n\n• Day 4: Active Recovery & Cardio");
                                    tvDietDetails.setText("• Calorie Target: Maintenance - 500 kcal (Deficit)\n\n• Protein Target: 2.4g per kg bodyweight\n\n• Recommended: Chicken Breast, Salmon, Green Veggies, Greek Yogurt");
                                }
                            }
                        }
                    });
        }
    }
}
