package com.example.little_explorer.learning;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class QRScannerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        startQRScanner();
    }

    private void startQRScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);

        integrator.setPrompt("Scan your learning flashcard");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setCaptureActivity(
                com.journeyapps.barcodescanner.CaptureActivity.class
        );

        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(
                requestCode, resultCode, data
        );

        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            openLesson(result.getContents());
        }
    }

    private void openLesson(String lessonId) {
        LessonRepository repository = new LessonRepository();
        LessonItem item = repository.getById(lessonId);

        if (item == null) {
            Toast.makeText(this,
                    "Invalid flashcard QR code",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Intent intent = new Intent(this, LessonDetailActivity.class);
        intent.putExtra(LessonDetailActivity.EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
        finish();
    }
}