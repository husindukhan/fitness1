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
import android.widget.Toast;

import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    private FIrebaseServices fbs;
    private TextView tvUsername, tvEmail, tvGoal, tvWeight, tvHeight, tvAge;
    private Button btnAdminPanel, btnLogout;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        tvUsername = view.findViewById(R.id.tvProfileUsername);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvGoal = view.findViewById(R.id.tvProfileGoal);
        tvWeight = view.findViewById(R.id.tvProfileWeight);
        tvHeight = view.findViewById(R.id.tvProfileHeight);
        tvAge = view.findViewById(R.id.tvProfileAge);
        btnAdminPanel = view.findViewById(R.id.btnAdminPanel);
        btnLogout = view.findViewById(R.id.btnLogout);

        loadUserProfile();

        btnLogout.setOnClickListener(v -> {
            fbs.getAuth().signOut();
            Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                requireActivity().recreate();
            }
        });

        btnAdminPanel.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new AdminFragment())
                    .commit();
        });
    }

    private void loadUserProfile() {
        FirebaseUser user = fbs.getAuth().getCurrentUser();
        if (user == null) {
            tvUsername.setText("Guest");
            tvEmail.setText("Not logged in");
            return;
        }

        tvEmail.setText(user.getEmail());
        String defaultName = user.getEmail() != null ? user.getEmail().split("@")[0] : "Apex User";
        tvUsername.setText(defaultName);
        tvGoal.setText("Goal: Muscle Hypertrophy");
        tvWeight.setText("75 kg");
        tvHeight.setText("180 cm");
        tvAge.setText("22");

        btnAdminPanel.setVisibility(View.VISIBLE);

        fbs.getDb().collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!isAdded()) return;
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString("username");
                        String weight = documentSnapshot.getString("weight");
                        String height = documentSnapshot.getString("height");
                        String age = documentSnapshot.getString("age");
                        String goal = documentSnapshot.getString("goal");

                        if (username != null && !username.isEmpty()) tvUsername.setText(username);
                        if (weight != null && !weight.isEmpty()) tvWeight.setText(weight);
                        if (height != null && !height.isEmpty()) tvHeight.setText(height);
                        if (age != null && !age.isEmpty()) tvAge.setText(age);
                        if (goal != null && !goal.isEmpty()) tvGoal.setText("Goal: " + goal);
                    }
                })
                .addOnFailureListener(e -> {
                    // Silent fallback -- no error toast
                });
    }
}
