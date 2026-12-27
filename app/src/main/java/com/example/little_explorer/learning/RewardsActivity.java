package com.example.little_explorer.learning;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.little_explorer.R;
import com.example.little_explorer.parent.ChildRepository;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class RewardsActivity extends AppCompatActivity {

    // Total stars needed for each level.

    private static final int[] LEVEL_REQUIREMENTS = {
            0, 20, 50, 100, 150, 200
    };

    private static final String[] LEVEL_NAMES = {
            "Little Explorer",
            "Curious Explorer",
            "Brave Explorer",
            "Super Explorer",
            "Star Explorer",
            "Master Explorer"
    };

    private TextView textRewardGreeting;
    private TextView textCurrentLevel;
    private TextView textLevelTitle;
    private TextView textTotalStars;
    private TextView textNextLevel;
    private TextView textCompletedActivities;
    private TextView textUnlockedBadges;

    private LinearProgressIndicator progressNextLevel;

    private LinearLayout layoutAchievements;

    private String parentId;
    private String childId;

    private ListenerRegistration rewardListener;

    private AlertDialog levelUpDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_rewards);

        // System bar spacing.

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.rewardsRoot),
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

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        // Connect XML components.

        textRewardGreeting =
                findViewById(R.id.textRewardGreeting);

        textCurrentLevel =
                findViewById(R.id.textCurrentLevel);

        textLevelTitle =
                findViewById(R.id.textLevelTitle);

        textTotalStars =
                findViewById(R.id.textTotalStars);

        textNextLevel =
                findViewById(R.id.textNextLevel);

        textCompletedActivities =
                findViewById(R.id.textCompletedActivities);

        textUnlockedBadges =
                findViewById(R.id.textUnlockedBadges);

        progressNextLevel =
                findViewById(R.id.progressNextLevel);

        layoutAchievements =
                findViewById(R.id.layoutAchievements);

        resolveActiveProfile();
    }

    // Resolve the currently selected child.

    private void resolveActiveProfile() {

        SharedPreferences prefs =
                getSharedPreferences(
                        "little_explorer_prefs",
                        MODE_PRIVATE
                );

        parentId = prefs.getString(
                "active_parent_id",
                null
        );

        childId = prefs.getString(
                "active_child_id",
                null
        );

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user != null && !user.isAnonymous()) {

            parentId = user.getUid();

            if (!isBlank(ChildRepository.selectedChildId)) {

                childId = ChildRepository.selectedChildId;
            }
        }

        if (isBlank(childId)) {

            childId = getIntent().getStringExtra(
                    "extra_child_id"
            );
        }

        if (isBlank(parentId)) {

            parentId = getIntent().getStringExtra(
                    "extra_parent_id"
            );
        }
    }

    @Override
    protected void onStart() {

        super.onStart();

        loadRewards();
    }

    @Override
    protected void onStop() {

        super.onStop();

        if (rewardListener != null) {

            rewardListener.remove();

            rewardListener = null;
        }

        if (levelUpDialog != null) {

            levelUpDialog.dismiss();

            levelUpDialog = null;
        }
    }

    // Read the actual child progress from Firebase.

    private void loadRewards() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null
                || isBlank(parentId)
                || isBlank(childId)) {

            showError("Please select a child profile first.");

            return;
        }

        rewardListener = FirebaseFirestore.getInstance()
                .collection("parents")
                .document(parentId)
                .collection("children")
                .document(childId)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {

                        showError(
                                "Unable to load rewards."
                        );

                        return;
                    }

                    if (snapshot == null
                            || !snapshot.exists()) {

                        showError(
                                "Child profile not found."
                        );

                        return;
                    }

                    Long savedStars =
                            snapshot.getLong("totalStars");

                    Long savedActivities =
                            snapshot.getLong(
                                    "completedActivities"
                            );

                    long totalStars = savedStars != null
                            ? Math.max(0L, savedStars)
                            : 0L;

                    long completedActivities =
                            savedActivities != null
                                    ? Math.max(0L, savedActivities)
                                    : 0L;

                    String childName =
                            snapshot.getString("name");

                    if (!isBlank(childName)) {

                        textRewardGreeting.setText(
                                "Great exploring, "
                                        + childName + "!"
                        );
                    }

                    displayRewards(
                            totalStars,
                            completedActivities
                    );

                    // Only record level-up notifications
                    // after confirmed server data arrives.

                    if (!snapshot.getMetadata().isFromCache()
                            && !snapshot.getMetadata()
                            .hasPendingWrites()) {

                        checkLevelUp(
                                calculateLevel(totalStars)
                        );
                    }
                });
    }

    // Calculate level from the total stars.

    private int calculateLevel(long stars) {

        int level = 1;

        for (int i = 0;
             i < LEVEL_REQUIREMENTS.length;
             i++) {

            if (stars >= LEVEL_REQUIREMENTS[i]) {

                level = i + 1;
            }
        }

        return level;
    }

    // Display current stars, level and next goal.

    private void displayRewards(
            long totalStars,
            long completedActivities) {

        int currentLevel =
                calculateLevel(totalStars);

        textCurrentLevel.setText(
                "Level " + currentLevel
        );

        textLevelTitle.setText(
                LEVEL_NAMES[currentLevel - 1]
        );

        textTotalStars.setText(
                totalStars + " Stars"
        );

        textCompletedActivities.setText(
                String.valueOf(completedActivities)
        );

        textUnlockedBadges.setText(
                currentLevel
                        + " / "
                        + LEVEL_NAMES.length
        );

        if (currentLevel < LEVEL_REQUIREMENTS.length) {

            int currentRequirement =
                    LEVEL_REQUIREMENTS[currentLevel - 1];

            int nextRequirement =
                    LEVEL_REQUIREMENTS[currentLevel];

            long remainingStars =
                    nextRequirement - totalStars;

            int progress = (int) (
                    (totalStars - currentRequirement)
                            * 100.0
                            / (nextRequirement
                            - currentRequirement)
            );

            progress = Math.max(
                    0,
                    Math.min(100, progress)
            );

            progressNextLevel.setProgressCompat(
                    progress,
                    true
            );

            textNextLevel.setText(
                    remainingStars
                            + " more stars to Level "
                            + (currentLevel + 1)
                            + "!\n"
                            + "Next: "
                            + LEVEL_NAMES[currentLevel]
            );

        } else {

            progressNextLevel.setProgressCompat(
                    100,
                    true
            );

            textNextLevel.setText(
                    "Amazing! All levels unlocked!"
            );
        }

        displayAchievements(totalStars);
    }

    // Generate all achievement badges.

    private void displayAchievements(long stars) {

        layoutAchievements.removeAllViews();

        for (int i = 0;
             i < LEVEL_NAMES.length;
             i++) {

            boolean unlocked =
                    stars >= LEVEL_REQUIREMENTS[i];

            addAchievementCard(
                    LEVEL_NAMES[i],
                    LEVEL_REQUIREMENTS[i],
                    unlocked
            );
        }
    }

    private void addAchievementCard(
            String title,
            int requiredStars,
            boolean unlocked) {

        MaterialCardView card =
                new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        card.setLayoutParams(cardParams);

        card.setRadius(dp(20));

        card.setCardElevation(0);

        card.setStrokeWidth(dp(1));

        card.setCardBackgroundColor(
                Color.parseColor(
                        unlocked
                                ? "#DCEED1"
                                : "#F0EAE1"
                )
        );

        card.setStrokeColor(
                ColorStateList.valueOf(
                        Color.parseColor(
                                unlocked
                                        ? "#79B17A"
                                        : "#D5C9BA"
                        )
                )
        );

        LinearLayout row = new LinearLayout(this);

        row.setOrientation(LinearLayout.HORIZONTAL);

        row.setGravity(Gravity.CENTER_VERTICAL);

        row.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(16)
        );

        // Badge icon.

        ImageView badgeIcon = new ImageView(this);

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(
                        dp(40),
                        dp(40)
                );

        iconParams.setMarginEnd(dp(14));

        badgeIcon.setLayoutParams(iconParams);

        badgeIcon.setImageResource(
                unlocked
                        ? R.drawable.ic_reward_trophy
                        : R.drawable.ic_reward_lock
        );

        row.addView(badgeIcon);

        // Badge title and description.

        LinearLayout textContainer =
                new LinearLayout(this);

        textContainer.setOrientation(
                LinearLayout.VERTICAL
        );

        textContainer.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                )
        );

        TextView titleView = new TextView(this);

        titleView.setText(title);

        titleView.setTextSize(19);

        titleView.setTextColor(
                Color.parseColor("#69401E")
        );

        titleView.setTypeface(
                ResourcesCompat.getFont(
                        this,
                        R.font.fredoka_semibold
                )
        );

        textContainer.addView(titleView);

        TextView descriptionView =
                new TextView(this);

        descriptionView.setText(
                requiredStars
                        + " stars required"
        );

        descriptionView.setTextSize(13);

        descriptionView.setTextColor(
                Color.parseColor("#80654F")
        );

        descriptionView.setTypeface(
                ResourcesCompat.getFont(
                        this,
                        R.font.nunito
                )
        );

        textContainer.addView(descriptionView);

        row.addView(textContainer);

        // Locked or unlocked indicator.

        ImageView statusIcon = new ImageView(this);

        statusIcon.setLayoutParams(
                new LinearLayout.LayoutParams(
                        dp(26),
                        dp(26)
                )
        );

        statusIcon.setImageResource(
                unlocked
                        ? R.drawable.ic_reward_unlocked
                        : R.drawable.ic_reward_lock
        );

        statusIcon.setContentDescription(
                unlocked ? "Unlocked" : "Locked"
        );

        row.addView(statusIcon);

        card.addView(row);

        layoutAchievements.addView(card);
    }

    // Show a level-up popup once per level
    // for the selected child on this device.

    private void checkLevelUp(int currentLevel) {

        SharedPreferences prefs =
                getSharedPreferences(
                        "explorer_reward_preferences",
                        MODE_PRIVATE
                );

        String key = "last_level_"
                + parentId
                + "_"
                + childId;

        int previousLevel = prefs.getInt(
                key,
                1
        );

        if (currentLevel > previousLevel) {

            if (levelUpDialog != null) {

                levelUpDialog.dismiss();
            }

            levelUpDialog =
                    new AlertDialog.Builder(this)

                            .setTitle("Level Up!")

                            .setIcon(
                                    R.drawable.ic_reward_trophy
                            )

                            .setMessage(
                                    "Congratulations!\n\n"
                                            + "You reached Level "
                                            + currentLevel
                                            + "!\n\n"
                                            + "New badge unlocked:\n"
                                            + LEVEL_NAMES[
                                            currentLevel - 1
                                            ]
                            )

                            .setPositiveButton(
                                    "Awesome!",
                                    (dialog, which) -> {

                                        prefs.edit()
                                                .putInt(
                                                        key,
                                                        currentLevel
                                                )
                                                .apply();

                                        dialog.dismiss();
                                    }
                            )

                            .setCancelable(false)

                            .create();

            levelUpDialog.show();
        }
    }

    private void showError(String message) {

        textCurrentLevel.setText("Unavailable");

        textLevelTitle.setText("");

        textTotalStars.setText("—");

        textNextLevel.setText(message);

        textCompletedActivities.setText("—");

        textUnlockedBadges.setText("—");

        progressNextLevel.setProgressCompat(
                0,
                false
        );

        layoutAchievements.removeAllViews();

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private boolean isBlank(String value) {

        return value == null
                || value.trim().isEmpty();
    }

    private int dp(float value) {

        return Math.round(
                value
                        * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}
