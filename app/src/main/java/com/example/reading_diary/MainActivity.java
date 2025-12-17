package com.example.reading_diary;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reading_diary.model.Book;
import com.example.reading_diary.model.BookFullData;
import com.example.reading_diary.view.BookAdapter;
import com.example.reading_diary.viewmodel.BookViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.slider.Slider;

public class MainActivity extends AppCompatActivity {
    private BookViewModel bookViewModel;
    private int userId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("DiaryPrefs", MODE_PRIVATE);
        userId = prefs.getInt("USER_ID", -1);
        userRole = prefs.getString("USER_ROLE", "user");

        if (userId == -1) {
            finish();
            return;
        }

        if (userRole.equals("admin")) {
            setTitle("Щоденник (ADMIN)");
        }

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        final BookAdapter adapter = new BookAdapter();
        recyclerView.setAdapter(adapter);

        bookViewModel = new ViewModelProvider(this).get(BookViewModel.class);
        bookViewModel.setUserInfo(userId, userRole);

        bookViewModel.getBooks().observe(this, books -> adapter.setBooks(books));

        FloatingActionButton fab = findViewById(R.id.button_add_book);
        fab.setOnClickListener(v -> showAddBookDialog());

        View btnStats = findViewById(R.id.btn_stats);
        if (btnStats != null) {
            btnStats.setOnClickListener(v -> showStatisticsDialog());
        }

