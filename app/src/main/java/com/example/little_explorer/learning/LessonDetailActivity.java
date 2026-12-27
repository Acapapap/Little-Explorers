package com.example.little_explorer.learning;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.widget.Toast;
import android.media.MediaPlayer;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.little_explorer.R;
import com.example.little_explorer.parent.ChildRepository;

import com.google.android.material.card.MaterialCardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class LessonDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private List<LessonItem> items;
    private int index;

    private MaterialCardView cardBig;
    private TextView textBigLabel;
    private TextView textWord;
    private TextView textProgress;

    private AppCompatButton buttonPrev;
    private AppCompatButton buttonNext;

    private MediaPlayer mediaPlayer;

    // Learning progress

    private String parentId;
    private String childId;

    private final Set<String> recordedLessons =
            new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_lesson_detail);

        // Handle status and navigation bar spacing.

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.lessonDetailRoot),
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
                findViewById(R.id.lessonDetailRoot)
        );

        // Get active child profile.

        initialiseLearningProfile();

        LessonRepository repo = new LessonRepository();

        String id = getIntent().getStringExtra(
                EXTRA_ITEM_ID
        );

        LessonItem item =
                (id == null) ? null : repo.getById(id);

        if (item == null) {

            Toast.makeText(
                    this,
                    R.string.lesson_not_found,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        items = repo.getByCategory(item.getCategory());

        index = -1;

        for (int i = 0; i < items.size(); i++) {

            if (items.get(i).getId().equals(item.getId())) {

                index = i;
                break;
            }
        }

        if (index == -1) {

            Toast.makeText(
                    this,
                    "Lesson not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Connect UI components.

        cardBig = findViewById(R.id.cardBig);

        textBigLabel = findViewById(R.id.textBigLabel);

        textWord = findViewById(R.id.textWord);

        textProgress = findViewById(R.id.textProgress);

        buttonPrev = findViewById(R.id.buttonPrev);

        buttonNext = findViewById(R.id.buttonNext);

        // Tap learning card to play letter sound.

        cardBig.setOnClickListener(v -> {

            if (LessonItem.ALPHABET.equals(
                    items.get(index).getCategory())) {

                playLetterSound();
            }
        });

        // Back button.

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        // Play pronunciation.

        findViewById(R.id.buttonPlay)
                .setOnClickListener(v -> playPhraseSound());

        // Previous lesson.

        buttonPrev.setOnClickListener(v -> {

            if (index > 0) {

                index--;
                showCurrentItem();
            }
        });

        // Next lesson.

        buttonNext.setOnClickListener(v -> {

            if (index < items.size() - 1) {

                index++;
                showCurrentItem();
            }
        });

        showCurrentItem();
    }

    // IDENTIFY ACTIVE CHILD

    private void initialiseLearningProfile() {

        SharedPreferences prefs =
                getSharedPreferences(
                        "little_explorer_prefs",
                        MODE_PRIVATE
                );

        parentId = prefs.getString(
                "active_parent_id", ""
        );

        childId = prefs.getString(
                "active_child_id", ""
        );

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        // Parent playing on the same device.

        if (user != null
                && !user.isAnonymous()
                && ChildRepository.selectedChildId != null
                && !ChildRepository.selectedChildId.isEmpty()) {

            parentId = user.getUid();

            childId = ChildRepository.selectedChildId;
        }

        if (childId == null || childId.isEmpty()) {

            childId = getIntent().getStringExtra("childId");
        }

        if ((parentId == null || parentId.isEmpty())
                && user != null
                && !user.isAnonymous()) {

            parentId = user.getUid();
        }
    }

    // SAVE LEARNING PROGRESS

    private void saveLearningProgress(LessonItem item) {

        if (parentId == null || parentId.isEmpty()
                || childId == null || childId.isEmpty()) {

            Log.w(
                    "LearningProgress",
                    "No active child profile"
            );

            return;
        }

        String lessonId = item.getId();

        // Avoid repeated requests in the same activity.

        if (!recordedLessons.add(lessonId)) {

            return;
        }

        ChildRepository.recordLearningProgress(
                        parentId,
                        childId,
                        lessonId
                )

                .addOnSuccessListener(this, rewarded -> {

                    if (Boolean.TRUE.equals(rewarded)) {

                        Toast.makeText(
                                this,
                                "Great job! +1 Star ⭐",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .addOnFailureListener(this, e -> {

                    recordedLessons.remove(lessonId);

                    Log.e(
                            "LearningProgress",
                            "Unable to save progress",
                            e
                    );

                    Toast.makeText(
                            this,
                            "Progress could not be saved",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    // PLAY LETTER AUDIO

    private void playLetterSound() {

        LessonItem item = items.get(index);

        int audioResource = 0;

        switch (item.getId()) {

            case "alphabet_a":
                audioResource = R.raw.letter_a;
                break;

            case "alphabet_b":
                audioResource = R.raw.letter_b;
                break;

            case "alphabet_c":
                audioResource = R.raw.letter_c;
                break;
        }

        playAudioFile(audioResource);
    }

    // PLAY PHRASE AUDIO

    private void playPhraseSound() {

        LessonItem item = items.get(index);

        int audioResource = 0;

        switch (item.getId()) {

            case "alphabet_a":
                audioResource = R.raw.phrase_a;
                break;

            case "alphabet_b":
                audioResource = R.raw.phrase_b;
                break;

            case "alphabet_c":
                audioResource = R.raw.phrase_c;
                break;
        }

        if (audioResource == 0) {

            Toast.makeText(
                    this,
                    "Phrase audio not available yet",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        playAudioFile(audioResource);
    }

    // AUDIO PLAYER

    private void playAudioFile(int audioResource) {

        releasePlayer();

        if (audioResource == 0) {

            return;
        }

        mediaPlayer = MediaPlayer.create(
                this,
                audioResource
        );

        if (mediaPlayer != null) {

            mediaPlayer.setOnCompletionListener(
                    mp -> releasePlayer()
            );

            mediaPlayer.start();

        } else {

            Toast.makeText(
                    this,
                    "Unable to play audio",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void releasePlayer() {

        if (mediaPlayer != null) {

            if (mediaPlayer.isPlaying()) {

                mediaPlayer.stop();
            }

            mediaPlayer.release();

            mediaPlayer = null;
        }
    }

    @Override
    protected void onStop() {

        super.onStop();

        releasePlayer();
    }

    // DISPLAY CURRENT LESSON

    private void showCurrentItem() {

        releasePlayer();

        LessonItem item = items.get(index);

        textBigLabel.setText(item.getLabel());

        textWord.setText(item.getWord());

        // White text with original category colour.

        textBigLabel.setTextColor(
                android.graphics.Color.WHITE
        );

        if (LessonItem.ALPHABET.equals(item.getCategory())) {

            textBigLabel.setTextSize(120);

            textBigLabel.setBackgroundResource(
                    R.drawable.explorer_lesson_alphabet
            );

        } else {

            textBigLabel.setTextSize(90);

            textBigLabel.setBackgroundResource(
                    R.drawable.explorer_lesson_number
            );
        }

        // Maintain spacing above raised card shadow.

        int bottomPadding = Math.round(
                6 * getResources().getDisplayMetrics().density
        );

        textBigLabel.setPadding(
                0,
                0,
                0,
                bottomPadding
        );

        // Update progress indicator.

        textProgress.setText(
                (index + 1) + " / " + items.size()
        );

        // Previous and Next button availability.

        boolean hasPrevious = index > 0;

        boolean hasNext = index < items.size() - 1;

        buttonPrev.setEnabled(hasPrevious);

        buttonNext.setEnabled(hasNext);

        // Visually distinguish disabled buttons.

        buttonPrev.setAlpha(
                hasPrevious ? 1.0f : 0.45f
        );

        buttonNext.setAlpha(
                hasNext ? 1.0f : 0.45f
        );

        // Card animation.

        cardBig.animate().cancel();

        cardBig.setScaleX(0.8f);

        cardBig.setScaleY(0.8f);

        cardBig.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(200)
                .start();

        // Automatically play existing alphabet audio.

        if (LessonItem.ALPHABET.equals(item.getCategory())) {

            playLetterSound();
        }

        // Record explored learning item.

        saveLearningProgress(item);
    }
}
