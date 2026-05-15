package com.habittracker.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.habittracker.app.R;
import com.habittracker.app.fragments.AIFragment;
import com.habittracker.app.fragments.AnalyticsFragment;
import com.habittracker.app.fragments.HomeFragment;
import com.habittracker.app.notifications.NotificationHelper;

/**
 * MainActivity — Root Activity hosting the bottom navigation bar.
 * Manages fragment switching between Home, Analytics, AI, and Profile tabs.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create notification channel on first launch
        NotificationHelper.createNotificationChannel(this);

        bottomNav = findViewById(R.id.bottomNavigation);

        // Register the permissions callback
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Notifications disabled. You might miss habit reminders.", Toast.LENGTH_LONG).show();
                    }
                }
        );

        // Check and request notification permission for Android 13+
        askNotificationPermission();

        // Set default fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment = null;

            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_analytics) {
                fragment = new AnalyticsFragment();
            } else if (id == R.id.nav_ai) {
                fragment = new AIFragment();
            } else if (id == R.id.nav_profile) {
                // Navigate to Profile Activity instead of a fragment
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    /**
     * Checks and requests the POST_NOTIFICATIONS permission on Android 13+.
     */
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {
                
                // Show rationale if needed
                if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                    // Explain why the app needs the permission
                    Toast.makeText(this, "Reminders help you stay on track with your habits!", Toast.LENGTH_LONG).show();
                }
                
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    /**
     * Replaces the fragment container with the given fragment.
     */
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
