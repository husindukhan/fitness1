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

import com.google.firebase.auth.FirebaseUser;

public class LoginFragment extends Fragment {

    private EditText etUsername, etPassword;
    private TextView tvSignupLink, tvForgotPassword;
    private Button btnLogin;
    private FIrebaseServices fbs;

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fbs = FIrebaseServices.getInstance();

        etUsername = view.findViewById(R.id.etUsernameLogin);
        etPassword = view.findViewById(R.id.etPasswordLogin);
        btnLogin = view.findViewById(R.id.btnLoginLogin);
        tvSignupLink = view.findViewById(R.id.tvSignupLinkLogin);
        tvForgotPassword = view.findViewById(R.id.tvForgotPassword);

        tvSignupLink.setOnClickListener(v -> gotoSignupFragment());

        tvForgotPassword.setOnClickListener(v -> {
            String email = etUsername.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(getContext(), "Please enter your email above first", Toast.LENGTH_SHORT).show();
                return;
            }
            fbs.getAuth().sendPasswordResetEmail(email)
                    .addOnSuccessListener(unused -> Toast.makeText(getContext(), "Password reset email sent!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        btnLogin.setOnClickListener(v -> {
            String email = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "Some fields are empty!", Toast.LENGTH_SHORT).show();
                return;
            }

            fbs.getAuth().signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        if (!isAdded()) return;
                        Toast.makeText(getContext(), "Logged in successfully!", Toast.LENGTH_SHORT).show();
                        checkProfileAndProceed();
                    })
                    .addOnFailureListener(e -> {
                        if (!isAdded()) return;
                        Toast.makeText(getContext(), "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void checkProfileAndProceed() {
        FirebaseUser user = fbs.getAuth().getCurrentUser();
        if (user == null) return;

        fbs.getDb().collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!isAdded()) return;
                    if (documentSnapshot.exists()) {
                        // Profile completed -> Go to MainActivity main app
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).loadMainApp();
                        }
                    } else {
                        // Profile missing -> Show ProfileSetupDialog
                        ProfileSetupDialog dialog = new ProfileSetupDialog();
                        dialog.setOnProfileSavedListener(() -> {
                            if (getActivity() instanceof MainActivity) {
                                ((MainActivity) getActivity()).loadMainApp();
                            }
                        });
                        dialog.show(getParentFragmentManager(), "ProfileSetupDialog");
                    }
                })
                .addOnFailureListener(e -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).loadMainApp();
                    }
                });
    }

    private void gotoSignupFragment() {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new SignupFragment())
                .commit();
    }
}
