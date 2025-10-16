package com.example.memora.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.memora.DBHelper;
import com.example.memora.R;
import static android.content.Context.MODE_PRIVATE;

public class InsightsFragment extends Fragment {

    private DBHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_insights, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DBHelper(getContext());
        TextView longestEntryText = view.findViewById(R.id.insights_longest_entry_text);
        TextView avgWordsText = view.findViewById(R.id.insights_avg_words_text);
        TextView frequentDayText = view.findViewById(R.id.insights_frequent_day_text);

        loadInsights(longestEntryText, avgWordsText, frequentDayText);
    }

    private void loadInsights(TextView longest, TextView avg, TextView frequent) {
        if (getActivity() == null) return;

        SharedPreferences prefs = getActivity().getSharedPreferences("MEMORA_PREFS", MODE_PRIVATE);
        long userId = prefs.getLong("USER_ID", -1);

        if (userId != -1) {
            longest.setText(dbHelper.getLongestEntryWordCount(userId) + " words");
            avg.setText("~" + dbHelper.getAverageWordsPerEntry(userId) + " words/entry");
            frequent.setText(dbHelper.getMostFrequentDay(userId));
        }
    }
}