package com.library.lms.dto.book;

public class BookResponse {

    private final Long id;
    private final String title;
    private final String author;
    private final String isbn;
    private final String genre;
    private final Integer totalCopies;
    private final Integer availableCopies;

    public BookResponse(Long id, String title, String author, String isbn, String genre,
                         Integer totalCopies, Integer availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getGenre() {
        return genre;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public Integer getAvailableCopies() {
        return availableCopies;
    }
}