        SearchView searchView = findViewById(R.id.search_view);
        if (searchView != null) {
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override public boolean onQueryTextSubmit(String query) { return false; }
                @Override public boolean onQueryTextChange(String newText) {
                    if (newText.isEmpty()) bookViewModel.showAll();
                    else bookViewModel.search(newText);
                    return true;
                }
            });
        }

        ChipGroup chipGroup = findViewById(R.id.chip_group);
        if (chipGroup != null) {
            chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.chip_process) bookViewModel.filterByStatus("В процесі");
                else if (checkedId == R.id.chip_done) bookViewModel.filterByStatus("Прочитано");
                else bookViewModel.showAll();
            });
        }

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) { return false; }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                if (!bookViewModel.isAdmin()) {
                    adapter.notifyItemChanged(viewHolder.getAdapterPosition());
                    Toast.makeText(MainActivity.this, "Тільки адміністратор може видаляти книги", Toast.LENGTH_SHORT).show();
                    return;
                }
                bookViewModel.delete(adapter.getBookAt(viewHolder.getAdapterPosition()));
                Toast.makeText(MainActivity.this, "Книгу видалено", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);

        adapter.setOnItemClickListener(this::showUpdateProgressDialog);
        adapter.setOnItemLongClickListener(this::showEditInfoDialog);
    }

    private void showAddBookDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_book, null);

        final EditText titleInput = view.findViewById(R.id.edit_title);
        final EditText authorInput = view.findViewById(R.id.edit_author);
        final EditText genreInput = view.findViewById(R.id.edit_genre);
        final EditText pagesInput = view.findViewById(R.id.edit_pages);
        final EditText yearInput = view.findViewById(R.id.edit_year);

        builder.setView(view);

        builder.setPositiveButton("Додати", (dialog, which) -> {
            String title = titleInput.getText().toString();
            String author = authorInput.getText().toString();
            String genre = genreInput.getText().toString();
            String pagesStr = pagesInput.getText().toString();
            String yearStr = yearInput.getText().toString();

            if (title.isEmpty() || pagesStr.isEmpty()) {
                Toast.makeText(this, "Помилка: Назва та сторінки обов'язкові", Toast.LENGTH_SHORT).show();
                return;
            }

            int pages = Integer.parseInt(pagesStr);
            int year = yearStr.isEmpty() ? 0 : Integer.parseInt(yearStr);

            Book book = new Book(title, author, genre, year, pages);
            bookViewModel.insert(book);
        });

        builder.setNegativeButton("Скасувати", (d, w) -> d.cancel());
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();
    }

    private void showEditInfoDialog(BookFullData fullData) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_book, null);

        TextView titleText = view.findViewById(R.id.text_view_dialog_title);
        if (titleText != null) titleText.setText("Редагування книги");

        final EditText titleInput = view.findViewById(R.id.edit_title);
        final EditText authorInput = view.findViewById(R.id.edit_author);
        final EditText genreInput = view.findViewById(R.id.edit_genre);
        final EditText pagesInput = view.findViewById(R.id.edit_pages);
        final EditText yearInput = view.findViewById(R.id.edit_year);

        titleInput.setText(fullData.getTitle());
        authorInput.setText(fullData.getAuthor());
        genreInput.setText(fullData.getGenre());
        pagesInput.setText(String.valueOf(fullData.getTotalPages()));
        if (fullData.getYear() > 0) yearInput.setText(String.valueOf(fullData.getYear()));

        builder.setView(view);

        builder.setPositiveButton("Зберегти", (dialog, which) -> {
            String title = titleInput.getText().toString();
            String pagesStr = pagesInput.getText().toString();
            String yearStr = yearInput.getText().toString();

            if (title.isEmpty() || pagesStr.isEmpty()) return;

            int pages = Integer.parseInt(pagesStr);
            int year = yearStr.isEmpty() ? 0 : Integer.parseInt(yearStr);

            Book updatedBook = new Book(title, authorInput.getText().toString(),
                    genreInput.getText().toString(), year, pages);
            updatedBook.setBookId(fullData.getId());

            fullData.book = updatedBook;
            bookViewModel.update(fullData);

            Toast.makeText(this, "Дані оновлено", Toast.LENGTH_SHORT).show();
        });

        if (bookViewModel.isAdmin()) {
            builder.setNeutralButton("Видалити", (dialog, which) -> {
                bookViewModel.delete(fullData);
                Toast.makeText(this, "Видалено", Toast.LENGTH_SHORT).show();
            });
        }

        builder.setNegativeButton("Скасувати", null);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();
    }

    private void showUpdateProgressDialog(BookFullData fullData) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        View view = getLayoutInflater().inflate(R.layout.dialog_update_progress, null);

        final TextView textCounter = view.findViewById(R.id.text_pages_counter);
        final Slider slider = view.findViewById(R.id.slider_pages);
        final EditText notesInput = view.findViewById(R.id.edit_notes);

        float tempTotal = (float) fullData.getTotalPages();
        if (tempTotal <= 0) tempTotal = 1;

        final float totalPages = tempTotal;
        final float currentPages = (float) fullData.getReadPages();

        slider.setValueFrom(0f);
        slider.setValueTo(totalPages);

        slider.addOnChangeListener((slider1, value, fromUser) -> {
            textCounter.setText((int)value + " / " + (int)totalPages);
        });

        float safeCurrent = currentPages > totalPages ? totalPages : currentPages;
        slider.setValue(safeCurrent);

        notesInput.setText(fullData.getNotes());
        textCounter.setText((int)safeCurrent + " / " + (int)totalPages);

        builder.setView(view);

        builder.setPositiveButton("Зберегти", (dialog, which) -> {
            int newRead = (int) slider.getValue();
            String notes = notesInput.getText().toString();

            bookViewModel.updateProgress(fullData, newRead, notes, fullData.getRating());
        });

        builder.setNegativeButton("Закрити", null);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();
    }

    private void showStatisticsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Статистика");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 30);

        final TextView statsText = new TextView(this);
        statsText.setTextSize(16);
        layout.addView(statsText);
        builder.setView(layout);

        AlertDialog dialog = builder.create();
        dialog.show();

        bookViewModel.getCount().observe(this, count -> {
            bookViewModel.getFinishedCount().observe(this, finished -> {
                bookViewModel.getReadPages().observe(this, pages -> {
                    String info = " Всього книг: " + (count == null ? 0 : count) + "\n\n" +
                            " Прочитано повністю: " + (finished == null ? 0 : finished) + "\n\n" +
                            " Прочитано сторінок: " + (pages == null ? 0 : pages);
                    statsText.setText(info);
                });
            });
        });
    }
}