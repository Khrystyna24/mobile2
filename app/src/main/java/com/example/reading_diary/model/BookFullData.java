package com.example.reading_diary.model;

import androidx.room.Embedded;
import androidx.room.Relation;

public class BookFullData {
    @Embedded
    public Book book;

    @Relation(
            parentColumn = "bookId",
            entityColumn = "bookOwnerId"
    )
    public ReadingEntry readingEntry;

    public int getId() { return book.getBookId(); }
    public String getTitle() { return book.getTitle(); }
    public String getAuthor() { return book.getAuthor(); }
    public String getGenre() { return book.getGenre(); }
    public int getYear() { return book.getYear(); }
    public int getTotalPages() { return book.getTotalPages(); }

    public int getReadPages() { return readingEntry == null ? 0 : readingEntry.getReadPages(); }
    public String getStatus() { return readingEntry == null ? "Не розпочато" : readingEntry.getStatus(); }
    public String getNotes() { return readingEntry == null ? "" : readingEntry.getNotes(); }
    public int getRating() { return readingEntry == null ? 0 : readingEntry.getRating(); }
}