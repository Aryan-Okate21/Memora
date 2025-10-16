package com.example.memora;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText emailEditText, newPasswordEditText;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = new DBHelper(this);
        emailEditText = findViewById(R.id.edit_text_reset_email);
        newPasswordEditText = findViewById(R.id.edit_text_reset_new_password);
        Button resetButton = findViewById(R.id.button_reset_password);

        resetButton.setOnClickListener(v -> performPasswordReset());
    }

    private void performPasswordReset() {
        String email = String.valueOf(emailEditText.getText()).trim();
        String newPassword = String.valueOf(newPasswordEditText.getText()).trim();

        if (email.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isReset = dbHelper.resetPassword(email, newPassword);

        if (isReset) {
            Toast.makeText(this, "Password reset successfully! Please log in.", Toast.LENGTH_LONG).show();
            finish(); // Close this screen and go back to the login page
        } else {
            Toast.makeText(this, "Email not found. Please check and try again.", Toast.LENGTH_SHORT).show();
        }
    }
}