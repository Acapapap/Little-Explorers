package com.example.little_explorer.games;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.little_explorer.R;
import com.example.little_explorer.parent.ChildRepository;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ShakeQuizActivity extends AppCompatActivity
        implements SensorEventListener {

    // ORIGINAL SHAKE SETTINGS

    private static final float SHAKE_THRESHOLD = 12.0f;

    private static final long SHAKE_COOLDOWN_MS = 900L;

    // ORIGINAL QUESTIONS

    private static final List<String[]> QUESTIONS =
            Arrays.asList(

                    new String[]{
                            "Which planet is known as the Red Planet?",
                            "Mars", "Venus", "Jupiter", "Mars"
                    },

                    new String[]{
                            "How many legs does a spider have?",
                            "6", "8", "10", "8"
                    },

                    new String[]{
                            "What color do you get by mixing blue and yellow?",
                            "Green", "Purple", "Orange", "Green"
                    },

                    new String[]{
                            "Which animal says 'meow'?",
                            "Dog", "Cat", "Cow", "Cat"
                    }
            );

    private SensorManager sensorManager;

    private Sensor accelerometer;

    private long lastShakeTime = 0L;

    private float lastAccel =
            SensorManager.GRAVITY_EARTH;

    private float currentAccel =
            SensorManager.GRAVITY_EARTH;

    private TextView tvQuestion;
    private TextView tvHint;
    private TextView tvScore;
    private TextView tvFeedback;

    private AppCompatButton btnBack;

    private MaterialButton btnOptA;
    private MaterialButton btnOptB;
    private MaterialButton btnOptC;

    private int currentIndex = 0;

    private int score = 0;

    private final Random random = new Random();

    // NEW: Active child profile.

    private String activeParentId;

    private String activeChildId;

    // NEW: Prevent duplicate answers in the same round.

    private boolean questionAnswered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_shake_quiz);

        // System bar spacing.

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.shakeQuizRoot),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        ViewCompat.requestApplyInsets(
                findViewById(R.id.shakeQuizRoot)
        );

        // Back button.

        btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {

            btnBack.setOnClickListener(v -> finish());
        }

        // Connect existing UI components.

        tvScore = findViewById(R.id.tvScore);

        tvFeedback = findViewById(R.id.tvFeedback);

        tvQuestion = findViewById(R.id.tvQuestion);

        tvHint = findViewById(R.id.tvHint);

        btnOptA = findViewById(R.id.btnOptA);

        btnOptB = findViewById(R.id.btnOptB);

        btnOptC = findViewById(R.id.btnOptC);

        // NEW: Get the currently selected child.

        resolveActiveProfile();

        // ORIGINAL SENSOR INITIALISATION

        sensorManager = (SensorManager)
                getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {

            accelerometer = sensorManager.getDefaultSensor(
                    Sensor.TYPE_ACCELEROMETER
            );
        }

        if (accelerometer == null) {

            tvHint.setText(
                    "Accelerometer not available. Tap an answer to continue."
            );
        }

        // ORIGINAL ANSWER LISTENERS

        btnOptA.setOnClickListener(v ->
                checkAnswer(btnOptA.getText().toString())
        );

        btnOptB.setOnClickListener(v ->
                checkAnswer(btnOptB.getText().toString())
        );

        btnOptC.setOnClickListener(v ->
                checkAnswer(btnOptC.getText().toString())
        );

        updateScoreText();

        loadRandomQuestion();
    }

    // NEW: RESOLVE ACTIVE CHILD PROFILE

    private void resolveActiveProfile() {

        SharedPreferences prefs =
                getSharedPreferences(
                        "little_explorer_prefs",
                        MODE_PRIVATE
                );

        activeParentId = prefs.getString(
                "active_parent_id",
                null
        );

        activeChildId = prefs.getString(
                "active_child_id",
                null
        );

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        // Parent using child mode on the same device.

        if (user != null && !user.isAnonymous()) {

            activeParentId = user.getUid();

            if (!isBlank(
                    ChildRepository.selectedChildId)) {

                activeChildId =
                        ChildRepository.selectedChildId;
            }
        }

        // Fallback to Intent extras.

        if (isBlank(activeParentId)) {

            activeParentId =
                    getIntent().getStringExtra(
                            "extra_parent_id"
                    );
        }

        if (isBlank(activeChildId)) {

            activeChildId =
                    getIntent().getStringExtra(
                            "extra_child_id"
                    );
        }
    }

    private boolean isBlank(String value) {

        return value == null
                || value.trim().isEmpty();
    }

    // ORIGINAL SENSOR LIFECYCLE

    @Override
    protected void onResume() {

        super.onResume();

        if (sensorManager != null
                && accelerometer != null) {

            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    @Override
    protected void onPause() {

        super.onPause();

        if (sensorManager != null) {

            sensorManager.unregisterListener(this);
        }
    }

    // ORIGINAL RANDOM QUESTION LOGIC

    private void loadRandomQuestion() {

        int nextIndex = random.nextInt(QUESTIONS.size());

        if (QUESTIONS.size() > 1
                && nextIndex == currentIndex) {

            nextIndex =
                    (currentIndex + 1) % QUESTIONS.size();
        }

        currentIndex = nextIndex;

        // NEW: Allow an answer for this new round.

        questionAnswered = false;

        String[] q = QUESTIONS.get(currentIndex);

        tvQuestion.setText(q[0]);

        btnOptA.setText(q[1]);

        btnOptB.setText(q[2]);

        btnOptC.setText(q[3]);

        // Restore original answer colours.

        resetOptionStyles();

        if (tvFeedback != null) {

            tvFeedback.setText(
                    "Tap an answer to play!"
            );

            tvFeedback.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.explorer_brown
                    )
            );
        }

        // Restore instructions.

        if (accelerometer != null) {

            tvHint.setText(
                    "Shake for a new question!"
            );

        } else {

            tvHint.setText(
                    "Accelerometer not available. Tap an answer to continue."
            );
        }

        setOptionsEnabled(true);
    }

    // ANSWER CHECKING AND SCORE LOGIC

    private void checkAnswer(String selected) {

        // NEW: Prevent duplicate rewards.

        if (questionAnswered) {

            return;
        }

        questionAnswered = true;

        String correct = QUESTIONS.get(currentIndex)[4];

        setOptionsEnabled(false);

        // Display correct and incorrect answer colours.

        highlightAnswers(selected, correct);

        if (selected.equals(correct)) {

            // ORIGINAL: Increase local quiz score.

            score += 5;

            updateScoreText();

            if (tvFeedback != null) {

                tvFeedback.setText(
                        "Awesome! +5 stars"
                );

                tvFeedback.setTextColor(
                        Color.parseColor("#1B5E20")
                );
            }

            Toast.makeText(
                    this,
                    "Correct! +5 pts (Total: " + score + ")",
                    Toast.LENGTH_SHORT
            ).show();

            // NEW: Add stars to Firebase overall progress.

            saveQuizReward();

        } else {

            if (tvFeedback != null) {

                tvFeedback.setText(
                        "Nice try! Answer: " + correct
                );

                tvFeedback.setTextColor(
                        Color.parseColor("#B71C1C")
                );
            }

            Toast.makeText(
                    this,
                    "Nice try! Answer: " + correct,
                    Toast.LENGTH_SHORT
            ).show();
        }

        tvHint.setText(
                "Shake the phone for the next question!"
        );
    }

    // NEW: SAVE QUIZ REWARD TO FIREBASE

    private void saveQuizReward() {

        if (isBlank(activeParentId)
                || isBlank(activeChildId)) {

            Toast.makeText(
                    this,
                    "Quiz points earned, but no child profile is selected.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        ChildRepository.recordQuizReward(
                        activeParentId,
                        activeChildId
                )

                .addOnSuccessListener(unused -> {

                    Log.d(
                            "ShakeQuiz",
                            "5 stars added to overall progress."
                    );

                    if (!isFinishing() && !isDestroyed()) {

                        Toast.makeText(
                                this,
                                "+5 stars added to My Rewards!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .addOnFailureListener(e -> {

                    Log.e(
                            "ShakeQuiz",
                            "Unable to save quiz reward",
                            e
                    );

                    if (!isFinishing() && !isDestroyed()) {

                        Toast.makeText(
                                this,
                                "Quiz score earned, but reward could not be saved.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // SCORE DISPLAY

    private void updateScoreText() {

        if (tvScore != null) {

            tvScore.setText(String.valueOf(score));
        }
    }

    // ORIGINAL ANSWER LOCKING

    private void setOptionsEnabled(boolean enabled) {

        btnOptA.setEnabled(enabled);

        btnOptB.setEnabled(enabled);

        btnOptC.setEnabled(enabled);
    }

    // RESET ORIGINAL OPTION COLOURS

    private void resetOptionStyles() {

        int brown = ContextCompat.getColor(
                this,
                R.color.explorer_brown
        );

        // Original blue option.

        applyOptionStyle(
                btnOptA,
                "#E3F2FD",
                "#64B5F6",
                brown,
                0
        );

        // Original green option.

        applyOptionStyle(
                btnOptB,
                "#E8F5E9",
                "#81C784",
                brown,
                0
        );

        // Original yellow option.

        applyOptionStyle(
                btnOptC,
                "#FFF8E1",
                "#FFD54F",
                brown,
                0
        );
    }

    // HIGHLIGHT ANSWERS

    private void highlightAnswers(
            String selected,
            String correct) {

        MaterialButton[] options = {
                btnOptA,
                btnOptB,
                btnOptC
        };

        for (MaterialButton button : options) {

            String answer =
                    button.getText().toString();

            if (answer.equals(correct)) {

                // Correct answer: green with check icon.

                applyOptionStyle(
                        button,
                        "#C8E6C9",
                        "#4CAF50",
                        Color.parseColor("#1B5E20"),
                        R.drawable.ic_quiz_correct
                );

            } else if (answer.equals(selected)) {

                // Incorrect selected answer: red with cross icon.

                applyOptionStyle(
                        button,
                        "#FFCDD2",
                        "#E57373",
                        Color.parseColor("#B71C1C"),
                        R.drawable.ic_quiz_incorrect
                );
            }
        }
    }

    // CONTROL BUTTON APPEARANCE

    private void applyOptionStyle(
            MaterialButton button,
            String backgroundColor,
            String borderColor,
            int textColor,
            int iconResource) {

        button.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.parseColor(backgroundColor)
                )
        );

        button.setStrokeColor(
                ColorStateList.valueOf(
                        Color.parseColor(borderColor)
                )
        );

        // Same text colour when enabled or disabled.

        button.setTextColor(
                ColorStateList.valueOf(textColor)
        );

        button.setAlpha(1.0f);

        if (iconResource != 0) {

            button.setIconResource(iconResource);

            button.setIconTint(
                    ColorStateList.valueOf(textColor)
            );

        } else {

            button.setIcon(null);
        }
    }

    // ORIGINAL ACCELEROMETER FUNCTIONALITY

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType()
                != Sensor.TYPE_ACCELEROMETER) {

            return;
        }

        float x = event.values[0];

        float y = event.values[1];

        float z = event.values[2];

        float prevAccel = currentAccel;

        currentAccel = (float) Math.sqrt(
                x * x + y * y + z * z
        );

        float delta = currentAccel - prevAccel;

        lastAccel = lastAccel * 0.9f + delta;

        long now = System.currentTimeMillis();

        if (Math.abs(lastAccel) > SHAKE_THRESHOLD
                && (now - lastShakeTime)
                > SHAKE_COOLDOWN_MS) {

            lastShakeTime = now;

            loadRandomQuestion();

            Toast.makeText(
                    this,
                    "New question!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public void onAccuracyChanged(
            Sensor sensor,
            int accuracy) {

        // Not needed for basic shake detection.
    }
}
