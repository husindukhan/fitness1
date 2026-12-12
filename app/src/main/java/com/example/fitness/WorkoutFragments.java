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

public class WorkoutFragments extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private FIrebaseServices fbs;

    // Search & Browse UI
    private EditText etSearchWorkout;
    private Button btnSearch;
    private RecyclerView rvWorkoutResults;
    private WorkoutAdapter adapter;
    private List<Workout> workoutList;

    // Filter Buttons
    private Button btnFilterAll, btnFilterChest, btnFilterBack, btnFilterBiceps, btnFilterTriceps, btnFilterShoulders, btnFilterLegs, btnFilterAbs;

    public WorkoutFragments() {
        // Required empty public constructor
    }

    public static WorkoutFragments newInstance(String param1, String param2) {
        WorkoutFragments fragment = new WorkoutFragments();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_workout_fragments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        // Initialize UI
        etSearchWorkout = view.findViewById(R.id.etSearchWorkout);
        btnSearch = view.findViewById(R.id.btnSearch);
        rvWorkoutResults = view.findViewById(R.id.rvWorkoutResults);

        // Filter Buttons
        btnFilterAll = view.findViewById(R.id.btnFilterAll);
        btnFilterChest = view.findViewById(R.id.btnFilterChest);
        btnFilterBack = view.findViewById(R.id.btnFilterBack);
        btnFilterBiceps = view.findViewById(R.id.btnFilterBiceps);
        btnFilterTriceps = view.findViewById(R.id.btnFilterTriceps);
        btnFilterShoulders = view.findViewById(R.id.btnFilterShoulders);
        btnFilterLegs = view.findViewById(R.id.btnFilterLegs);
        btnFilterAbs = view.findViewById(R.id.btnFilterAbs);

        rvWorkoutResults.setLayoutManager(new LinearLayoutManager(getContext()));
        workoutList = new ArrayList<>();
        
        adapter = new WorkoutAdapter(getContext(), workoutList, wrk -> 
            Toast.makeText(getContext(), "Added to favorites: " + wrk.getName(), Toast.LENGTH_SHORT).show()
        );
        rvWorkoutResults.setAdapter(adapter);

        // Load all workouts by default (with local fallback)
        loadAllWorkouts();

        // Search Button Action
        btnSearch.setOnClickListener(v -> {
            String searchQuery = etSearchWorkout.getText().toString().trim();
            if (searchQuery.isEmpty()) {
                loadAllWorkouts();
                return;
            }

            fbs.getDb().collection("workouts")
                    .whereEqualTo("name", searchQuery)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!isAdded()) return;
                        workoutList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            Workout wrk = doc.toObject(Workout.class);
                            if (wrk != null) {
                                wrk.setId(doc.getId());
                                workoutList.add(wrk);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        if (workoutList.isEmpty()) {
                            Toast.makeText(getContext(), "No workouts found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Filter locally if search fails
                        List<Workout> filtered = new ArrayList<>();
                        for (Workout w : workoutList) {
                            if (w.getName() != null && w.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                                filtered.add(w);
                            }
                        }
                        workoutList.clear();
                        workoutList.addAll(filtered);
                        adapter.notifyDataSetChanged();
                    });
        });

        // Filter Click Listeners
        btnFilterAll.setOnClickListener(v -> loadAllWorkouts());
        btnFilterChest.setOnClickListener(v -> filterByMuscleGroup("Chest"));
        btnFilterBack.setOnClickListener(v -> filterByMuscleGroup("Back"));
        btnFilterBiceps.setOnClickListener(v -> filterByMuscleGroup("Biceps"));
        btnFilterTriceps.setOnClickListener(v -> filterByMuscleGroup("Triceps"));
        btnFilterShoulders.setOnClickListener(v -> filterByMuscleGroup("Shoulders"));
        btnFilterLegs.setOnClickListener(v -> filterByMuscleGroup("Legs"));
        btnFilterAbs.setOnClickListener(v -> filterByMuscleGroup("Abs"));
    }

    private void loadAllWorkouts() {
        fbs.getDb().collection("workouts").get()
                .addOnSuccessListener(result -> {
                    if (!isAdded()) return;
                    workoutList.clear();
                    if (result.isEmpty()) {
                        seedDefaultWorkouts();
                    } else {
                        for (DocumentSnapshot document : result.getDocuments()) {
                            Workout workoutItem = document.toObject(Workout.class);
                            if (workoutItem != null) {
                                workoutItem.setId(document.getId());
                                workoutList.add(workoutItem);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> loadLocalDefaultWorkouts());
    }

    private void loadLocalDefaultWorkouts() {
        if (!isAdded()) return;
        workoutList.clear();
        workoutList.add(new Workout("1", "Chest Press", "Strength", "Lie on a flat bench, grip barbell slightly wider than shoulder-width, lower to mid-chest and press up.", "Chest", "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b", "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61"));
        workoutList.add(new Workout("2", "Push-ups", "Strength", "Keep body in a plank position, lower chest to floor by bending arms, and push back up.", "Chest", "https://images.unsplash.com/photo-1598971639058-fab3c3109a00", "https://images.unsplash.com/photo-1566241142559-40e1dab266c6"));
        workoutList.add(new Workout("3", "Lat Pulldown", "Strength", "Sit at machine, grip bar wide, and pull down toward upper chest focusing on lats.", "Back", "https://images.unsplash.com/photo-1534438327276-14e5300c3a48", "https://images.unsplash.com/photo-1584735935682-2f2b69dff9d2"));
        workoutList.add(new Workout("4", "Pull-ups", "Strength", "Hang from pull-up bar with overhand grip, pull body up until chin clears the bar.", "Back", "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e", "https://images.unsplash.com/photo-1526506118085-60ce8714f8c5"));
        workoutList.add(new Workout("5", "Barbell Bicep Curl", "Strength", "Stand holding barbell underhand, curl bar up toward chest, squeezing biceps.", "Biceps", "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e", "https://images.unsplash.com/photo-1534367507873-d2d7e24c797f"));
        workoutList.add(new Workout("6", "Tricep Pushdown", "Strength", "Use cable machine with rope attachment, push down by extending elbows fully.", "Triceps", "https://images.unsplash.com/photo-1530822847156-5df68375cf1c", "https://images.unsplash.com/photo-1517838277536-f5f99be501cd"));
        workoutList.add(new Workout("7", "Overhead Shoulder Press", "Strength", "Press dumbbells or barbell overhead from shoulder height until arms are fully locked out.", "Shoulders", "https://images.unsplash.com/photo-1532029837206-abbe2b76ad0e", "https://images.unsplash.com/photo-1541534741688-6078c6bfb5c5"));
        workoutList.add(new Workout("8", "Barbell Squat", "Strength", "Rest barbell across upper back, bend knees and hips to lower until thighs are parallel to floor.", "Legs", "https://images.unsplash.com/photo-1574680096145-d05b474e2155", "https://images.unsplash.com/photo-1517838277536-f5f99be501cd"));
        workoutList.add(new Workout("9", "Plank", "Core", "Hold body in straight line supported on forearms and toes, engaging core muscles.", "Abs", "https://images.unsplash.com/photo-1566241142559-40e1dab266c6", "https://images.unsplash.com/photo-1518611012118-696072aa579a"));
        adapter.notifyDataSetChanged();
    }

    private void filterByMuscleGroup(String muscleGroup) {
        fbs.getDb().collection("workouts")
                .whereEqualTo("muscleGroup", muscleGroup)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!isAdded()) return;
                    workoutList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Workout wrk = doc.toObject(Workout.class);
                        if (wrk != null) {
                            wrk.setId(doc.getId());
                            workoutList.add(wrk);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if (workoutList.isEmpty()) {
                        Toast.makeText(getContext(), "No workouts found for " + muscleGroup, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    // Filter locally if Firestore fails
                    List<Workout> filtered = new ArrayList<>();
                    for (Workout w : workoutList) {
                        if (w.getMuscleGroup() != null && w.getMuscleGroup().equalsIgnoreCase(muscleGroup)) {
                            filtered.add(w);
                        }
                    }
                    workoutList.clear();
                    workoutList.addAll(filtered);
                    adapter.notifyDataSetChanged();
                });
    }

    private void seedDefaultWorkouts() {
        List<Workout> defaults = new ArrayList<>();
        defaults.add(new Workout("", "Chest Press", "Strength", "Lie on a flat bench, grip barbell slightly wider than shoulder-width, lower to mid-chest and press up.", "Chest", "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b", "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61"));
        defaults.add(new Workout("", "Push-ups", "Strength", "Keep body in a plank position, lower chest to floor by bending arms, and push back up.", "Chest", "https://images.unsplash.com/photo-1598971639058-fab3c3109a00", "https://images.unsplash.com/photo-1566241142559-40e1dab266c6"));
        defaults.add(new Workout("", "Lat Pulldown", "Strength", "Sit at machine, grip bar wide, and pull down toward upper chest focusing on lats.", "Back", "https://images.unsplash.com/photo-1534438327276-14e5300c3a48", "https://images.unsplash.com/photo-1584735935682-2f2b69dff9d2"));
        defaults.add(new Workout("", "Pull-ups", "Strength", "Hang from pull-up bar with overhand grip, pull body up until chin clears the bar.", "Back", "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e", "https://images.unsplash.com/photo-1526506118085-60ce8714f8c5"));
        defaults.add(new Workout("", "Barbell Bicep Curl", "Strength", "Stand holding barbell underhand, curl bar up toward chest, squeezing biceps.", "Biceps", "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e", "https://images.unsplash.com/photo-1534367507873-d2d7e24c797f"));
        defaults.add(new Workout("", "Tricep Pushdown", "Strength", "Use cable machine with rope attachment, push down by extending elbows fully.", "Triceps", "https://images.unsplash.com/photo-1530822847156-5df68375cf1c", "https://images.unsplash.com/photo-1517838277536-f5f99be501cd"));
        defaults.add(new Workout("", "Overhead Shoulder Press", "Strength", "Press dumbbells or barbell overhead from shoulder height until arms are fully locked out.", "Shoulders", "https://images.unsplash.com/photo-1532029837206-abbe2b76ad0e", "https://images.unsplash.com/photo-1541534741688-6078c6bfb5c5"));
        defaults.add(new Workout("", "Barbell Squat", "Strength", "Rest barbell across upper back, bend knees and hips to lower until thighs are parallel to floor.", "Legs", "https://images.unsplash.com/photo-1574680096145-d05b474e2155", "https://images.unsplash.com/photo-1517838277536-f5f99be501cd"));
        defaults.add(new Workout("", "Plank", "Core", "Hold body in straight line supported on forearms and toes, engaging core muscles.", "Abs", "https://images.unsplash.com/photo-1566241142559-40e1dab266c6", "https://images.unsplash.com/photo-1518611012118-696072aa579a"));

        for (Workout w : defaults) {
            DocumentReference doc = fbs.getDb().collection("workouts").document();
            w.setId(doc.getId());
            doc.set(w);
        }

        loadAllWorkouts();
    }

    private void showMessage(String message) {
        if (!isAdded()) return;
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }
}
