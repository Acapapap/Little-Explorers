
package com.example.little_explorer.linking;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ChildDeviceLinkActivity extends AppCompatActivity {

    private EditText editLinkCode;
    private Button buttonLinkDevice;
    private TextView textLinkStatus;

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_device_link);

        editLinkCode = findViewById(R.id.editLinkCode);
        buttonLinkDevice = findViewById(R.id.buttonLinkDevice);
        textLinkStatus = findViewById(R.id.textLinkStatus);

        buttonLinkDevice.setOnClickListener(v -> connectDevice());
    }

    private void connectDevice() {

        String code = editLinkCode.getText()
                .toString()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!code.matches("[A-HJ-NP-Z2-9]{20}")) {
            editLinkCode.setError("Enter a valid 20-character code");
            return;
        }

        buttonLinkDevice.setEnabled(false);
        textLinkStatus.setText("Connecting your device...");

        FirebaseUser user = auth.getCurrentUser();

        if (user != null && user.isAnonymous()) {
            redeemCode(code, user.getUid());
        } else if (user != null) {
            showError(
                    "A parent account is signed in. " +
                            "Please use a separate child device."
            );
        } else {
            auth.signInAnonymously()
                    .addOnSuccessListener(result -> {
                        FirebaseUser child = result.getUser();

                        if (child != null) {
                            redeemCode(code, child.getUid());
                        } else {
                            showError("Unable to create child session.");
                        }
                    })
                    .addOnFailureListener(e ->
                            showError("Sign-in failed: " + e.getMessage())
                    );
        }
    }

    private void redeemCode(String code, String childUid) {

        DocumentReference invitationRef = db
                .collection("device_invitations")
                .document(code);

        db.runTransaction(transaction -> {

            com.google.firebase.firestore.DocumentSnapshot snapshot =
                    transaction.get(invitationRef);

            if (!snapshot.exists()) {
                throw new IllegalStateException("Invalid linking code.");
            }

            String status = snapshot.getString("status");
            Date expiresAt = snapshot.getDate("expiresAt");

            if (!"pending".equals(status)) {
                throw new IllegalStateException(
                        "This code has already been used."
                );
            }

            if (expiresAt == null ||
                    !expiresAt.after(new Date())) {
                throw new IllegalStateException(
                        "This code has expired."
                );
            }

            String parentId = snapshot.getString("parentId");
            String childId = snapshot.getString("childId");

            if (parentId == null || childId == null) {
                throw new IllegalStateException(
                        "Invalid invitation details."
                );
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "claimed");
            updates.put("childUid", childUid);
            updates.put("claimedAt", FieldValue.serverTimestamp());

            transaction.update(invitationRef, updates);

            return new String[]{parentId, childId};

        }).addOnSuccessListener(result -> {

            getSharedPreferences(
                    "little_explorer_prefs", MODE_PRIVATE
            ).edit()
                    .putString("active_parent_id", result[0])
                    .putString("active_child_id", result[1])
                    .putString("device_invitation_code", code)
                    .putString("linked_child_uid", childUid)
                    .apply();

            textLinkStatus.setText(
                    "Device linked successfully! " +
                            "Your adventure is almost ready."
            );

            buttonLinkDevice.setEnabled(false);

            // Learning Hub navigation will be connected
            // after child data permissions are implemented.

        }).addOnFailureListener(e ->
                showError("Linking failed: " + e.getMessage())
        );
    }

    private void showError(String message) {
        textLinkStatus.setText(message);
        buttonLinkDevice.setEnabled(true);
    }
}
