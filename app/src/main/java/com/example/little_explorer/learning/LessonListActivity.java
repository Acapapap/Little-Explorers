package com.example.little_explorer.learning;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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

        // Maintain original padding and system bar spacing.

        View root = findViewById(R.id.lessonListRoot);

        int paddingLeft = root.getPaddingLeft();
        int paddingTop = root.getPaddingTop();
        int paddingRight = root.getPaddingRight();
        int paddingBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    v.setPadding(
                            paddingLeft + systemBars.left,
                            paddingTop + systemBars.top,
                            paddingRight + systemBars.right,
                            paddingBottom + systemBars.bottom
                    );

                    return insets;
                }
        );

        ViewCompat.requestApplyInsets(root);

        // Get selected learning category.

        String category = getIntent().getStringExtra(
                EXTRA_CATEGORY
        );

        if (category == null) {

            category = LessonItem.ALPHABET;
        }

        // Display category title.

        TextView title = findViewById(R.id.textListTitle);

        title.setText(getCategoryTitle(category));

        // Back button.

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());

        // Display lessons in three columns.

        int columns = 3;

        RecyclerView recycler = findViewById(
                R.id.recyclerLessons
        );

        recycler.setLayoutManager(
                new GridLayoutManager(this, columns)
        );

        // Retrieve existing lessons.

        List<LessonItem> items =
                new LessonRepository().getByCategory(category);

        // Connect adapter.

        recycler.setAdapter(
                new LessonAdapter(items, this::openDetail)
        );
    }

    private String getCategoryTitle(String category) {

        switch (category) {

            case LessonItem.ALPHABET:

                return "Alphabet";

            case LessonItem.NUMBER:

                return "Numbers";

            default:

                return "Learning Lessons";
        }
    }

    private void openDetail(LessonItem item) {

        Intent intent = new Intent(
                this,
                LessonDetailActivity.class
        );

        intent.putExtra(
                LessonDetailActivity.EXTRA_ITEM_ID,
                item.getId()
        );

        startActivity(intent);
    }
}