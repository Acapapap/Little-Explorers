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

        // Alphabet button
        findViewById(R.id.cardAlphabet).setOnClickListener(v ->
                openCategory(LessonItem.ALPHABET));

        // Numbers button
        findViewById(R.id.cardNumbers).setOnClickListener(v ->
                openCategory(LessonItem.NUMBER));
    }

    private void openCategory(String category) {
        Intent intent = new Intent(this, LessonListActivity.class);
        intent.putExtra(LessonListActivity.EXTRA_CATEGORY, category);
        startActivity(intent);
    }

}