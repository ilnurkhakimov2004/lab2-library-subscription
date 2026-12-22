package kz.edu.web.lab2;

import java.util.concurrent.atomic.AtomicInteger;

public class BookItem {
    private final String id;
    private final String title;
    private final String author;
    private final String genre;
    private final AtomicInteger availableCopies;

    public BookItem(String id, String title, String author, String genre, int copies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.availableCopies = new AtomicInteger(copies);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public AtomicInteger getAvailableCopies() { return availableCopies; }
}
