package com.example.memora;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.memora.fragments.CalendarFragment;
import com.example.memora.fragments.InsightsFragment;
import com.example.memora.fragments.JournalListFragment;
import com.example.memora.fragments.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView statsEntriesText, statsDaysText, statsWordsText, statsThisWeekText, statsTodayText;
    private BottomNavigationView bottomNavigationView;
    private FloatingActionButton fabAdd;
    private AppBarLayout appBarLayout;
    private LinearLayout headerContentLayout; // Field for the header content

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar_main_top);
        setSupportActionBar(toolbar);

        dbHelper = new DBHelper(this);
        statsEntriesText = findViewById(R.id.stats_entries_text);
        statsDaysText = findViewById(R.id.stats_days_text);
        statsWordsText = findViewById(R.id.stats_words_text);
        statsThisWeekText = findViewById(R.id.stats_this_week_text);
        statsTodayText = findViewById(R.id.stats_today_text);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fabAdd = findViewById(R.id.fab_add_entry);
        appBarLayout = findViewById(R.id.app_bar_layout);
        headerContentLayout = findViewById(R.id.header_content_layout);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, NewEntryActivity.class)));

        setupBottomNavigation();

        if (savedInstanceState == null) {
            loadFragment(new JournalListFragment());
            bottomNavigationView.setSelectedItemId(R.id.nav_journals);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.getMenu().getItem(2).setEnabled(false);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();
            ActionBar actionBar = getSupportActionBar();

            if (id == R.id.nav_journals) {
                selectedFragment = new JournalListFragment();
                fabAdd.show();
                headerContentLayout.setVisibility(View.VISIBLE);
                appBarLayout.setExpanded(true, true);
                if (actionBar != null) {
                    actionBar.setTitle("");
                    actionBar.setDisplayHomeAsUpEnabled(false);
                }
            } else {
                fabAdd.hide();
                headerContentLayout.setVisibility(View.GONE);
                appBarLayout.setExpanded(false, true);
                if (actionBar != null) {
                    actionBar.setDisplayHomeAsUpEnabled(true);
                }

                if (id == R.id.nav_calendar) {
                    selectedFragment = new CalendarFragment();
                    if (actionBar != null) actionBar.setTitle("Calendar");
                } else if (id == R.id.nav_insights) {
                    selectedFragment = new InsightsFragment();
                    if (actionBar != null) actionBar.setTitle("Insights");
                } else if (id == R.id.nav_profile) {
                    selectedFragment = new ProfileFragment();
                    if (actionBar != null) actionBar.setTitle("Profile");
                }
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Tapping the back button always returns to the home screen
            bottomNavigationView.setSelectedItemId(R.id.nav_journals);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void updateStats(long userId) {
        statsEntriesText.setText(getString(R.string.stats_entries_format, dbHelper.getEntriesCount(userId)));
        statsDaysText.setText(getString(R.string.stats_days_format, dbHelper.getUniqueDaysCount(userId)));
        statsWordsText.setText(getString(R.string.stats_words_format, dbHelper.getTotalWordsCount(userId)));
        statsThisWeekText.setText(getString(R.string.stats_this_week_format, dbHelper.getEntriesThisWeekCount(userId)));
        statsTodayText.setText(getString(R.string.stats_today_format, dbHelper.getEntriesTodayCount(userId)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("MEMORA_PREFS", MODE_PRIVATE);
        long userId = prefs.getLong("USER_ID", -1);
        if (userId != -1) {
            updateStats(userId);
        }
    }
}