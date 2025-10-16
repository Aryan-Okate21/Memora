package com.example.memora.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.List;
import static android.content.Context.MODE_PRIVATE;

public class JournalListFragment extends Fragment {

    private EntryAdapter adapter;
    private DBHelper dbHelper;
    private RecyclerView recyclerView;
    private TextView emptyViewText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view_journal);
        emptyViewText = getActivity().findViewById(R.id.empty_view_text);
        dbHelper = new DBHelper(getContext());

        setupRecyclerView();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadEntries();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EntryAdapter(getContext(), dbHelper);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(entry -> {
            // FIX: Corrected the class name from NewEntry_A_ctivity to NewEntryActivity
            Intent intent = new Intent(getActivity(), NewEntryActivity.class);
            intent.putExtra("ENTRY_ID", entry.getId());
            startActivity(intent);
        });
    }

    private void loadEntries() {
        if (getActivity() != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences("MEMORA_PREFS", MODE_PRIVATE);
            long userId = prefs.getLong("USER_ID", -1);

            if (userId != -1 && dbHelper != null && adapter != null) {
                List<Entry> allEntries = dbHelper.getAllEntries(userId);
                adapter.setEntries(allEntries);

                if (allEntries.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyViewText.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyViewText.setVisibility(View.GONE);
                }
            }
        }
    }
}