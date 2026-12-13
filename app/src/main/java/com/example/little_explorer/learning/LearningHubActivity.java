
package com.example.little_explorer.learning;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;

public class LearningHubActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_learning_hub);

        findViewById(R.id.cardAlphabet).setOnClickListener(
                v -> openCategory(LessonItem.ALPHABET));

        findViewById(R.id.cardNumbers).setOnClickListener(
                v -> openCategory(LessonItem.NUMBER));

        findViewById(R.id.cardAnimals).setOnClickListener(
                v -> openCategory(LessonItem.ANIMAL));

        findViewById(R.id.cardColours).setOnClickListener(
                v -> openCategory(LessonItem.COLOUR));

        findViewById(R.id.cardShapes).setOnClickListener(
                v -> openCategory(LessonItem.SHAPE));
    }

    private void openCategory(String category) {
        Intent intent = new Intent(this, LessonListActivity.class);
        intent.putExtra(LessonListActivity.EXTRA_CATEGORY, category);
        startActivity(intent);
    }
}
