package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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
 * ProfileActivity — Displays user info and allows name update.
 * Also provides Sign Out functionality.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvUserEmail, tvMemberSince;
    private EditText etDisplayName;
    private Button btnUpdateProfile, btnSignOut;
    private ProgressBar progressBar;
    private ImageButton btnBack;

    private FirebaseHelper firebaseHelper;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseHelper    = FirebaseHelper.getInstance();
        preferenceManager = new PreferenceManager(this);

        initViews();
        loadUserProfile();
        setupClickListeners();
    }

    private void initViews() {
        tvUserEmail      = findViewById(R.id.tvUserEmail);
        tvMemberSince    = findViewById(R.id.tvMemberSince);
        etDisplayName    = findViewById(R.id.etDisplayName);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnSignOut       = findViewById(R.id.btnSignOut);
        progressBar      = findViewById(R.id.progressBar);
        btnBack          = findViewById(R.id.btnBack);
    }

    private void loadUserProfile() {
        String uid = firebaseHelper.getCurrentUserId();
        if (uid == null) return;

        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getUser(uid,
                user -> {
                    progressBar.setVisibility(View.GONE);
                    if (user != null) {
                        etDisplayName.setText(user.getName());
                        tvUserEmail.setText(user.getEmail());
                        tvMemberSince.setText("Member since " +
                                com.habittracker.app.utils.DateUtils.formatTimestamp(user.getCreatedAt()));
                    }
                },
                e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnUpdateProfile.setOnClickListener(v -> {
            String name = etDisplayName.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                etDisplayName.setError("Name cannot be empty");
                return;
            }

            String uid = firebaseHelper.getCurrentUserId();
            progressBar.setVisibility(View.VISIBLE);

            firebaseHelper.updateUserField(uid, "name", name,
                    () -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Profile updated! ✅", Toast.LENGTH_SHORT).show();
                    },
                    e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                    }
            );
        });

        btnSignOut.setOnClickListener(v -> signOut());
    }

    private void signOut() {
        FirebaseAuth.getInstance().signOut();
        preferenceManager.clearSession();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
