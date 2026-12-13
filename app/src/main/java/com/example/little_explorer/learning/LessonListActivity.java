
package com.example.little_explorer.learning;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.little_explorer.R;

import java.util.List;

public class LessonListActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "extra_category";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lesson_list);

        String category = getIntent().getStringExtra(EXTRA_CATEGORY);

        if (category == null) {
            category = LessonItem.ALPHABET;
        }

        TextView title = findViewById(R.id.textListTitle);
        title.setText(getCategoryTitle(category));

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        // Use two columns for longer labels.
        int columns = LessonItem.ANIMAL.equals(category)
                || LessonItem.SHAPE.equals(category)
                ? 2 : 3;

        RecyclerView recycler = findViewById(R.id.recyclerLessons);
        recycler.setLayoutManager(new GridLayoutManager(this, columns));

        List<LessonItem> items =
                new LessonRepository().getByCategory(category);

        recycler.setAdapter(new LessonAdapter(items, this::openDetail));
    }

    private String getCategoryTitle(String category) {

        switch (category) {
            case LessonItem.ALPHABET:
                return "Alphabets";

            case LessonItem.NUMBER:
                return "Numbers";

            case LessonItem.ANIMAL:
                return "Animals";

            case LessonItem.COLOUR:
                return "Colours";

            case LessonItem.SHAPE:
                return "Shapes";

            default:
                return "Learning Lessons";
        }
    }

    private void openDetail(LessonItem item) {
        Intent intent = new Intent(this, LessonDetailActivity.class);
        intent.putExtra(LessonDetailActivity.EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }
}
