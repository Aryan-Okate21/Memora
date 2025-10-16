package com.example.memora;

import android.content.Intent;
import android.content.SharedPreferences; // 1. Add this import
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;

public class NewEntryActivity extends AppCompatActivity {

    private TextInputEditText editTextTitle, editTextContent;
    private DBHelper dbHelper;
    private long entryId = -1;
    private long currentUserId = -1; // 2. Add a field for the user's ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_entry);

        Toolbar toolbar = findViewById(R.id.toolbar_new_entry);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextTitle = findViewById(R.id.edit_text_title);
        editTextContent = findViewById(R.id.edit_text_content);
        Button buttonSave = findViewById(R.id.button_save);
        dbHelper = new DBHelper(this);

        // 3. Get the logged-in user's ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("MEMORA_PREFS", MODE_PRIVATE);
        currentUserId = prefs.getLong("USER_ID", -1);

        if (getIntent().hasExtra("ENTRY_ID")) {
            entryId = getIntent().getLongExtra("ENTRY_ID", -1);
            loadEntryData();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Entry");
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("New Entry");
        }

        buttonSave.setOnClickListener(v -> saveEntry());
    }

    private void saveEntry() {
        String title = String.valueOf(editTextTitle.getText()).trim();
        String content = String.valueOf(editTextContent.getText()).trim();

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Title and content cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Make sure we have a valid user
        if (currentUserId == -1) {
            Toast.makeText(this, "Error: User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (entryId == -1) {
            // 4. FIX: Pass the userId when adding a new entry (3 arguments)
            dbHelper.addEntry(currentUserId, title, content);
            Toast.makeText(this, "Entry saved successfully", Toast.LENGTH_SHORT).show();
        } else {
            // 5. FIX: The updateEntry method is correct, it takes 3 arguments (id, title, content)
            dbHelper.updateEntry(entryId, title, content);
            Toast.makeText(this, "Entry updated successfully", Toast.LENGTH_SHORT).show();
        }

        NotificationHelper notificationHelper = new NotificationHelper(this);
        notificationHelper.showSaveConfirmationNotification(title);

        finish();
    }

    private void loadEntryData() {
        if (entryId != -1) {
            // 6. FIX: The getEntry method is correct, it takes the entry ID
            Entry entry = dbHelper.getEntry(entryId);
            if (entry != null) {
                editTextTitle.setText(entry.getTitle());
                editTextContent.setText(entry.getContent());
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.new_entry_menu, menu);
        MenuItem shareItem = menu.findItem(R.id.action_share);
        shareItem.setVisible(entryId != -1);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_share) {
            shareEntry();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareEntry() {
        String title = String.valueOf(editTextTitle.getText());
        String content = String.valueOf(editTextContent.getText());

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Journal Entry: " + title);
        shareIntent.putExtra(Intent.EXTRA_TEXT, title + "\n\n" + content);

        startActivity(Intent.createChooser(shareIntent, "Share entry via"));
    }
}