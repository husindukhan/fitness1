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
import android.widget.TextView;
import android.widget.Toast;

public class SignupFragment extends Fragment {

    private EditText etUsername, etEmail, etPassword;
    private Button btnSignup;
    private TextView tvLoginLink;
    private FIrebaseServices fbs;

    public SignupFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_signup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        etUsername = view.findViewById(R.id.etUsernameSignup);
        etEmail = view.findViewById(R.id.etEmailSignup);
        etPassword = view.findViewById(R.id.etPasswordSignup);
        btnSignup = view.findViewById(R.id.btnSignupSignup);
        tvLoginLink = view.findViewById(R.id.tvLoginLinkSignup);

        tvLoginLink.setOnClickListener(v -> gotoLoginFragment());

        btnSignup.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(getContext(), "Password must be at least 6 characters!", Toast.LENGTH_SHORT).show();
                return;
            }

            fbs.getAuth().createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        if (!isAdded()) return;
                        Toast.makeText(getContext(), "Account created successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Prompt profile setup immediately for new user, passing username
                        ProfileSetupDialog dialog = new ProfileSetupDialog();
                        dialog.setUsername(username);
                        dialog.setOnProfileSavedListener(() -> {
                            if (getActivity() instanceof MainActivity) {
                                ((MainActivity) getActivity()).loadMainApp();
                            }
                        });
                        dialog.show(getParentFragmentManager(), "ProfileSetupDialog");
                    })
                    .addOnFailureListener(e -> {
                        if (!isAdded()) return;
                        Toast.makeText(getContext(), "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void gotoLoginFragment() {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new LoginFragment())
                .commit();
    }
}
