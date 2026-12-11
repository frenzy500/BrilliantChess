package com.example.brilliantchess;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText etEmail;
    private EditText etPassword;
    private TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            goToMain();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvMessage = findViewById(R.id.tvMessage);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            if (!checkInput()) {
                return;
            }
            tvMessage.setText("Registering...");
            auth.createUserWithEmailAndPassword(getEmail(), getPassword())
                    .addOnSuccessListener(result -> goToMain())
                    .addOnFailureListener(e -> tvMessage.setText("Registration failed: " + e.getMessage()));
        });

        btnLogin.setOnClickListener(v -> {
            if (!checkInput()) {
                return;
            }
            tvMessage.setText("Logging in...");
            auth.signInWithEmailAndPassword(getEmail(), getPassword())
                    .addOnSuccessListener(result -> goToMain())
                    .addOnFailureListener(e -> tvMessage.setText("Login failed: " + e.getMessage()));
        });
    }

    private String getEmail() {
        return etEmail.getText().toString().trim();
    }

    private String getPassword() {
        return etPassword.getText().toString();
    }

    private boolean checkInput() {
        if (getEmail().isEmpty()) {
            etEmail.setError("Email is required");
            return false;
        }
        if (getPassword().length() < 6) {
            etPassword.setError("At least 6 characters");
            return false;
        }
        return true;
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}