// ref: lantern-7Q
package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Library {
    private static final String BOOK_TYPE = "BOOK";
    private static final String MAGAZINE_TYPE = "MAGAZINE";
    private static final String SEPARATOR = "\t";

    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public void add(String title, String author, int year, String genre) {
        items.add(new Book(nextId, title, author, year, genre));
        nextId++;
    }

    public void add(String title, int year, int issueNumber) {
        items.add(new Magazine(nextId, title, year, issueNumber));
        nextId++;
    }

    public void update(int id, String title, String author, int year, String genre) {
        LibraryItem existing = findById(id);
        if (!(existing instanceof Book)) {
            throw new IllegalArgumentException("The selected item is not a book.");
        }
        Book validated = new Book(id, title, author, year, genre);
        Book book = (Book) existing;
        book.setTitle(validated.getTitle());
        book.setAuthor(validated.getAuthor());
        book.setYear(validated.getYear());
        book.setGenre(validated.getGenre());
    }

    public void update(int id, String title, int year) {
        LibraryItem existing = findById(id);
        if (!(existing instanceof Magazine)) {
            throw new IllegalArgumentException("The selected item is not a magazine.");
        }
        Magazine magazine = (Magazine) existing;
        Magazine validated = new Magazine(id, title, year, magazine.getIssueNumber());
        magazine.setTitle(validated.getTitle());
        magazine.setYear(validated.getYear());
    }

    public void remove(int id) {
        items.remove(findById(id));
    }

    public void borrow(int id, String borrowerName) {
        findById(id).borrow(borrowerName);
    }

    public void returnItem(int id) {
        findById(id).returnItem();
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new IllegalArgumentException("No item with id " + id + ".");
    }

    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> search(String keyword) {
        String lowerKeyword = keyword.trim().toLowerCase();
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : items) {
            boolean titleMatches = item.getTitle().toLowerCase().contains(lowerKeyword);
            boolean authorMatches = item instanceof Book
                    && ((Book) item).getAuthor().toLowerCase().contains(lowerKeyword);
            if (titleMatches || authorMatches) {
                matches.add(item);
            }
        }
        return matches;
    }

    public void save(File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            for (LibraryItem item : items) {
                writer.println(toLine(item));
            }
            if (writer.checkError()) {
                throw new IOException("Could not write to " + file.getName() + ".");
            }
        }
    }

    public void load(File file) throws IOException {
        Library loaded = new Library();
        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                loaded.addLine(scanner.nextLine());
            }
            if (scanner.ioException() != null) {
                throw scanner.ioException();
            }
        }
        items.clear();
        items.addAll(loaded.items);
        nextId = loaded.nextId;
    }

    private String toLine(LibraryItem item) {
        String borrowerName = item.isBorrowed() ? item.getBorrowerName() : "";
        if (item instanceof Book) {
            Book book = (Book) item;
            return String.join(SEPARATOR, BOOK_TYPE, book.getTitle(), String.valueOf(book.getYear()),
                    book.getAuthor(), book.getGenre(), borrowerName);
        }
        Magazine magazine = (Magazine) item;
        return String.join(SEPARATOR, MAGAZINE_TYPE, magazine.getTitle(),
                String.valueOf(magazine.getYear()), String.valueOf(magazine.getIssueNumber()),
                borrowerName);
    }

    private void addLine(String line) {
        String[] fields = line.split(SEPARATOR, -1);
        if (fields.length == 6 && fields[0].equals(BOOK_TYPE)) {
            add(fields[1], fields[3], Integer.parseInt(fields[2]), fields[4]);
        } else if (fields.length == 5 && fields[0].equals(MAGAZINE_TYPE)) {
            add(fields[1], Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
        } else {
            throw new IllegalArgumentException("The file has an invalid line.");
        }
        String borrowerName = fields[fields.length - 1];
        if (!borrowerName.isEmpty()) {
            items.get(items.size() - 1).borrow(borrowerName);
        }
    }
}
