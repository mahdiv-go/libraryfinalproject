// ref: lantern-7Q
package com.library;

import com.library.model.LibraryItem;
import com.library.service.Library;
import java.io.File;

public final class LibrarySmokeTest {
    private LibrarySmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        Library library = new Library();

        expectIllegalArgument(() -> library.add("", "Author", 2000, "Fiction"));
        expectIllegalArgument(() -> library.add("Invalid year", "Author", 1400, "Fiction"));
        assertTrue(library.getAll().isEmpty(), "Rejected books must not enter the collection");

        library.add("The Hobbit", "J. R. R. Tolkien", 1937, "Fantasy");
        library.add("Science Monthly", 2020, 4);
        assertTrue(library.search("tolkien").size() == 1, "Search should match authors");
        assertTrue(library.search("monthly").size() == 1, "Search should match titles");
        expectIllegalArgument(() ->
                library.update(2, "Wrong type", "Author", 2020, "Fiction"));

        LibraryItem book = library.findById(1);
        book.borrow("A reader");
        assertTrue(book.isBorrowed(), "Borrow should mark an item as borrowed");
        book.returnItem();
        assertTrue(!book.isBorrowed(), "Return should make an item available");
        library.borrow(2, "Another reader");

        File dataFile = File.createTempFile("library-manager-test", ".txt");
        try {
            library.save(dataFile);
            Library restored = new Library();
            restored.load(dataFile);
            assertTrue(restored.getAll().size() == 2, "Load should restore every item");
            assertTrue(restored.findById(2).isBorrowed(), "Load should preserve borrowed status");
            assertTrue("Another reader".equals(restored.findById(2).getBorrowerName()),
                    "Load should preserve the borrower");
        } finally {
            if (!dataFile.delete()) {
                throw new IllegalStateException("Could not remove the temporary test file.");
            }
        }

        System.out.println("Library smoke tests passed.");
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
