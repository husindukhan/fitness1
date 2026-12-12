package com.example.fitness;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private View bottomNavLayout;
    private FIrebaseServices fbs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fbs = FIrebaseServices.getInstance();
        bottomNavLayout = findViewById(R.id.bottomNavLayout);

        Button btnHome = findViewById(R.id.btnHome);
        Button btnWorkout = findViewById(R.id.btnWorkout);
        Button btnScanner = findViewById(R.id.btnScanner);
        Button btnNutrition = findViewById(R.id.btnNutrition);
        Button btnProfile = findViewById(R.id.btnProfile);

        btnHome.setOnClickListener(v -> showFragment(new HomeFragment()));
        btnWorkout.setOnClickListener(v -> showFragment(new WorkoutFragments()));
        btnScanner.setOnClickListener(v -> showFragment(new ScannerFragment()));
        btnNutrition.setOnClickListener(v -> showFragment(new NutritionFragment()));
        btnProfile.setOnClickListener(v -> showFragment(new ProfileFragment()));

        // Check authentication status on startup
        if (savedInstanceState == null) {
            checkAuthAndRoute();
        }
    }

    private void checkAuthAndRoute() {
        // Always require manual login on every app startup as requested
        fbs.getAuth().signOut();
        bottomNavLayout.setVisibility(View.GONE);
        showFragment(new LoginFragment());
    }

    public void loadMainApp() {
        bottomNavLayout.setVisibility(View.VISIBLE);
        showFragment(new HomeFragment());
    }

    private void showFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainer, fragment);
        fragmentTransaction.commit();
    }
}
