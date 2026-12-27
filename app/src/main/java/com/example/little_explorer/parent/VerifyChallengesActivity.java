package com.example.little_explorer.parent;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.res.ResourcesCompat;

import com.example.little_explorer.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerifyChallengesActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String parentId;

    private LinearLayout containerSubmissions;
    private TextView textPendingCount;
    private TextView textEmpty;

    private final int brown = Color.parseColor("#69401E");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_challenges);

        containerSubmissions =
                findViewById(R.id.containerSubmissions);

        textPendingCount =
                findViewById(R.id.textPendingCount);

        textEmpty =
                findViewById(R.id.textEmpty);

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null || user.isAnonymous()) {
            finish();
            return;
        }

        parentId = user.getUid();
        db = FirebaseFirestore.getInstance();

        loadSubmissions();
    }

    private void loadSubmissions() {

        containerSubmissions.removeAllViews();

        textEmpty.setVisibility(View.VISIBLE);
        textEmpty.setText("Loading challenges...");
        textPendingCount.setText("Pending Challenges: ...");

        db.collection("scavenger_submissions")
                .whereEqualTo("parentId", parentId)
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(this, snapshots -> {

                    textPendingCount.setText(
                            "Pending Challenges: "
                                    + snapshots.size()
                    );

                    if (snapshots.isEmpty()) {

                        textEmpty.setText(
                                "No pending challenges yet.\n\n"
                                        + "Submitted discoveries will appear here."
                        );

                        return;
                    }

                    textEmpty.setVisibility(View.GONE);

                    for (DocumentSnapshot submission :
                            snapshots.getDocuments()) {

                        addSubmissionCard(submission);
                    }
                })
                .addOnFailureListener(this, e -> {

                    textPendingCount.setText(
                            "Pending Challenges: unavailable"
                    );

                    textEmpty.setText(
                            "Unable to load challenges.\n"
                                    + e.getMessage()
                    );
                });
    }

    private void addSubmissionCard(
            DocumentSnapshot submission) {

        String childId = submission.getString("childId");
        String challenge = submission.getString("challenge");
        String photoBase64 = submission.getString("photoBase64");

        Long reward = submission.getLong("starsReward");

        long stars = reward == null ? 10 : reward;

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16), dp(16), dp(16), dp(16)
        );

        card.setBackground(
                roundedBackground("#FFFFFF", "#D8C6E9", 22)
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(16);

        containerSubmissions.addView(card, cardParams);

        // Child name

        TextView childName = createText(
                "Child Explorer", 23, true
        );

        card.addView(childName);

        if (childId != null && !childId.isEmpty()) {

            db.collection("parents")
                    .document(parentId)
                    .collection("children")
                    .document(childId)
                    .get()
                    .addOnSuccessListener(this, child -> {

                        String name = child.getString("name");

                        if (name != null) {
                            childName.setText(name);
                        }
                    });
        }

        // Challenge title

        TextView challengeText = createText(
                challenge == null
                        ? "Scavenger Hunt"
                        : challenge,
                18, true
        );

        challengeText.setPadding(0, dp(8), 0, dp(8));

        card.addView(challengeText);

        // Submitted photo

        ImageView photo = new ImageView(this);

        photo.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(210)
                )
        );

        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);

        photo.setBackground(
                roundedBackground("#F8F3E8", "#E5D9BC", 16)
        );

        photo.setClipToOutline(true);
        photo.setContentDescription("Submitted challenge photo");

        boolean validPhoto = false;

        if (photoBase64 != null && !photoBase64.isEmpty()) {

            try {

                byte[] imageBytes = Base64.decode(
                        photoBase64, Base64.DEFAULT
                );

                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        imageBytes, 0, imageBytes.length
                );

                if (bitmap != null) {
                    photo.setImageBitmap(bitmap);
                    validPhoto = true;
                }

            } catch (Exception e) {

                photo.setContentDescription(
                        "Photo unavailable"
                );
            }
        }

        card.addView(photo);

        if (!validPhoto) {

            card.addView(createText(
                    "Submitted photo unavailable", 14, false
            ));
        }

        // Reward

        TextView rewardText = createText(
                "Reward: " + stars + " stars",
                16, true
        );

        rewardText.setPadding(0, dp(12), 0, dp(4));

        card.addView(rewardText);

        // Status

        TextView statusText = createText(
                "Pending verification", 14, false
        );

        statusText.setTextColor(
                Color.parseColor("#8A641E")
        );

        statusText.setPadding(
                dp(12), dp(8), dp(12), dp(8)
        );

        statusText.setBackground(
                roundedBackground("#FFF0B5", "#FFF0B5", 14)
        );

        card.addView(statusText);

        // Approve and Reject buttons

        LinearLayout buttons = new LinearLayout(this);

        buttons.setOrientation(LinearLayout.HORIZONTAL);

        buttons.setPadding(0, dp(16), 0, 0);

        AppCompatButton approve = createButton(
                "Approve", "#A8D5A2"
        );

        AppCompatButton reject = createButton(
                "Reject", "#EBA9B8"
        );

        LinearLayout.LayoutParams approveParams =
                new LinearLayout.LayoutParams(
                        0, dp(52), 1
                );

        approveParams.rightMargin = dp(8);

        LinearLayout.LayoutParams rejectParams =
                new LinearLayout.LayoutParams(
                        0, dp(52), 1
                );

        buttons.addView(approve, approveParams);
        buttons.addView(reject, rejectParams);

        card.addView(buttons);

        approve.setEnabled(validPhoto);

        approve.setOnClickListener(v ->
                confirmReview(submission, true)
        );

        reject.setOnClickListener(v ->
                confirmReview(submission, false)
        );
    }

    private void confirmReview(
            DocumentSnapshot submission,
            boolean approved) {

        new AlertDialog.Builder(this)
                .setTitle(
                        approved
                                ? "Approve Challenge?"
                                : "Reject Challenge?"
                )
                .setMessage(
                        approved
                                ? "Reward this child for completing the challenge?"
                                : "Reject this submitted discovery?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                        approved ? "Approve" : "Reject",
                        (dialog, which) ->
                                reviewSubmission(
                                        submission, approved
                                )
                )
                .show();
    }

    private void reviewSubmission(
            DocumentSnapshot submission,
            boolean approved) {

        DocumentReference submissionRef =
                submission.getReference();

        db.runTransaction(transaction -> {

            DocumentSnapshot latest =
                    transaction.get(submissionRef);

            if (!latest.exists()) {
                throw new IllegalStateException(
                        "Submission not found."
                );
            }

            if (!parentId.equals(
                    latest.getString("parentId"))) {

                throw new IllegalStateException(
                        "Invalid parent account."
                );
            }

            if (!"pending".equals(
                    latest.getString("status"))) {

                return false;
            }

            if (approved) {

                String childId =
                        latest.getString("childId");

                if (childId == null || childId.isEmpty()) {

                    throw new IllegalStateException(
                            "Child profile not found."
                    );
                }

                DocumentReference childRef =
                        db.collection("parents")
                                .document(parentId)
                                .collection("children")
                                .document(childId);

                DocumentSnapshot child =
                        transaction.get(childRef);

                if (!child.exists()) {

                    throw new IllegalStateException(
                            "Child profile not found."
                    );
                }

                Long reward =
                        latest.getLong("starsReward");

                long stars = reward == null ? 10 : reward;

                transaction.update(
                        childRef,
                        "totalStars",
                        FieldValue.increment(stars),
                        "completedActivities",
                        FieldValue.increment(1)
                );
            }

            transaction.update(
                    submissionRef,
                    "status",
                    approved ? "approved" : "rejected",
                    "starsAwarded",
                    approved ? 10L : 0L,
                    "reviewedAt",
                    FieldValue.serverTimestamp()
            );

            return true;

        }).addOnSuccessListener(this, updated -> {

            Toast.makeText(
                    this,
                    !updated
                            ? "Already reviewed."
                            : approved
                            ? "Challenge approved!"
                            : "Challenge rejected!",
                    Toast.LENGTH_SHORT
            ).show();

            loadSubmissions();

        }).addOnFailureListener(this, e -> {

            Toast.makeText(
                    this,
                    "Unable to review: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    private TextView createText(
            String value, int size, boolean bold) {

        TextView text = new TextView(this);

        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(brown);

        text.setTypeface(
                ResourcesCompat.getFont(
                        this,
                        bold
                                ? R.font.fredoka_semibold
                                : R.font.nunito
                )
        );

        return text;
    }

    private AppCompatButton createButton(
            String label, String color) {

        AppCompatButton button =
                new AppCompatButton(this);

        button.setText(label);
        button.setTextSize(17);
        button.setAllCaps(false);
        button.setTextColor(brown);
        button.setGravity(Gravity.CENTER);

        button.setTypeface(
                ResourcesCompat.getFont(
                        this, R.font.fredoka_semibold
                )
        );

        button.setSupportBackgroundTintList(
                (ColorStateList) null
        );

        button.setBackground(
                roundedBackground(color, color, 20)
        );

        button.setStateListAnimator(null);

        return button;
    }

    private GradientDrawable roundedBackground(
            String color, String stroke, int radius) {

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(Color.parseColor(color));

        background.setCornerRadius(dp(radius));

        background.setStroke(
                dp(1), Color.parseColor(stroke)
        );

        return background;
    }

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}