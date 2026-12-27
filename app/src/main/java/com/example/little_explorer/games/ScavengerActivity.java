package com.example.little_explorer.games;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.little_explorer.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class ScavengerActivity extends AppCompatActivity {

    public static final String EXTRA_CHILD_ID = "extra_child_id";
    public static final String EXTRA_PARENT_ID = "extra_parent_id";

    private static final String PREFS_NAME = "little_explorer_prefs";
    private static final String KEY_CHILD_ID = "active_child_id";
    private static final String KEY_PARENT_ID = "active_parent_id";

    private static final List<String> CHALLENGES = Arrays.asList(
            "Find something red!",
            "Find an object shaped like a circle!",
            "Find something green!",
            "Find a spoon or cup!"
    );

    private View layoutEmptyHint;
    private ImageView ivPreview;
    private Button btnSubmit;
    private TextView tvStatusPill;

    private File currentPhotoFile;
    private String currentChallenge;
    private String activeChildId;
    private String activeParentId;
    private String encodedPhotoBase64;
    private SubmissionStorage submissionStorage;

    // ORIGINAL CAMERA PERMISSION

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {

                        if (granted) {

                            launchCamera();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Camera permission is required.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

    // ORIGINAL PHOTO CAPTURE

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicture(),
                    success -> {

                        if (success
                                && currentPhotoFile != null
                                && currentPhotoFile.exists()) {

                            Bitmap bitmap = BitmapFactory.decodeFile(
                                    currentPhotoFile.getAbsolutePath()
                            );

                            if (bitmap != null) {

                                ivPreview.setImageBitmap(bitmap);

                                if (layoutEmptyHint != null) {

                                    layoutEmptyHint.setVisibility(View.GONE);
                                }

                                encodedPhotoBase64 =
                                        compressToBase64(bitmap);

                                btnSubmit.setEnabled(true);

                                updateStatusPill(
                                        hasChildProfile()
                                                ? "Photo ready to submit (" + activeChildId + ")"
                                                : "Photo ready to submit"
                                );
                            }
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_scavenger);

        // UPDATED UI: System bar spacing

        View rootView = findViewById(R.id.rootScavenger);

        ViewCompat.setOnApplyWindowInsetsListener(
                rootView,
                (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    v.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return insets;
                }
        );

        ViewCompat.requestApplyInsets(rootView);

        // NEW UI: Back button

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        // ORIGINAL SUBMISSION STORAGE

        submissionStorage = new SubmissionStorage(this);

        resolveActiveProfiles();

        // Connect existing UI components

        TextView tvChallenge = findViewById(R.id.tvChallenge);

        layoutEmptyHint = findViewById(R.id.layoutEmptyHint);

        ivPreview = findViewById(R.id.ivPreview);

        Button btnTakePhoto = findViewById(R.id.btnTakePhoto);

        btnSubmit = findViewById(R.id.btnSubmit);

        tvStatusPill = findViewById(R.id.tvStatusPill);

        // ORIGINAL RANDOM CHALLENGE

        currentChallenge = CHALLENGES.get(
                new Random().nextInt(CHALLENGES.size())
        );

        tvChallenge.setText(currentChallenge);

        // ORIGINAL PROFILE STATUS

        if (hasChildProfile()) {

            updateStatusPill(
                    "Active profile: " + activeChildId
            );

        } else {

            hideStatusPill();
        }

        // ORIGINAL BUTTON FUNCTIONALITY

        btnTakePhoto.setOnClickListener(v ->
                checkCameraPermissionAndOpen()
        );

        btnSubmit.setOnClickListener(v ->
                submitForVerification()
        );
    }

    // ORIGINAL ACTIVE PROFILE RESOLUTION

    private void resolveActiveProfiles() {

        SharedPreferences prefs = getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
        );

        activeChildId = getIntent().getStringExtra(
                EXTRA_CHILD_ID
        );

        if (isBlank(activeChildId)) {

            activeChildId = prefs.getString(
                    KEY_CHILD_ID,
                    null
            );
        }

        activeParentId = getIntent().getStringExtra(
                EXTRA_PARENT_ID
        );

        if (isBlank(activeParentId)) {

            activeParentId = prefs.getString(
                    KEY_PARENT_ID,
                    null
            );
        }
    }

    private boolean hasChildProfile() {

        return !isBlank(activeChildId);
    }

    // ORIGINAL STATUS DISPLAY

    private void updateStatusPill(String text) {

        if (tvStatusPill == null) {

            return;
        }

        tvStatusPill.setText(text);

        tvStatusPill.setVisibility(View.VISIBLE);
    }

    private void hideStatusPill() {

        if (tvStatusPill != null) {

            tvStatusPill.setVisibility(View.GONE);
        }
    }

    private boolean isBlank(String value) {

        return value == null || value.trim().isEmpty();
    }

    // ORIGINAL CAMERA PERMISSION CHECK

    private void checkCameraPermissionAndOpen() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {

            launchCamera();

        } else {

            cameraPermissionLauncher.launch(
                    Manifest.permission.CAMERA
            );
        }
    }

    // ORIGINAL CAMERA LAUNCH

    private void launchCamera() {

        try {

            File cacheDir = new File(
                    getCacheDir(),
                    "images"
            );

            if (!cacheDir.exists() && !cacheDir.mkdirs()) {

                Toast.makeText(
                        this,
                        "Failed to create cache directory.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            currentPhotoFile = File.createTempFile(
                    "scavenger_",
                    ".jpg",
                    cacheDir
            );

            String authority =
                    getPackageName() + ".fileprovider";

            Uri photoUri = FileProvider.getUriForFile(
                    this,
                    authority,
                    currentPhotoFile
            );

            takePictureLauncher.launch(photoUri);

        } catch (IOException e) {

            Toast.makeText(
                    this,
                    "Error opening camera: " + e.getMessage(),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // ORIGINAL PHOTO COMPRESSION

    private String compressToBase64(Bitmap source) {

        int maxSide = 800;

        int width = source.getWidth();

        int height = source.getHeight();

        float scale = Math.min(
                (float) maxSide / width,
                (float) maxSide / height
        );

        Bitmap scaled = scale < 1f
                ? Bitmap.createScaledBitmap(
                source,
                Math.round(width * scale),
                Math.round(height * scale),
                true
        )
                : source;

        ByteArrayOutputStream out =
                new ByteArrayOutputStream();

        scaled.compress(
                Bitmap.CompressFormat.JPEG,
                75,
                out
        );

        if (scaled != source) {

            scaled.recycle();
        }

        return Base64.encodeToString(
                out.toByteArray(),
                Base64.NO_WRAP
        );
    }

    // ORIGINAL SUBMISSION AND FIREBASE FUNCTIONALITY

    private void submitForVerification() {

        if (encodedPhotoBase64 == null) {

            Toast.makeText(
                    this,
                    "Please take a photo first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (isBlank(activeChildId)
                || isBlank(activeParentId)) {

            Toast.makeText(
                    this,
                    "Missing child or parent profile.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        btnSubmit.setEnabled(false);

        updateStatusPill("Submitting...");

        String submissionId =
                UUID.randomUUID().toString();

        String photoRef = currentPhotoFile != null
                ? Uri.fromFile(currentPhotoFile).toString()
                : "";

        // Save a local copy first so offline/local review still works.

        ScavengerSubmission localSubmission =
                new ScavengerSubmission(
                        submissionId,
                        currentChallenge,
                        photoRef,
                        ScavengerSubmission.STATUS_PENDING,
                        System.currentTimeMillis(),
                        0
                );

        submissionStorage.addSubmission(localSubmission);

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        Map<String, Object> submission =
                new HashMap<>();

        submission.put(
                "submissionId",
                submissionId
        );

        submission.put(
                "parentId",
                activeParentId
        );

        submission.put(
                "childId",
                activeChildId
        );

        submission.put(
                "challenge",
                currentChallenge
        );

        submission.put(
                "photoBase64",
                encodedPhotoBase64
        );

        submission.put(
                "status",
                "pending"
        );

        submission.put(
                "starsReward",
                10
        );

        submission.put(
                "createdAt",
                FieldValue.serverTimestamp()
        );

        db.collection("scavenger_submissions")
                .document(submissionId)
                .set(submission)

                .addOnSuccessListener(unused -> {

                    updateStatusPill(
                            hasChildProfile()
                                    ? "Submitted for " + activeChildId + " -> pending"
                                    : "Submitted -> pending"
                    );

                    Toast.makeText(
                            this,
                            "Waiting for parent verification.",
                            Toast.LENGTH_SHORT
                    ).show();

                    btnSubmit.setEnabled(false);
                })

                .addOnFailureListener(e -> {

                    btnSubmit.setEnabled(true);

                    updateStatusPill(
                            "Saved locally. Cloud upload failed."
                    );

                    Toast.makeText(
                            this,
                            "Saved locally; retry sync: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}
