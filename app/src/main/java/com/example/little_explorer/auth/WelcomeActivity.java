package com.example.little_explorer.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.little_explorer.R;

public class WelcomeActivity extends AppCompatActivity {

    Button buttonWelcomeLogin;
    Button buttonWelcomeRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        buttonWelcomeLogin =
                findViewById(R.id.buttonWelcomeLogin);

        buttonWelcomeRegister =
                findViewById(R.id.buttonWelcomeRegister);

        buttonWelcomeLogin.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    LoginActivity.class);

            startActivity(intent);
        });

        buttonWelcomeRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    RegisterActivity.class);

            startActivity(intent);
        });
    }
}