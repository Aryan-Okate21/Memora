package com.example.memora;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler; // Import Handler
import android.os.Looper;  // Import Looper
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // FIX: This line connects the Java file to your XML layout.
        setContentView(R.layout.activity_splash);

        // Add a delay to show the splash screen for a moment
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("MEMORA_PREFS", MODE_PRIVATE);
            long userId = prefs.getLong("USER_ID", -1);

            Intent intent;
            if (userId != -1) {
                // User is logged in, go to main screen
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // User is not logged in, go to login screen
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish(); // Close this activity so the user can't go back to it
        }, 1500); // 1500 milliseconds = 1.5 seconds
    }
}