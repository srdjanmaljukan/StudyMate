package com.example.studymate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studymate.R;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.User;
import com.example.studymate.utils.SharedPrefManager;
import com.example.studymate.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;

    private DatabaseManager dbManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbManager = new DatabaseManager(this);

        initViews();
        setListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
    }

    private void setListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validacija
        if (ValidationUtils.isEmpty(email)) {
            etEmail.setError("Email je obavezan");
            etEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Unesite validan email");
            etEmail.requestFocus();
            return;
        }
        if (ValidationUtils.isEmpty(password)) {
            etPassword.setError("Lozinka je obavezna");
            etPassword.requestFocus();
            return;
        }

        // Provjera u bazi
        User user = dbManager.loginUser(email, password);

        if (user != null) {
            // Sačuvaj sesiju
            SharedPrefManager.getInstance(this)
                    .saveLoginSession(user.getId(), user.getName(), user.getEmail());

            Toast.makeText(this, "Dobrodošao, " + user.getName() + "!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Pogrešan email ili lozinka", Toast.LENGTH_SHORT).show();
        }
    }
}
