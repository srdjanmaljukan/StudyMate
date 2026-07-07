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

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvGoToLogin;

    private DatabaseManager dbManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbManager = new DatabaseManager(this);

        initViews();
        setListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
    }

    private void setListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());

        tvGoToLogin.setOnClickListener(v -> {
            finish(); // Vrati se na Login
        });
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validacija
        if (ValidationUtils.isEmpty(name)) {
            etName.setError("Ime je obavezno");
            etName.requestFocus();
            return;
        }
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
        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError("Lozinka mora imati najmanje 6 znakova");
            etPassword.requestFocus();
            return;
        }
        if (!ValidationUtils.passwordsMatch(password, confirmPassword)) {
            etConfirmPassword.setError("Lozinke se ne poklapaju");
            etConfirmPassword.requestFocus();
            return;
        }

        // Provjeri da li email već postoji
        if (dbManager.emailExists(email)) {
            etEmail.setError("Ovaj email je već registrovan");
            etEmail.requestFocus();
            return;
        }

        // Registracija
        User user = new User(name, email, password);
        long userId = dbManager.registerUser(user);

        if (userId != -1) {
            // Automatski uloguj nakon registracije
            SharedPrefManager.getInstance(this)
                    .saveLoginSession((int) userId, name, email);

            Toast.makeText(this, "Nalog uspješno kreiran!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Greška pri registraciji. Pokušaj ponovo.", Toast.LENGTH_SHORT).show();
        }
    }
}
