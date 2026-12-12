package com.example.fitness;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class ScannerFragment extends Fragment {

    private ImageView ivScannedImage;
    private TextView tvScanStatus;
    private Button btnCaptureAnalyze;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    public ScannerFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        ivScannedImage.setImageURI(selectedImageUri);
                        tvScanStatus.setText("Image Loaded! Analyzing...");
                        
                        // Simulate AI Recognition after 1.5 seconds
                        ivScannedImage.postDelayed(() -> {
                            tvScanStatus.setText("AI Match Found!");
                            showAnalysisDialog();
                        }, 1500);
                    }
                }
        );
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_scanner, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ivScannedImage = view.findViewById(R.id.ivScannedImage);
        tvScanStatus = view.findViewById(R.id.tvScanStatus);
        btnCaptureAnalyze = view.findViewById(R.id.btnCaptureAnalyze);

        btnCaptureAnalyze.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });
    }

    private void showAnalysisDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("🤖 AI Scan Result: Lat Pulldown Machine")
                .setMessage("Confidence: 98.4%\n\n" +
                        "• Targeted Muscles: Latissimus Dorsi, Biceps\n" +
                        "• Suggested Weight: 45 kg × 10 reps\n" +
                        "• Safety Tip: Keep your chest lifted and pull smoothly to your upper chest.")
                .setPositiveButton("Save to Workout", (dialog, which) -> 
                    Toast.makeText(getContext(), "Saved to your workout history!", Toast.LENGTH_SHORT).show()
                )
                .setNegativeButton("Close", null)
                .show();
    }
}
