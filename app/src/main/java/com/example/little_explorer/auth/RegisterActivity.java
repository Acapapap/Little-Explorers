package com.example.little_explorer.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.example.little_explorer.parent.PinSecurity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private EditText editTextParentPin;

    private Button buttonRegister;
    private TextView textLogin;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        editTextName =
                findViewById(R.id.editTextName);

        editTextEmail =
                findViewById(R.id.editTextEmail);

        editTextPassword =
                findViewById(R.id.editTextPassword);

        editTextConfirmPassword =
                findViewById(R.id.editTextConfirmPassword);

        editTextParentPin =
                findViewById(R.id.editTextParentPin);

        buttonRegister =
                findViewById(R.id.buttonRegister);

        textLogin =
                findViewById(R.id.textLogin);

        buttonRegister.setOnClickListener(v ->
                registerParent());

        textLogin.setOnClickListener(v ->
                finish());
    }

    private void registerParent() {

        String name = editTextName.getText()
                .toString().trim();

        String email = editTextEmail.getText()
                .toString().trim();

        String password = editTextPassword.getText()
                .toString();

        String confirmPassword =
                editTextConfirmPassword.getText()
                        .toString();

        String pin = editTextParentPin.getText()
                .toString();

        if (name.isEmpty()) {

            editTextName.setError(
                    "Please enter your name");

            editTextName.requestFocus();
            return;
        }

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS
                        .matcher(email).matches()) {

            editTextEmail.setError(
                    "Please enter a valid email");

            editTextEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {

            editTextPassword.setError(
                    "Password must be at least 6 characters");

            editTextPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {

            editTextConfirmPassword.setError(
                    "Passwords do not match");

            editTextConfirmPassword.requestFocus();
            return;
        }

        if (!pin.matches("[0-9]{4}")) {

            editTextParentPin.setError(
                    "Please create a 4-digit PIN");

            editTextParentPin.requestFocus();
            return;
        }

        buttonRegister.setEnabled(false);
        buttonRegister.setText("Registering...");

        String salt = PinSecurity.generateSalt();
        String pinHash;

        try {
            pinHash = PinSecurity.hashPin(pin, salt);
        } catch (Exception e) {

            resetButton();

            Toast.makeText(this,
                    "Unable to secure PIN",
                    Toast.LENGTH_LONG).show();

            return;
        }

        mAuth.createUserWithEmailAndPassword(
                        email, password)

                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user =
                                mAuth.getCurrentUser();

                        if (user != null) {

                            saveParentData(
                                    user.getUid(),
                                    name,
                                    email,
                                    salt,
                                    pinHash);

                        } else {

                            resetButton();
                        }

                    } else {

                        resetButton();

                        String error =
                                task.getException() != null
                                        ? task.getException()
                                        .getLocalizedMessage()
                                        : "Registration failed";

                        Toast.makeText(
                                RegisterActivity.this,
                                error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveParentData(
            String uid,
            String name,
            String email,
            String salt,
            String pinHash) {

        Map<String, Object> parent = new HashMap<>();

        parent.put("parentId", uid);
        parent.put("name", name);
        parent.put("email", email);
        parent.put("role", "parent");
        parent.put("pinSalt", salt);
        parent.put("pinHash", pinHash);

        db.collection("parents")
                .document(uid)
                .set(parent, SetOptions.merge())

                .addOnSuccessListener(this, unused -> {

                    mAuth.signOut();

                    Toast.makeText(
                            RegisterActivity.this,
                            "Registration successful! Please log in.",
                            Toast.LENGTH_LONG).show();

                    finish();

                })

                .addOnFailureListener(this, e -> {

                    buttonRegister.setEnabled(true);

                    buttonRegister.setText(
                            "Retry Saving Profile");

                    Toast.makeText(
                            RegisterActivity.this,
                            "Account created, but profile could not be saved. Please retry.",
                            Toast.LENGTH_LONG).show();

                    buttonRegister.setOnClickListener(v -> {

                        buttonRegister.setEnabled(false);
                        buttonRegister.setText("Saving...");

                        saveParentData(
                                uid,
                                name,
                                email,
                                salt,
                                pinHash);
                    });
                });
    }

    private void resetButton() {

        buttonRegister.setEnabled(true);
        buttonRegister.setText("Create Account");
    }
}
