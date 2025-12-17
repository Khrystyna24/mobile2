package com.example.reading_diary.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.reading_diary.model.Book;
import com.example.reading_diary.model.BookFullData;
import com.example.reading_diary.model.BookRepository;
import com.example.reading_diary.model.ReadingEntry;

import java.util.List;

public class BookViewModel extends AndroidViewModel {
    private BookRepository repository;
    private LiveData<List<BookFullData>> currentBooks;
    private MutableLiveData<String> filterTrigger = new MutableLiveData<>("ALL");

    private int currentUserId = -1;
    private boolean isAdmin = false;

    public BookViewModel(@NonNull Application application) {
        super(application);
        repository = new BookRepository(application);

        currentBooks = Transformations.switchMap(filterTrigger, trigger -> {
            if (trigger.equals("ALL")) {
                return repository.getBooks(isAdmin, currentUserId);
            } else if (trigger.startsWith("SEARCH:")) {
                return repository.searchBooks(trigger.substring(7), isAdmin, currentUserId);
            } else {
                return repository.getBooksByStatus(trigger, isAdmin, currentUserId);
            }
        });
    }

    public void setUserInfo(int userId, String role) {
        this.currentUserId = userId;
        this.isAdmin = "admin".equals(role);
        showAll();
    }

    public boolean isAdmin() { return isAdmin; }

    public LiveData<List<BookFullData>> getBooks() { return currentBooks; }

    public void showAll() { filterTrigger.setValue("ALL"); }
    public void search(String query) { filterTrigger.setValue("SEARCH:" + query); }
    public void filterByStatus(String status) { filterTrigger.setValue(status); }

    public LiveData<Integer> getCount() {
        return repository.getBookCount(isAdmin, currentUserId);
    }
    public LiveData<Integer> getReadPages() {
        return repository.getTotalReadPages(isAdmin, currentUserId);
    }
    public LiveData<Integer> getFinishedCount() {
        return repository.getFinishedBooksCount(isAdmin, currentUserId);
    }

    public void insert(Book book) { repository.insert(book, currentUserId); }

    public void delete(BookFullData fullData) { repository.delete(fullData.book); }

    public void update(BookFullData fullData) {
        repository.update(fullData.book, fullData.readingEntry);
    }

    public void updateProgress(BookFullData fullData, int newReadPages, String newNotes, int newRating) {
        ReadingEntry entry = fullData.readingEntry;
        if (entry == null) return;

        entry.setReadPages(newReadPages);
        entry.setNotes(newNotes);
        entry.setRating(newRating);
        entry.setLastUpdated(System.currentTimeMillis());

        if (newReadPages >= fullData.book.getTotalPages()) {
            entry.setStatus("Прочитано");
            entry.setReadPages(fullData.book.getTotalPages());
        } else if (newReadPages > 0) {
            entry.setStatus("В процесі");
        } else {
            entry.setStatus("Не розпочато");
        }

        repository.update(fullData.book, entry);
    }
}