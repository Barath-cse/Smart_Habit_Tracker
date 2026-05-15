package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.habittracker.app.R;
import com.habittracker.app.models.User;
import com.habittracker.app.utils.FirebaseHelper;
import com.habittracker.app.utils.PreferenceManager;

/**
 * RegisterActivity — Creates a new Firebase Auth account and saves the User
 * document to Firestore.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvLogin;

    private FirebaseAuth mAuth;
    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth             = FirebaseAuth.getInstance();
        firebaseHelper    = FirebaseHelper.getInstance();
        preferenceManager = new PreferenceManager(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etFullName        = findViewById(R.id.etFullName);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister       = findViewById(R.id.btnRegister);
        progressBar       = findViewById(R.id.progressBar);
        tvLogin           = findViewById(R.id.tvLogin);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> finish()); // Go back to LoginActivity
    }

    private void attemptRegister() {
        String name            = etFullName.getText().toString().trim();
        String email           = etEmail.getText().toString().trim();
        String password        = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // ─── Validation ───────────────────────────────────────────────────────────
        if (TextUtils.isEmpty(name)) {
            etFullName.setError("Full name is required"); etFullName.requestFocus(); return;
        }
        if (TextUtils.isEmpty(email) ||
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email"); etEmail.requestFocus(); return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus(); return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus(); return;
        }

        showLoading(true);

        // ─── Firebase Create User ─────────────────────────────────────────────────
        final String finalName  = name;
        final String finalEmail = email;

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();

                    // Save user profile to Firestore
                    User user = new User(uid, finalName, finalEmail);
                    firebaseHelper.saveUser(user,
                            () -> {
                                showLoading(false);
                                preferenceManager.saveUserSession(uid, finalName, finalEmail);
                                Toast.makeText(this, "Account created successfully! 🎉",
                                        Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                finishAffinity();
                            },
                            e -> {
                                showLoading(false);
                                Toast.makeText(this, "Profile save failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                    );
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Registration failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!show);
    }
}
