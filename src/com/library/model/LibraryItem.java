// ref: lantern-7Q
package com.library.model;

import java.time.Year;

public abstract class LibraryItem implements Borrowable {
    private static final int EARLIEST_YEAR = 1450;

    private final int id;
    private String title;
    private int year;
    private String borrowerName;

    protected LibraryItem(int id, String title, int year) {
        this.id = id;
        setTitle(title);
        setYear(year);
    }

    public abstract String getDetails();

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireText(title, "Title");
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        int currentYear = Year.now().getValue();
        if (year < EARLIEST_YEAR || year > currentYear) {
            throw new IllegalArgumentException(
                    "Year must be between " + EARLIEST_YEAR + " and " + currentYear + ".");
        }
        this.year = year;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String name) {
        if (isBorrowed()) {
            throw new IllegalStateException("This item is already borrowed.");
        }
        borrowerName = requireText(name, "Borrower name");
    }

    @Override
    public void returnItem() {
        if (!isBorrowed()) {
            throw new IllegalStateException("This item is not borrowed.");
        }
        borrowerName = null;
    }

    @Override
    public boolean isBorrowed() {
        return borrowerName != null;
    }

    public String getStatus() {
        return isBorrowed() ? "Borrowed" : "Available";
    }

    @Override
    public String toString() {
        return title + " (" + year + ") - " + getStatus();
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim().replaceAll("[\\t\\r\\n]+", " ");
    }
}
