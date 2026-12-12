package com.example.fitness;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvViewAll = view.findViewById(R.id.tvViewAllWorkouts);
        if (tvViewAll != null) {
            tvViewAll.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new WorkoutFragments())
                        .commit()
            );
        }

        CardView cardAiScan = view.findViewById(R.id.cardAiScan);
        if (cardAiScan != null) {
            cardAiScan.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new ScannerFragment())
                        .commit()
            );
        }

        Button btnMyPlan = view.findViewById(R.id.btnMyPlan);
        if (btnMyPlan != null) {
            btnMyPlan.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new PlanFragment())
                        .commit()
            );
        }

        View layoutWorkout1 = view.findViewById(R.id.layoutWorkout1);
        if (layoutWorkout1 != null) {
            layoutWorkout1.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new WorkoutFragments())
                        .commit()
            );
        }

        View layoutWorkout2 = view.findViewById(R.id.layoutWorkout2);
        if (layoutWorkout2 != null) {
            layoutWorkout2.setOnClickListener(v -> 
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new WorkoutFragments())
                        .commit()
            );
        }
    }
}
