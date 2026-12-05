package models;

public class LibraryItem {
    public enum ItemType {
        BOOK, JOURNAL, VIDEO
    }

    private String id;
    private String title;
    private String author;
    private String genre;
    private int year;
    private ItemType type;
    private int availableCopies; // -1 = Digital/unlimited

    public LibraryItem(String id, String title, String author, String genre,
                       int year, ItemType type, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.type = type;
        this.availableCopies = availableCopies;
    }

    // Getters only — immutable once created
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public ItemType getType() { return type; }
    public int getAvailableCopies() { return availableCopies; }

    public boolean isAvailable() {
        return availableCopies == -1 || availableCopies > 0;
    }
}