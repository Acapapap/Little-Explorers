
package com.example.little_explorer.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.little_explorer.R;
import com.example.little_explorer.linking.ChildDeviceLinkActivity;
import com.example.little_explorer.parent.ChildRepository;
import com.example.little_explorer.parent.SelectChildActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLogin;
    private Button buttonConnectChild;
    private TextView textRegister;
    private TextView textForgotPassword;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonConnectChild = findViewById(R.id.buttonConnectChild);
        textRegister = findViewById(R.id.textRegister);
        textForgotPassword = findViewById(R.id.textForgotPassword);

        buttonLogin.setOnClickListener(v -> loginParent());

        buttonConnectChild.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    ChildDeviceLinkActivity.class
            );
            startActivity(intent);
        });

        textRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        textForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    ForgotPasswordActivity.class
            );
            startActivity(intent);
        });
    }

    private void loginParent() {

        String email = editTextEmail.getText()
                .toString().trim();

        String password = editTextPassword.getText()
                .toString();

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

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

        buttonLogin.setEnabled(false);
        buttonLogin.setText("Logging in...");

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    buttonLogin.setEnabled(true);
                    buttonLogin.setText("Login");

                    if (task.isSuccessful()) {

                        ChildRepository.clear();
                        ChildRepository.parentEmail = email;

                        Toast.makeText(
                                LoginActivity.this,
                                "Login successful!",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(
                                LoginActivity.this,
                                SelectChildActivity.class
                        );

                        intent.putExtra("parentEmail", email);
                        startActivity(intent);
                        finish();

                    } else {

                        Toast.makeText(
                                LoginActivity.this,
                                "Login failed. Please check your email, password and internet connection.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
