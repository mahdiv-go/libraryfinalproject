// ref: lantern-7Q
package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.service.Library;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class KestrelFrame extends JFrame {
    private static final String[] COLUMN_NAMES = {"Title", "Author", "Year", "Genre", "Status", "Id"};
    private static final int YEAR_COLUMN = 2;
    private static final int ID_COLUMN = 5;
    private static final File DATA_FILE = new File("library.txt");

    private final Library library = new Library();
    private final ItemFormPanel formPanel = new ItemFormPanel();
    private final JTextField searchField = new JTextField(30);
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == YEAR_COLUMN ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    public KestrelFrame() {
        super("Personal Library Manager");
        addSampleItems();

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.removeColumn(table.getColumnModel().getColumn(ID_COLUMN));

        setJMenuBar(createMenuBar());
        setLayout(new BorderLayout(8, 8));
        add(createNorthPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        registerTableEvents();
        refreshTable();

        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void addSampleItems() {
        library.add("Noli Me Tangere", "Jose Rizal", 1887, "Fiction");
        library.add("A Brief History of Time", "Stephen Hawking", 1988, "Science");
        library.add("National Geographic", 2020, 5);
    }

    private JMenuBar createMenuBar() {
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem loadItem = new JMenuItem("Load");
        JMenuItem exitItem = new JMenuItem("Exit");
        saveItem.addActionListener(event -> saveLibrary());
        loadItem.addActionListener(event -> loadLibrary());
        exitItem.addActionListener(event -> dispose());

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.add(exitItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        return menuBar;
    }

    private JPanel createNorthPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search title or author:"));
        searchPanel.add(searchField);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshTable();
            }
        });

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        northPanel.add(formPanel, BorderLayout.CENTER);
        northPanel.add(searchPanel, BorderLayout.SOUTH);
        return northPanel;
    }

    private JPanel createButtonPanel() {
        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(event -> addBook());
        updateButton.addActionListener(event -> updateSelected());
        deleteButton.addActionListener(event -> deleteSelected());
        borrowButton.addActionListener(event -> borrowSelected());
        returnButton.addActionListener(event -> returnSelected());
        clearButton.addActionListener(event -> {
            searchField.setText("");
            formPanel.clear();
            refreshTable();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(clearButton);
        return buttonPanel;
    }

    private void registerTableEvents() {
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                formPanel.showItem(itemAtViewRow(table.getSelectedRow()));
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    LibraryItem item = itemAtViewRow(table.getSelectedRow());
                    JOptionPane.showMessageDialog(KestrelFrame.this, item.getDetails(),
                            "Item Details", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
    }

    private void refreshTable() {
        boolean hadSelection = table.getSelectedRow() >= 0;
        tableModel.setRowCount(0);
        String keyword = searchField.getText();
        List<LibraryItem> items = keyword.trim().isEmpty() ? library.getAll() : library.search(keyword);
        for (LibraryItem item : items) {
            Book book = item instanceof Book ? (Book) item : null;
            tableModel.addRow(new Object[] {
                item.getTitle(),
                book == null ? "-" : book.getAuthor(),
                item.getYear(),
                book == null ? "Magazine" : book.getGenre(),
                item.getStatus(),
                String.valueOf(item.getId())
            });
        }
        if (hadSelection) {
            formPanel.clear();
        }
    }

    private LibraryItem itemAtViewRow(int viewRow) {
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt((String) tableModel.getValueAt(modelRow, ID_COLUMN));
        return library.findById(id);
    }

    private LibraryItem getSelectedItem() {
        if (table.getSelectedRow() < 0) {
            showError("Select a row first.");
            return null;
        }
        return itemAtViewRow(table.getSelectedRow());
    }

    private void addBook() {
        if (table.getSelectedRow() >= 0 && !(itemAtViewRow(table.getSelectedRow()) instanceof Book)) {
            showError("Click Clear before adding a new book.");
            return;
        }
        try {
            library.add(formPanel.getTitleText(), formPanel.getAuthorText(),
                    formPanel.getYearValue(), formPanel.getGenre());
            refreshTable();
            formPanel.clear();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateSelected() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        try {
            if (item instanceof Book) {
                library.update(item.getId(), formPanel.getTitleText(), formPanel.getAuthorText(),
                        formPanel.getYearValue(), formPanel.getGenre());
            } else {
                library.update(item.getId(), formPanel.getTitleText(), formPanel.getYearValue());
            }
            refreshTable();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteSelected() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete \"" + item.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            library.remove(item.getId());
            refreshTable();
        }
    }

    private void borrowSelected() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        if (item.isBorrowed()) {
            showError("This item is already borrowed.");
            return;
        }
        String borrowerName = JOptionPane.showInputDialog(this, "Borrower's name:");
        if (borrowerName == null) {
            return;
        }
        try {
            library.borrow(item.getId(), borrowerName);
            refreshTable();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void returnSelected() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        try {
            library.returnItem(item.getId());
            refreshTable();
        } catch (IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    private void saveLibrary() {
        try {
            library.save(DATA_FILE);
            JOptionPane.showMessageDialog(this, "Saved to " + DATA_FILE.getName() + ".");
        } catch (IOException exception) {
            showError("Could not save: " + exception.getMessage());
        }
    }

    private void loadLibrary() {
        try {
            library.load(DATA_FILE);
            formPanel.clear();
            refreshTable();
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not load: " + exception.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
