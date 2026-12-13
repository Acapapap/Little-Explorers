package com.example.little_explorer.learning;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.little_explorer.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import android.media.MediaPlayer;

import java.util.List;

public class LessonDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private List<LessonItem> items;
    private int index;

    private MaterialCardView cardBig;
    private TextView textBigLabel;
    private TextView textWord;
    private TextView textProgress;
    private MaterialButton buttonPrev;
    private MaterialButton buttonNext;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lesson_detail);

        LessonRepository repo = new LessonRepository();

        String id = getIntent().getStringExtra(EXTRA_ITEM_ID);
        LessonItem item = (id == null) ? null : repo.getById(id);

        if (item == null) {
            Toast.makeText(this,
                    R.string.lesson_not_found,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        items = repo.getByCategory(item.getCategory());
        index = items.indexOf(item);

        cardBig = findViewById(R.id.cardBig);
        cardBig.setOnClickListener(v -> {
            if (LessonItem.ALPHABET.equals((items.get(index).getCategory()))) {
                playLetterSound();
            }
        });
        textBigLabel = findViewById(R.id.textBigLabel);
        textWord = findViewById(R.id.textWord);
        textProgress = findViewById(R.id.textProgress);
        buttonPrev = findViewById(R.id.buttonPrev);
        buttonNext = findViewById(R.id.buttonNext);

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        // Audio will be implemented in the next development stage.
        findViewById(R.id.buttonPlay).setOnClickListener(v ->
                playPhraseSound());

        buttonPrev.setOnClickListener(v -> {
            if (index > 0) {
                index--;
                showCurrentItem();
            }
        });

        buttonNext.setOnClickListener(v -> {
            if (index < items.size() - 1) {
                index++;
                showCurrentItem();
            }
        });

        showCurrentItem();
    }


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
        }

        playAudioFile(audioResource);
    }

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
            Toast.makeText(this, "Phrase audio not available yet",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        playAudioFile(audioResource);
    }

    private void playAudioFile(int audioResource) {
        releasePlayer();

        if (audioResource == 0) {
            return;
        }

        mediaPlayer = MediaPlayer.create(this, audioResource);

        if (mediaPlayer != null) {
            mediaPlayer.setOnCompletionListener(mp -> releasePlayer());
            mediaPlayer.start();
        } else {
            Toast.makeText(this, "Unable to play audio",
                    Toast.LENGTH_SHORT).show();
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

    private void showCurrentItem() {
        LessonItem item = items.get(index);

        textBigLabel.setText(item.getLabel());
        textWord.setText(item.getWord());

        // Use a smaller font for long lesson names.
        if (LessonItem.ANIMAL.equals(item.getCategory())
                || LessonItem.SHAPE.equals(item.getCategory())) {
            textBigLabel.setTextSize(44);
        } else {
            textBigLabel.setTextSize(120);
        }

        // Set the background colour based on the category.
        cardBig.setCardBackgroundColor(
                ContextCompat.getColor(this, getCategoryColor(item.getCategory()))
        );

        textProgress.setText((index + 1) + " / " + items.size());

        buttonPrev.setEnabled(index > 0);
        buttonNext.setEnabled(index < items.size() - 1);

        // Simple animation when changing lessons.
        cardBig.setScaleX(0.8f);
        cardBig.setScaleY(0.8f);
        cardBig.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(200)
                .start();
        playLetterSound();
    }

    private int getCategoryColor(String category) {

        if (LessonItem.NUMBER.equals(category)) {
            return R.color.number_color;
        } else if (LessonItem.ANIMAL.equals(category)) {
            return R.color.animal_color;
        } else if (LessonItem.COLOUR.equals(category)) {
            return R.color.colour_color;
        } else if (LessonItem.SHAPE.equals(category)) {
            return R.color.shape_color;
        } else {
            return R.color.alphabet_color;
        }
    }
}
