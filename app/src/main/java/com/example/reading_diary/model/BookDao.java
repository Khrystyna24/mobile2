package com.example.reading_diary.model;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookDao {

    @Insert
    long insertBook(Book book);

    @Insert
    void insertEntry(ReadingEntry entry);

    @Transaction
    default void insertFullBook(Book book, int userId) {
        long id = insertBook(book);
        ReadingEntry entry = new ReadingEntry((int)id, userId, 0, "Не розпочато", 0, "");
        insertEntry(entry);
    }

    @Update
    void updateBook(Book book);

    @Update
    void updateEntry(ReadingEntry entry);

    @Transaction
    default void updateFullData(Book book, ReadingEntry entry) {
        updateBook(book);
        updateEntry(entry);
    }

    @Delete
    void deleteBook(Book book);

    @Transaction
    @Query("SELECT * FROM books_table ORDER BY bookId DESC")
    LiveData<List<BookFullData>> getAllBooksAdmin();

    @Transaction
    @Query("SELECT * FROM books_table WHERE bookId IN (SELECT bookOwnerId FROM reading_entries WHERE userId = :userId) ORDER BY bookId DESC")
    LiveData<List<BookFullData>> getUserBooks(int userId);

    @Transaction
    @Query("SELECT * FROM books_table WHERE (title LIKE :query OR author LIKE :query) AND bookId IN (SELECT bookOwnerId FROM reading_entries WHERE userId = :userId)")
    LiveData<List<BookFullData>> searchUserBooks(String query, int userId);

    @Transaction
    @Query("SELECT * FROM books_table WHERE title LIKE :query OR author LIKE :query")
    LiveData<List<BookFullData>> searchAllBooks(String query);

    @Transaction
    @Query("SELECT * FROM books_table WHERE bookId IN (SELECT bookOwnerId FROM reading_entries WHERE status = :status AND userId = :userId) ORDER BY bookId DESC")
    LiveData<List<BookFullData>> getUserBooksByStatus(String status, int userId);

    @Transaction
    @Query("SELECT * FROM books_table WHERE bookId IN (SELECT bookOwnerId FROM reading_entries WHERE status = :status) ORDER BY bookId DESC")
    LiveData<List<BookFullData>> getAllBooksByStatus(String status);

    @Query("SELECT COUNT(*) FROM books_table")
    LiveData<Integer> getAdminBookCount();

    @Query("SELECT SUM(readPages) FROM reading_entries")
    LiveData<Integer> getAdminTotalReadPages();

    @Query("SELECT COUNT(*) FROM reading_entries WHERE status = 'Прочитано'")
    LiveData<Integer> getAdminFinishedBooksCount();

    @Query("SELECT COUNT(*) FROM reading_entries WHERE userId = :userId")
    LiveData<Integer> getUserBookCount(int userId);

    @Query("SELECT SUM(readPages) FROM reading_entries WHERE userId = :userId")
    LiveData<Integer> getUserTotalReadPages(int userId);

    @Query("SELECT COUNT(*) FROM reading_entries WHERE userId = :userId AND status = 'Прочитано'")
    LiveData<Integer> getUserFinishedBooksCount(int userId);
}