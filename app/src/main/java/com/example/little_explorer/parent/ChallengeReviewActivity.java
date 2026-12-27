package com.example.little_explorer.parent;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.games.SubmissionReviewHelper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class ChallengeReviewActivity extends AppCompatActivity {

    private LinearLayout submissionList;

    private final SubmissionReviewHelper reviewHelper =
            new SubmissionReviewHelper();

    private final int purple = Color.parseColor("#8965C5");
    private final int dark = Color.parseColor("#37474F");

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setFitsSystemWindows(true);
        scrollView.setBackgroundColor(
                Color.parseColor("#FFF8E7"));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(24), dp(24), dp(24), dp(24));

        scrollView.addView(main);

        Button buttonBack = new Button(this);
        buttonBack.setText("← Back to Dashboard");
        buttonBack.setAllCaps(false);
        buttonBack.setTextColor(Color.WHITE);
        buttonBack.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(purple));

        buttonBack.setOnClickListener(v -> finish());

        main.addView(buttonBack);

        TextView title = createText(
                "📷 Verify Challenges", 26, purple);

        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(20), 0, dp(8));

        main.addView(title);

        TextView subtitle = createText(
                "Review your little explorers' discoveries!",
                16, dark);

        main.addView(subtitle);

        submissionList = new LinearLayout(this);
        submissionList.setOrientation(LinearLayout.VERTICAL);
        submissionList.setPadding(0, dp(16), 0, 0);

        main.addView(submissionList);

        setContentView(scrollView);

        loadSubmissions();
    }

    private void loadSubmissions() {

        submissionList.removeAllViews();

        submissionList.addView(
                createText("Loading challenges...", 16, dark));

        reviewHelper.fetchPendingSubmissions(
                new SubmissionReviewHelper.SubmissionsCallback() {

                    @Override
                    public void onSuccess(
                            @NonNull QuerySnapshot snapshot) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        submissionList.removeAllViews();

                        if (snapshot.isEmpty()) {

                            submissionList.addView(createText(
                                    "No pending challenges.\n\n"
                                            + "New submissions will appear here.",
                                    17, dark));

                            return;
                        }

                        for (DocumentSnapshot document :
                                snapshot.getDocuments()) {

                            addSubmissionCard(document);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Exception e) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        submissionList.removeAllViews();

                        submissionList.addView(createText(
                                "Unable to load challenges.\n"
                                        + e.getMessage(),
                                16, dark));
                    }
                });
    }

    private void addSubmissionCard(DocumentSnapshot document) {

        String challenge = document.getString("challenge");
        String childId = document.getString("childId");
        String photoBase64 = document.getString("photoBase64");

        String childName = "Little Explorer";

        for (ChildProfile child : ChildRepository.childList) {

            if (child.getChildId().equals(childId)) {

                childName = child.getAvatar()
                        + " " + child.getName();

                break;
            }
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        android.graphics.drawable.GradientDrawable background =
                new android.graphics.drawable.GradientDrawable();

        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(20));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.bottomMargin = dp(16);

        submissionList.addView(card, cardParams);

        TextView name = createText(childName, 20, purple);
        name.setTypeface(null, Typeface.BOLD);

        card.addView(name);

        TextView challengeText = createText(
                challenge == null ? "Scavenger Challenge" : challenge,
                18, dark);

        challengeText.setPadding(0, dp(8), 0, dp(8));

        card.addView(challengeText);

        TextView status = createText(
                "⏳ Pending verification", 14, dark);

        card.addView(status);

        ImageView image = new ImageView(this);

        image.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(220)));

        image.setScaleType(ImageView.ScaleType.FIT_CENTER);

        boolean photoAvailable = false;

        if (photoBase64 != null && !photoBase64.isEmpty()) {

            try {

                byte[] bytes = Base64.decode(
                        photoBase64, Base64.DEFAULT);

                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        bytes, 0, bytes.length);

                if (bitmap != null) {

                    image.setImageBitmap(bitmap);
                    photoAvailable = true;
                }

            } catch (Exception ignored) {
            }
        }

        if (photoAvailable) {

            card.addView(image);

        } else {

            card.addView(createText(
                    "Photo unavailable", 16, dark));
        }

        TextView reward = createText(
                "⭐ Reward: 10 stars", 16, purple);

        reward.setPadding(0, dp(8), 0, dp(8));

        card.addView(reward);

        Button approve = new Button(this);
        approve.setText("✓ Approve Challenge");
        approve.setAllCaps(false);
        approve.setTextColor(dark);

        approve.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#C8E6C9")));

        approve.setEnabled(photoAvailable);

        Button reject = new Button(this);
        reject.setText("✕ Reject Challenge");
        reject.setAllCaps(false);
        reject.setTextColor(dark);

        reject.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#FFCDD2")));

        card.addView(approve);
        card.addView(reject);

        approve.setOnClickListener(v ->
                confirmReview(document.getId(), true));

        reject.setOnClickListener(v ->
                confirmReview(document.getId(), false));
    }

    private void confirmReview(
            String submissionId, boolean approve) {

        new AlertDialog.Builder(this)
                .setTitle(approve
                        ? "Approve Challenge?"
                        : "Reject Challenge?")
                .setMessage(approve
                        ? "Award 10 stars to this little explorer?"
                        : "Are you sure you want to reject this submission?")
                .setPositiveButton(
                        approve ? "Approve" : "Reject",
                        (dialog, which) ->
                                reviewSubmission(submissionId, approve))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void reviewSubmission(
            String submissionId, boolean approve) {

        submissionList.removeAllViews();

        submissionList.addView(
                createText("Saving verification...", 16, dark));

        reviewHelper.reviewSubmission(
                submissionId,
                approve,
                10,
                approve ? "Great job!" : "Please try again.",
                new SubmissionReviewHelper.ReviewCallback() {

                    @Override
                    public void onSuccess(
                            @NonNull String newStatus,
                            int starsAwarded) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(
                                ChallengeReviewActivity.this,
                                approve
                                        ? "Approved! +10 Stars ⭐"
                                        : "Challenge rejected",
                                Toast.LENGTH_SHORT).show();

                        loadSubmissions();
                    }

                    @Override
                    public void onFailure(@NonNull Exception e) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        Toast.makeText(
                                ChallengeReviewActivity.this,
                                "Unable to review: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();

                        loadSubmissions();
                    }
                });
    }

    private TextView createText(
            String value, int size, int color) {

        TextView text = new TextView(this);

        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        return text;
    }

    private int dp(int value) {

        return Math.round(value *
                getResources().getDisplayMetrics().density);
    }
}
