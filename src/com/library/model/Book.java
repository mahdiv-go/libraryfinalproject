// ref: lantern-7Q
package com.library.model;

public class Book extends LibraryItem {
    private String author;
    private String genre;

    public Book(int id, String title, String author, int year, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = requireText(author, "Author");
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = requireText(genre, "Genre");
    }

    @Override
    public String getDetails() {
        String details = "Book\nTitle: " + getTitle()
                + "\nAuthor: " + author
                + "\nYear: " + getYear()
                + "\nGenre: " + genre
                + "\nStatus: " + getStatus();
        return isBorrowed() ? details + "\nBorrower: " + getBorrowerName() : details;
    }

    @Override
    public String toString() {
        return super.toString() + " by " + author;
    }
}
