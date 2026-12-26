package com.example.little_explorer.games;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ShakeQuizActivity extends AppCompatActivity implements SensorEventListener {

    private static final float SHAKE_THRESHOLD = 12.0f;
    private static final long SHAKE_COOLDOWN_MS = 900L;

    private static final List<String[]> QUESTIONS = Arrays.asList(
            new String[]{"Which planet is known as the Red Planet?", "Mars", "Venus", "Jupiter", "Mars"},
            new String[]{"How many legs does a spider have?", "6", "8", "10", "8"},
            new String[]{"What color do you get by mixing blue and yellow?", "Green", "Purple", "Orange", "Green"},
            new String[]{"Which animal says 'meow'?", "Dog", "Cat", "Cow", "Cat"}
    );

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private long lastShakeTime = 0L;
    private float lastAccel = SensorManager.GRAVITY_EARTH;
    private float currentAccel = SensorManager.GRAVITY_EARTH;

    private TextView tvQuestion;
    private TextView tvHint;
    private TextView tvScore;
    private TextView tvFeedback;
    private MaterialButton btnBack;
    private Button btnOptA;
    private Button btnOptB;
    private Button btnOptC;

    private int currentIndex = 0;
    private int score = 0;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shake_quiz);

        btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        tvScore = findViewById(R.id.tvScore);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvHint = findViewById(R.id.tvHint);
        btnOptA = findViewById(R.id.btnOptA);
        btnOptB = findViewById(R.id.btnOptB);
        btnOptC = findViewById(R.id.btnOptC);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        if (accelerometer == null) {
            tvHint.setText("Accelerometer not available. Tap an answer to continue.");
        }

        btnOptA.setOnClickListener(v -> checkAnswer(btnOptA.getText().toString()));
        btnOptB.setOnClickListener(v -> checkAnswer(btnOptB.getText().toString()));
        btnOptC.setOnClickListener(v -> checkAnswer(btnOptC.getText().toString()));

        updateScoreText();
        loadRandomQuestion();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    private void loadRandomQuestion() {
        int nextIndex = random.nextInt(QUESTIONS.size());
        if (QUESTIONS.size() > 1 && nextIndex == currentIndex) {
            nextIndex = (currentIndex + 1) % QUESTIONS.size();
        }
        currentIndex = nextIndex;

        String[] q = QUESTIONS.get(currentIndex);
        tvQuestion.setText(q[0]);
        btnOptA.setText(q[1]);
        btnOptB.setText(q[2]);
        btnOptC.setText(q[3]);
        if (tvFeedback != null) {
            tvFeedback.setText("Tap an answer to play!");
        }
        setOptionsEnabled(true);
    }

    private void checkAnswer(String selected) {
        String correct = QUESTIONS.get(currentIndex)[4];
        setOptionsEnabled(false);

        if (selected.equals(correct)) {
            score += 5;
            updateScoreText();
            if (tvFeedback != null) {
                tvFeedback.setText("Awesome! +5 stars");
            }
            Toast.makeText(this, "Correct! +5 pts (Total: " + score + ")", Toast.LENGTH_SHORT).show();
        } else {
            if (tvFeedback != null) {
                tvFeedback.setText("Nice try! Answer: " + correct);
            }
            Toast.makeText(this, "Nice try! Answer: " + correct, Toast.LENGTH_SHORT).show();
        }
        tvHint.setText("Shake the phone for the next question!");
    }

    private void updateScoreText() {
        if (tvScore != null) {
            tvScore.setText("⭐ " + score);
        }
    }

    private void setOptionsEnabled(boolean enabled) {
        btnOptA.setEnabled(enabled);
        btnOptB.setEnabled(enabled);
        btnOptC.setEnabled(enabled);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float prevAccel = currentAccel;
        currentAccel = (float) Math.sqrt(x * x + y * y + z * z);
        float delta = currentAccel - prevAccel;
        lastAccel = lastAccel * 0.9f + delta;

        long now = System.currentTimeMillis();
        if (Math.abs(lastAccel) > SHAKE_THRESHOLD && (now - lastShakeTime) > SHAKE_COOLDOWN_MS) {
            lastShakeTime = now;
            loadRandomQuestion();
            Toast.makeText(this, "New question!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for basic shake detection.
    }
}