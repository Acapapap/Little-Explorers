package com.example.little_explorer.games;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.little_explorer.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ScavengerActivity extends AppCompatActivity {

    public static final String EXTRA_CHILD_ID = "extra_child_id";
    public static final String EXTRA_PARENT_ID = "extra_parent_id";

    private static final List<String> CHALLENGES = Arrays.asList(
            "Find something red!",
            "Find an object shaped like a circle!",
            "Find something green!",
            "Find a spoon or cup!"
    );

    private ImageView ivPreview;
    private Button btnSubmit;
    private TextView tvStatus;

    private File currentPhotoFile;
    private String currentChallenge;
    private String activeChildId;
    private String activeParentId;
    private String encodedPhotoBase64;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && currentPhotoFile != null && currentPhotoFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoFile.getAbsolutePath());
                    if (bitmap != null) {
                        ivPreview.setImageBitmap(bitmap);
                        encodedPhotoBase64 = compressToBase64(bitmap);
                        btnSubmit.setEnabled(true);
                        tvStatus.setText("Photo ready to submit (childId: " + activeChildId + ")");
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scavenger);

        // Dummy IDs for standalone testing; replace key mapping once wired with Member 1
        activeChildId = getIntent().getStringExtra(EXTRA_CHILD_ID);
        if (activeChildId == null || activeChildId.trim().isEmpty()) {
            activeChildId = "demo_child_01";
        }

        activeParentId = getIntent().getStringExtra(EXTRA_PARENT_ID);
        if (activeParentId == null || activeParentId.trim().isEmpty()) {
            activeParentId = "demo_parent_01";
        }

        TextView tvChallenge = findViewById(R.id.tvChallenge);
        ivPreview = findViewById(R.id.ivPreview);
        Button btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvStatus = findViewById(R.id.tvStatus);

        currentChallenge = CHALLENGES.get(new Random().nextInt(CHALLENGES.size()));
        tvChallenge.setText(currentChallenge);
        tvStatus.setText("Active profile (dummy): " + activeChildId);

        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndOpen());
        btnSubmit.setOnClickListener(v -> submitForVerification());
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        try {
            File cacheDir = new File(getCacheDir(), "images");
            if (!cacheDir.exists() && !cacheDir.mkdirs()) {
                Toast.makeText(this, "Failed to create cache directory.", Toast.LENGTH_SHORT).show();
                return;
            }
            currentPhotoFile = File.createTempFile("scavenger_", ".jpg", cacheDir);
            String authority = getPackageName() + ".fileprovider";
            Uri photoUri = FileProvider.getUriForFile(this, authority, currentPhotoFile);
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            Toast.makeText(this, "Error opening camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String compressToBase64(Bitmap source) {
        Bitmap scaled = Bitmap.createScaledBitmap(source, 640, 480, true);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 70, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    private void submitForVerification() {
        if (encodedPhotoBase64 == null) {
            return;
        }
        // TODO: Save to Firestore/Realtime DB with parentId, childId, challenge, photoBase64, status = "pending"
        tvStatus.setText("Submitted (dummy) for " + activeChildId + " -> pending");
        Toast.makeText(this, "Waiting for parent verification.", Toast.LENGTH_SHORT).show();
        btnSubmit.setEnabled(false);
    }
}
