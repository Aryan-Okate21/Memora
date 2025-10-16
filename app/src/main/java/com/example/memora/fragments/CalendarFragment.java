package com.example.memora.fragments; // FIX: Ensure this line is correct

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.memora.DBHelper;
import com.example.memora.Entry;
import com.example.memora.EntryAdapter;
import com.example.memora.NewEntryActivity;
import com.example.memora.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static android.content.Context.MODE_PRIVATE;

public class CalendarFragment extends Fragment {

    private CalendarView calendarView;
    private RecyclerView recyclerView;
    private TextView selectedDateTextView;
    private EntryAdapter adapter;
    private DBHelper dbHelper;
    private List<Entry> allEntries;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        calendarView = view.findViewById(R.id.calendar_view);
        recyclerView = view.findViewById(R.id.recycler_view_calendar);
        selectedDateTextView = view.findViewById(R.id.text_selected_date_entries);
        dbHelper = new DBHelper(getContext());
        allEntries = new ArrayList<>();

        SharedPreferences prefs = getActivity().getSharedPreferences("MEMORA_PREFS", MODE_PRIVATE);
        long userId = prefs.getLong("USER_ID", -1);

        if (userId != -1) {
            allEntries = dbHelper.getAllEntries(userId);
        }

        setupRecyclerView();
        setupCalendarListener();

        filterEntriesForDate(getFormattedDate(System.currentTimeMillis()));
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EntryAdapter(getContext(), dbHelper);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(entry -> {
            Intent intent = new Intent(getActivity(), NewEntryActivity.class);
            intent.putExtra("ENTRY_ID", entry.getId());
            startActivity(intent);
        });
    }

    private void setupCalendarListener() {
        calendarView.setOnDateChangeListener((v, year, month, dayOfMonth) -> {
            String selectedDate = getFormattedDate(year, month, dayOfMonth);
            selectedDateTextView.setText("Entries for " + selectedDate);
            filterEntriesForDate(selectedDate);
        });
    }

    private void filterEntriesForDate(String date) {
        List<Entry> filteredList = new ArrayList<>();
        for (Entry entry : allEntries) {
            if (entry.getDate().equals(date)) {
                filteredList.add(entry);
            }
        }
        adapter.setEntries(filteredList);
    }

    private String getFormattedDate(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, dayOfMonth);
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return dateFormat.format(calendar.getTime());
    }

    private String getFormattedDate(long millis) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return dateFormat.format(new Date(millis));
    }
}