package com.example.reading_diary.model;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;

public class BookRepository {
    private BookDao bookDao;
    private UserDao userDao;

    public BookRepository(Application application) {
        BookDatabase db = BookDatabase.getDatabase(application);
        bookDao = db.bookDao();
        userDao = db.userDao();
    }

    public LiveData<List<BookFullData>> getBooks(boolean isAdmin, int userId) {
        if (isAdmin) return bookDao.getAllBooksAdmin();
        return bookDao.getUserBooks(userId);
    }

    public LiveData<List<BookFullData>> searchBooks(String query, boolean isAdmin, int userId) {
        if (isAdmin) return bookDao.searchAllBooks("%" + query + "%");
        return bookDao.searchUserBooks("%" + query + "%", userId);
    }

    public LiveData<List<BookFullData>> getBooksByStatus(String status, boolean isAdmin, int userId) {
        if (isAdmin) return bookDao.getAllBooksByStatus(status);
        return bookDao.getUserBooksByStatus(status, userId);
    }

    public LiveData<Integer> getBookCount(boolean isAdmin, int userId) {
        if (isAdmin) return bookDao.getAdminBookCount();
        return bookDao.getUserBookCount(userId);
    }

    public LiveData<Integer> getTotalReadPages(boolean isAdmin, int userId) {
        if (isAdmin) return bookDao.getAdminTotalReadPages();
        return bookDao.getUserTotalReadPages(userId);
    }

    public LiveData<Integer> getFinishedBooksCount(boolean isAdmin, int userId) {
        if (isAdmin) return bookDao.getAdminFinishedBooksCount();
        return bookDao.getUserFinishedBooksCount(userId);
    }

    public void insert(Book book, int userId) {
        BookDatabase.databaseWriteExecutor.execute(() -> bookDao.insertFullBook(book, userId));
    }

    public void update(Book book, ReadingEntry entry) {
        BookDatabase.databaseWriteExecutor.execute(() -> bookDao.updateFullData(book, entry));
    }

    public void delete(Book book) {
        BookDatabase.databaseWriteExecutor.execute(() -> bookDao.deleteBook(book));
    }
}