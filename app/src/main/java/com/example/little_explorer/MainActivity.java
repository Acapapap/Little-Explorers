package com.example.little_explorer;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.learning.LearningHubActivity;
import com.example.little_explorer.learning.QRScannerActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Open Learning Hub
        findViewById(R.id.buttonLearning).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    LearningHubActivity.class);
            startActivity(intent);
        });

        // Open QR Scanner
        findViewById(R.id.buttonQRScanner).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    QRScannerActivity.class);
            startActivity(intent);
        });
    }
}