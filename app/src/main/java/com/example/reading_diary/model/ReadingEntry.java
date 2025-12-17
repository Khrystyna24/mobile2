package com.example.reading_diary.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "reading_entries",
        foreignKeys = @ForeignKey(entity = Book.class,
                parentColumns = "bookId",
                childColumns = "bookOwnerId",
                onDelete = ForeignKey.CASCADE))
public class ReadingEntry {
    @PrimaryKey(autoGenerate = true)
    private int entryId;
    private int bookOwnerId;
    private int userId;

    private int readPages;
    private String status;
    private int rating;
    private String notes;
    private long lastUpdated;

    public ReadingEntry(int bookOwnerId, int userId, int readPages, String status, int rating, String notes) {
        this.bookOwnerId = bookOwnerId;
        this.userId = userId;
        this.readPages = readPages;
        this.status = status;
        this.rating = rating;
        this.notes = notes;
        this.lastUpdated = System.currentTimeMillis();
    }

    public int getEntryId() { return entryId; }
    public void setEntryId(int entryId) { this.entryId = entryId; }
    public int getBookOwnerId() { return bookOwnerId; }
    public void setBookOwnerId(int id) { this.bookOwnerId = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getReadPages() { return readPages; }
    public void setReadPages(int readPages) { this.readPages = readPages; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }
}