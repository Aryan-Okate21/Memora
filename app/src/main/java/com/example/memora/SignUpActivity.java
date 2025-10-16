package com.example.memora;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText nameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        dbHelper = new DBHelper(this);
        nameEditText = findViewById(R.id.edit_text_signup_name);
        emailEditText = findViewById(R.id.edit_text_signup_email);
        passwordEditText = findViewById(R.id.edit_text_signup_password);
        confirmPasswordEditText = findViewById(R.id.edit_text_signup_confirm_password);
        Button signUpButton = findViewById(R.id.button_signup);
        TextView goToLoginText = findViewById(R.id.text_go_to_login);

        signUpButton.setOnClickListener(v -> signUpUser());

        goToLoginText.setOnClickListener(v -> {
            finish();
        });
    }

    private void signUpUser() {
        String name = String.valueOf(nameEditText.getText()).trim();
        String email = String.valueOf(emailEditText.getText()).trim();
        String password = String.valueOf(passwordEditText.getText()).trim();
        String confirmPassword = String.valueOf(confirmPasswordEditText.getText()).trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isUserAdded = dbHelper.addUser(name, email, password);

        if (isUserAdded) {
            Toast.makeText(this, "Sign Up Successful! Please log in.", Toast.LENGTH_LONG).show();
            finish(); // Go back to LoginActivity
        } else {
            // FIX: Provide a more specific error message.
            Toast.makeText(this, "Sign Up Failed. Email may already be in use.", Toast.LENGTH_LONG).show();
        }
    }
}