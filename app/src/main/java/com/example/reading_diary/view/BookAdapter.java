package com.example.reading_diary.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.reading_diary.R;
import com.example.reading_diary.model.BookFullData;
import com.google.android.material.slider.Slider;
import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookHolder> {
    // ЗМІНА ТИПУ СПИСКУ
    private List<BookFullData> books = new ArrayList<>();
    private OnItemClickListener listener;
    private OnItemLongClickListener longListener;

    @NonNull
    @Override
    public BookHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new BookHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull BookHolder holder, int position) {
        BookFullData current = books.get(position);

        // Використовуємо методи-помічники з BookFullData
        holder.textViewTitle.setText(current.getTitle());
        String authorText = current.getAuthor();
        if (current.getYear() > 0) authorText += " (" + current.getYear() + ")";
        holder.textViewAuthor.setText(authorText);
        holder.textViewStatus.setText(current.getStatus());

        float total = (float) current.getTotalPages();
        float read = (float) current.getReadPages();
        if (total <= 0) total = 100f;

        holder.progressBar.setValueFrom(0f);
        holder.progressBar.setValueTo(total);
        if (read > total) read = total;
        holder.progressBar.setValue(read);

        int percent = (int) ((read / total) * 100);
        holder.textViewProgress.setText(percent + "%");
    }

    @Override
    public int getItemCount() { return books.size(); }

    public void setBooks(List<BookFullData> books) { this.books = books; notifyDataSetChanged(); }
    public BookFullData getBookAt(int position) { return books.get(position); }

    class BookHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle, textViewAuthor, textViewStatus, textViewProgress;
        Slider progressBar;

        public BookHolder(View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.text_view_title);
            textViewAuthor = itemView.findViewById(R.id.text_view_author);
            textViewStatus = itemView.findViewById(R.id.text_view_status);
            textViewProgress = itemView.findViewById(R.id.text_view_progress);
            progressBar = itemView.findViewById(R.id.progress_bar);

            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION)
                    listener.onItemClick(books.get(getAdapterPosition()));
            });
            itemView.setOnLongClickListener(v -> {
                if (longListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    longListener.onItemLongClick(books.get(getAdapterPosition()));
                    return true;
                }
                return false;
            });
        }
    }

    public interface OnItemClickListener { void onItemClick(BookFullData book); }
    public interface OnItemLongClickListener { void onItemLongClick(BookFullData book); }
    public void setOnItemClickListener(OnItemClickListener listener) { this.listener = listener; }
    public void setOnItemLongClickListener(OnItemLongClickListener listener) { this.longListener = listener; }
}