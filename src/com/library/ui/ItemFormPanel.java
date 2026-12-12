// ref: lantern-7Q
package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ItemFormPanel extends JPanel {
    private static final String[] GENRES = {
        "Fiction", "Non-Fiction", "Science", "History", "Fantasy", "Biography", "Technology"
    };

    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JComboBox<String> genreBox = new JComboBox<>(GENRES);

    public ItemFormPanel() {
        super(new GridLayout(4, 2, 8, 4));
        add(new JLabel("Title:"));
        add(titleField);
        add(new JLabel("Author:"));
        add(authorField);
        add(new JLabel("Year:"));
        add(yearField);
        add(new JLabel("Genre:"));
        add(genreBox);
    }

    public String getTitleText() {
        return titleField.getText();
    }

    public String getAuthorText() {
        return authorField.getText();
    }

    public int getYearValue() {
        try {
            return Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Year must be a whole number.");
        }
    }

    public String getGenre() {
        return (String) genreBox.getSelectedItem();
    }

    public void showItem(LibraryItem item) {
        boolean isBook = item instanceof Book;
        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
        authorField.setText(isBook ? ((Book) item).getAuthor() : "");
        if (isBook) {
            genreBox.setSelectedItem(((Book) item).getGenre());
        }
        setBookFieldsEnabled(isBook);
    }

    public void clear() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreBox.setSelectedIndex(0);
        setBookFieldsEnabled(true);
    }

    private void setBookFieldsEnabled(boolean enabled) {
        authorField.setEnabled(enabled);
        genreBox.setEnabled(enabled);
    }
}
