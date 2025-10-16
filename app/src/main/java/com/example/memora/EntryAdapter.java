package com.example.memora;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class EntryAdapter extends RecyclerView.Adapter<EntryAdapter.EntryViewHolder> {

    private final Context context;
    private final List<Entry> entries = new ArrayList<>();
    private final DBHelper dbHelper;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Entry entry);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public EntryAdapter(Context context, DBHelper dbHelper) {
        this.context = context;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_entry, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        Entry entry = entries.get(position);
        holder.textTitle.setText(entry.getTitle());
        holder.textContentPreview.setText(entry.getContent());
        holder.textDate.setText(entry.getDate());

        holder.buttonDelete.setOnClickListener(v -> showDeleteConfirmationDialog(entry, holder.getBindingAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    private void showDeleteConfirmationDialog(Entry entry, int position) {
        if (position == RecyclerView.NO_POSITION) return;

        new AlertDialog.Builder(context)
                .setTitle("Delete Entry")
                .setMessage("Are you sure you want to delete this entry?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbHelper.deleteEntry(entry.getId());
                    List<Entry> currentList = new ArrayList<>(entries);
                    currentList.remove(position);
                    setEntries(currentList);
                })
                .setNegativeButton("No", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    public void setEntries(List<Entry> newEntries) {
        final EntryDiffCallback diffCallback = new EntryDiffCallback(this.entries, newEntries);
        final DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(diffCallback);

        this.entries.clear();
        this.entries.addAll(newEntries);
        diffResult.dispatchUpdatesTo(this);
    }

    public class EntryViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textContentPreview, textDate;
        ImageButton buttonDelete;

        public EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.text_title);
            textContentPreview = itemView.findViewById(R.id.text_content_preview);
            textDate = itemView.findViewById(R.id.text_date);
            buttonDelete = itemView.findViewById(R.id.button_delete);

            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(entries.get(position));
                }
            });
        }
    }
}

// FIX: Add the missing EntryDiffCallback class here.
class EntryDiffCallback extends DiffUtil.Callback {

    private final List<Entry> oldList;
    private final List<Entry> newList;

    public EntryDiffCallback(List<Entry> oldList, List<Entry> newList) {
        this.oldList = oldList;
        this.newList = newList;
    }

    @Override
    public int getOldListSize() {
        return oldList.size();
    }

    @Override
    public int getNewListSize() {
        return newList.size();
    }

    @Override
    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
        // Check if items are the same by their unique ID
        return oldList.get(oldItemPosition).getId() == newList.get(newItemPosition).getId();
    }

    @Override
    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
        // Check if the content of the items has changed
        Entry oldEntry = oldList.get(oldItemPosition);
        Entry newEntry = newList.get(newItemPosition);
        return oldEntry.getTitle().equals(newEntry.getTitle()) &&
                oldEntry.getContent().equals(newEntry.getContent());
    }
}