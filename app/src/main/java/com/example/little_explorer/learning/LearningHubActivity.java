package com.example.little_explorer.learning;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.little_explorer.R;
import com.example.little_explorer.games.ScavengerActivity;
import com.example.little_explorer.games.ShakeQuizActivity;

public class LearningHubActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_learning_hub);

        // Prevent overlap with system bars.

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.learningHubRoot),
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

        // Back button.

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        // NEW: My Rewards.

        findViewById(R.id.cardRewards)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            this,
                            RewardsActivity.class
                    );

                    intent.putExtra(
                            "extra_child_id",
                            getIntent().getStringExtra(
                                    "extra_child_id"
                            )
                    );

                    intent.putExtra(
                            "extra_parent_id",
                            getIntent().getStringExtra(
                                    "extra_parent_id"
                            )
                    );

                    startActivity(intent);
                });

        // Alphabet.

        findViewById(R.id.cardAlphabet)
                .setOnClickListener(v ->
                        openCategory(LessonItem.ALPHABET)
                );

        // Numbers.

        findViewById(R.id.cardNumbers)
                .setOnClickListener(v ->
                        openCategory(LessonItem.NUMBER)
                );

        // QR Flashcards.

        findViewById(R.id.cardQRScanner)
                .setOnClickListener(v ->
                        startActivity(
                                new Intent(
                                        this,
                                        QRScannerActivity.class
                                )
                        )
                );

        // Scavenger Hunt.

        View cardScavenger =
                findViewById(R.id.cardScavengerTest);

        if (cardScavenger != null) {

            cardScavenger.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    this,
                                    ScavengerActivity.class
                            )
                    )
            );
        }

        // Shake Quiz.

        View cardShakeQuiz =
                findViewById(R.id.cardShakeQuiz);

        if (cardShakeQuiz != null) {

            cardShakeQuiz.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    this,
                                    ShakeQuizActivity.class
                            )
                    )
            );
        }
    }

    private void openCategory(String category) {

        Intent intent = new Intent(
                this,
                LessonListActivity.class
        );

        intent.putExtra(
                LessonListActivity.EXTRA_CATEGORY,
                category
        );

        startActivity(intent);
    }
}
