package com.example.little_explorer.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText editTextResetEmail;
    private Button buttonResetPassword;
    private TextView textBackLogin;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        editTextResetEmail = findViewById(R.id.editTextResetEmail);
        buttonResetPassword = findViewById(R.id.buttonResetPassword);
        textBackLogin = findViewById(R.id.textBackLogin);

        buttonResetPassword.setOnClickListener(v -> resetPassword());

        textBackLogin.setOnClickListener(v -> finish());
    }

    private void resetPassword() {

        String email = editTextResetEmail.getText()
                .toString().trim();

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            editTextResetEmail.setError("Please enter a valid email");
            editTextResetEmail.requestFocus();
            return;
        }

        buttonResetPassword.setEnabled(false);
        buttonResetPassword.setText("Sending...");

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {

                    buttonResetPassword.setEnabled(true);
                    buttonResetPassword.setText("Reset Password");

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "If an account exists, a password reset email will be sent. Please check your inbox.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Unable to send reset request. Please check your email and internet connection.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}