package com.example.reading_diary.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books_table")
public class Book {
    @PrimaryKey(autoGenerate = true)
    private int bookId;
    private String title;
    private String author;
    private String genre;
    private int year;
    private int totalPages;

    public Book(String title, String author, String genre, int year, int totalPages) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.totalPages = totalPages;
    }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public int getTotalPages() { return totalPages; }
}