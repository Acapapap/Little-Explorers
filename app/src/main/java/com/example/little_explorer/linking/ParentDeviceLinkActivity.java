
package com.example.little_explorer.linking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

public class ParentDeviceLinkActivity extends AppCompatActivity {

    private TextView textGeneratedCode;
    private TextView textCodeStatus;
    private Button buttonGenerateCode;

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    private final SecureRandom random = new SecureRandom();

    private static final String CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_device_link);

        textGeneratedCode = findViewById(R.id.textGeneratedCode);
        textCodeStatus = findViewById(R.id.textCodeStatus);
        buttonGenerateCode = findViewById(R.id.buttonGenerateCode);

        String childId = getIntent().getStringExtra("childId");

        buttonGenerateCode.setOnClickListener(v -> {

            FirebaseUser user =
                    FirebaseAuth.getInstance().getCurrentUser();

            if (user == null || user.isAnonymous()) {
                textCodeStatus.setText("Parent login required.");
                return;
            }

            if (childId == null || childId.trim().isEmpty()) {
                textCodeStatus.setText("No child profile selected.");
                return;
            }

            buttonGenerateCode.setEnabled(false);
            textCodeStatus.setText("Generating invitation...");

            String code = generateSecureCode();

            Map<String, Object> invitation = new HashMap<>();
            invitation.put("parentId", user.getUid());
            invitation.put("childId", childId);
            invitation.put("status", "pending");
            invitation.put("createdAt",
                    com.google.firebase.firestore.FieldValue.serverTimestamp());
            invitation.put("expiresAt",
                    new java.util.Date(System.currentTimeMillis()
                            + 5 * 60 * 1000L));

            db.collection("device_invitations")
                    .document(code)
                    .set(invitation)
                    .addOnSuccessListener(unused -> {
                        textGeneratedCode.setText(code);
                        textCodeStatus.setText(
                                "Share this code with your child's device. " +
                                        "It expires in approximately 5 minutes."
                        );
                        buttonGenerateCode.setEnabled(true);
                    })
                    .addOnFailureListener(e -> {
                        textCodeStatus.setText(
                                "Unable to create code: " + e.getMessage()
                        );
                        buttonGenerateCode.setEnabled(true);
                    });
        });
    }

    private String generateSecureCode() {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < 20; i++) {
            builder.append(
                    CHARACTERS.charAt(
                            random.nextInt(CHARACTERS.length())
                    )
            );
        }

        return builder.toString();
    }
}
