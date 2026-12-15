package com.example.little_explorer.parent;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.example.little_explorer.auth.LoginActivity;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Source;

import java.util.HashMap;
import java.util.Map;

public class ParentPinActivity extends AppCompatActivity {

    private EditText editTextPin;
    private Button buttonVerifyPin;

    private TextView textCancelPin;
    private TextView textForgotPin;
    private TextView textPinInstruction;

    private FirebaseUser user;
    private DocumentReference parentRef;

    private String savedHash;
    private String savedSalt;

    private boolean needsSetup = false;

    private static int failedAttempts = 0;
    private static long lockedUntil = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_pin);

        editTextPin =
                findViewById(R.id.editTextPin);

        buttonVerifyPin =
                findViewById(R.id.buttonVerifyPin);

        textCancelPin =
                findViewById(R.id.textCancelPin);

        textForgotPin =
                findViewById(R.id.textForgotPin);

        textPinInstruction =
                findViewById(R.id.textPinInstruction);

        user = FirebaseAuth.getInstance()
                .getCurrentUser();

        if (user == null || user.getEmail() == null) {

            returnToLogin();
            return;
        }

        parentRef = FirebaseFirestore.getInstance()
                .collection("parents")
                .document(user.getUid());

        buttonVerifyPin.setOnClickListener(v -> {

            if (needsSetup) {
                showPinSetupDialog();
            } else {
                verifyPin();
            }
        });

        textCancelPin.setOnClickListener(v ->
                finish());

        textForgotPin.setOnClickListener(v ->
                showPinSetupDialog());

        loadParentPin();
    }

    private void loadParentPin() {

        buttonVerifyPin.setEnabled(false);
        editTextPin.setEnabled(false);
        textForgotPin.setEnabled(false);

        buttonVerifyPin.setText("Loading...");

        parentRef.get(Source.SERVER)

                .addOnSuccessListener(this, document -> {

                    savedHash =
                            document.getString("pinHash");

                    savedSalt =
                            document.getString("pinSalt");

                    needsSetup =
                            savedHash == null ||
                                    savedSalt == null;

                    buttonVerifyPin.setEnabled(true);
                    textForgotPin.setEnabled(true);

                    if (needsSetup) {

                        textPinInstruction.setText(
                                "Create your parental PIN to continue.");

                        buttonVerifyPin.setText(
                                "Set Up Parental PIN");

                        editTextPin.setEnabled(false);

                    } else {

                        textPinInstruction.setText(
                                "Enter your 4-digit parental PIN.");

                        buttonVerifyPin.setText(
                                "Unlock Parent Area");

                        editTextPin.setEnabled(true);
                    }

                })

                .addOnFailureListener(this, e -> {

                    buttonVerifyPin.setText(
                            "Unable to load PIN");

                    Toast.makeText(this,
                            "Please check your internet connection and reopen Parent Area.",
                            Toast.LENGTH_LONG).show();
                });
    }

    private void verifyPin() {

        long remaining = lockedUntil
                - SystemClock.elapsedRealtime();

        if (remaining > 0) {

            Toast.makeText(this,
                    "Too many attempts. Try again in "
                            + ((remaining + 999) / 1000)
                            + " seconds.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        String pin = editTextPin.getText().toString();

        if (!pin.matches("[0-9]{4}")) {

            editTextPin.setError(
                    "Please enter a 4-digit PIN");

            editTextPin.requestFocus();
            return;
        }

        boolean correct;

        try {

            correct = PinSecurity.verifyPin(
                    pin, savedSalt, savedHash);

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to verify PIN. Please reset it.",
                    Toast.LENGTH_LONG).show();

            return;
        }

        if (correct) {

            failedAttempts = 0;
            lockedUntil = 0;

            openDashboard();

        } else {

            failedAttempts++;

            editTextPin.setText("");
            editTextPin.setError("Incorrect PIN");
            editTextPin.requestFocus();

            if (failedAttempts >= 5) {

                lockedUntil =
                        SystemClock.elapsedRealtime()
                                + 30000;

                failedAttempts = 0;

                Toast.makeText(this,
                        "Too many attempts. Wait 30 seconds.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showPinSetupDialog() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                24 * getResources()
                        .getDisplayMetrics().density);

        layout.setPadding(
                padding, padding, padding, 0);

        EditText passwordInput = new EditText(this);

        passwordInput.setHint("Account password");

        passwordInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD);

        passwordInput.setSaveEnabled(false);

        EditText pinInput = new EditText(this);

        pinInput.setHint("New 4-digit PIN");

        pinInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        pinInput.setFilters(
                new android.text.InputFilter[]{
                        new android.text.InputFilter
                                .LengthFilter(4)
                });

        pinInput.setSaveEnabled(false);

        layout.addView(passwordInput);
        layout.addView(pinInput);

        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle("Set Parental PIN")

                        .setMessage(
                                "Confirm your account password and create a new PIN.")

                        .setView(layout)

                        .setPositiveButton("Save PIN", null)

                        .setNegativeButton("Cancel", null)

                        .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String password =
                            passwordInput.getText()
                                    .toString();

                    String pin =
                            pinInput.getText().toString();

                    if (password.isEmpty()) {

                        passwordInput.setError(
                                "Enter your account password");

                        return;
                    }

                    if (!pin.matches("[0-9]{4}")) {

                        pinInput.setError(
                                "Enter a 4-digit PIN");

                        return;
                    }

                    dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE)
                            .setEnabled(false);

                    dialog.setCancelable(false);

                    dialog.getButton(
                                    AlertDialog.BUTTON_NEGATIVE)
                            .setEnabled(false);

                    AuthCredential credential =
                            EmailAuthProvider.getCredential(
                                    user.getEmail(),
                                    password);

                    user.reauthenticate(credential)

                            .addOnSuccessListener(
                                    this, unused -> {

                                        saveNewPin(
                                                pin, dialog);
                                    })

                            .addOnFailureListener(
                                    this, e -> {

                                        passwordInput.setError(
                                                "Verification failed");

                                        enableDialog(dialog);
                                    });
                });
    }

    private void saveNewPin(
            String pin, AlertDialog dialog) {

        String salt = PinSecurity.generateSalt();
        String hash;

        try {

            hash = PinSecurity.hashPin(pin, salt);

        } catch (Exception e) {

            enableDialog(dialog);

            Toast.makeText(this,
                    "Unable to secure PIN",
                    Toast.LENGTH_LONG).show();

            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put("parentId", user.getUid());
        data.put("email", user.getEmail());
        data.put("role", "parent");
        data.put("pinSalt", salt);
        data.put("pinHash", hash);

        parentRef.set(data, SetOptions.merge())

                .addOnSuccessListener(this, unused -> {

                    savedHash = hash;
                    savedSalt = salt;
                    needsSetup = false;

                    failedAttempts = 0;
                    lockedUntil = 0;

                    dialog.dismiss();

                    Toast.makeText(this,
                            "Parental PIN saved successfully",
                            Toast.LENGTH_SHORT).show();

                    openDashboard();
                })

                .addOnFailureListener(this, e -> {

                    enableDialog(dialog);

                    Toast.makeText(this,
                            "Unable to save PIN",
                            Toast.LENGTH_LONG).show();
                });
    }

    private void enableDialog(AlertDialog dialog) {

        dialog.setCancelable(true);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setEnabled(true);

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setEnabled(true);
    }

    private void openDashboard() {

        FirebaseUser currentUser =
                FirebaseAuth.getInstance()
                        .getCurrentUser();

        if (currentUser == null ||
                !currentUser.getUid().equals(user.getUid())) {

            returnToLogin();
            return;
        }

        editTextPin.setText("");

        ChildRepository.parentEmail = user.getEmail();

        Intent intent = new Intent(
                this, ParentDashboardActivity.class);

        intent.putExtra(
                "parentEmail", user.getEmail());

        startActivity(intent);
        finish();
    }

    private void returnToLogin() {

        ChildRepository.clear();

        Intent intent = new Intent(
                this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
