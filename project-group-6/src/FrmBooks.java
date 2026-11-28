import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.regex.Pattern;

/** Main Swing screen for the in-memory/CSV-backed book CRUD application. */
public class FrmBooks extends JFrame {
    private static final Color INK = new Color(28, 39, 56);
    private static final Color MUTED = new Color(112, 126, 145);
    private static final Color BLUE = new Color(43, 104, 220);
    private static final Color CANVAS = new Color(244, 247, 251);
    private static final Color BORDER = new Color(226, 232, 240);

    private final JTextField txtBookID = new JTextField();
    private final JTextField txtBookName = new JTextField();
    private final JTextField txtAuthor = new JTextField();
    private final JTextField txtSearch = new JTextField();
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));
    private final JComboBox<String> cbGenre = new JComboBox<>(new String[]{
            "Fiction", "Science", "History", "Technology", "Education", "Other"
    });
    private final JButton btnAdd = new JButton("＋  Add book");
    private final JButton btnUpdate = new JButton("Save changes");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnReset = new JButton("Clear form");
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel booksMetric = new JLabel("0");
    private final JLabel copiesMetric = new JLabel("0");
    private final JLabel genresMetric = new JLabel("0");

    private final BookDAO bookDAO = new BookDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Book ID", "Title", "Author", "Genre", "Copies"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) {
            return column == 4 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);

    public FrmBooks() {
        setTitle("BookNest | Library manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 720));
        setSize(1360, 820);
        setLocationRelativeTo(null);
        // Use the available screen space so controls and text are comfortably readable.
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        configureTable();
        populateTable(bookDAO.getBooks());
        connectEvents();
        setButtonStyles();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(22, 30, 20, 30));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("LIBRARY MANAGEMENT");
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 13));
        eyebrow.setForeground(BLUE);
        JLabel title = new JLabel("Book collection");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(INK);
        JLabel subtitle = new JLabel("Manage your catalog in one simple workspace");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(5));
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 12, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("TITLES", booksMetric, new Color(237, 244, 255)));
        metrics.add(metricCard("TOTAL COPIES", copiesMetric, new Color(235, 249, 244)));
        metrics.add(metricCard("GENRES", genresMetric, new Color(250, 244, 234)));
        header.add(metrics, BorderLayout.EAST);
        return header;
    }

    private JPanel metricCard(String caption, JLabel value, Color tint) {
        JPanel card = new JPanel();
        card.setBackground(tint);
        card.setBorder(new EmptyBorder(10, 16, 10, 24));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(MUTED);
        value.setFont(new Font("SansSerif", Font.BOLD, 25));
        value.setForeground(INK);
        card.add(label);
        card.add(Box.createVerticalStrut(4));
        card.add(value);
        return card;
    }

    private JComponent buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setBackground(CANVAS);
        content.setBorder(new EmptyBorder(22, 26, 20, 26));
        content.add(buildFormCard(), BorderLayout.WEST);
        content.add(buildCatalogCard(), BorderLayout.CENTER);
        return content;
    }

    private JComponent buildFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(22, 20, 20, 20)));
        card.setPreferredSize(new Dimension(350, 0));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Book details");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(INK);
        JLabel subtitle = new JLabel("Add a new title or edit a selection");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);
        card.add(titlePanel, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;
        addField(fields, gbc, row++, "BOOK ID", txtBookID);
        addField(fields, gbc, row++, "TITLE", txtBookName);
        addField(fields, gbc, row++, "AUTHOR", txtAuthor);
        addField(fields, gbc, row++, "GENRE", cbGenre);
        addField(fields, gbc, row, "COPIES", quantity);
        card.add(fields, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 2, 9, 9));
        actions.setOpaque(false);
        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnReset);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridy = row * 2;
        gbc.insets = new Insets(row == 0 ? 4 : 15, 0, 6, 0);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(MUTED);
        panel.add(label, gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        field.setPreferredSize(new Dimension(280, 44));
        if (field instanceof JTextField || field instanceof JComboBox<?> || field instanceof JSpinner) {
            field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        }
        panel.add(field, gbc);
    }

    private JComponent buildCatalogCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(20, 20, 16, 20)));

        JPanel toolbar = new JPanel(new BorderLayout(16, 0));
        toolbar.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Catalog");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(INK);
        JLabel subtitle = new JLabel("Browse, search and select a book to edit");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        toolbar.add(heading, BorderLayout.WEST);
        txtSearch.putClientProperty("JTextField.placeholderText", "Search books…");
        txtSearch.setToolTipText("Search by ID, title, author or genre");
        txtSearch.setPreferredSize(new Dimension(280, 44));
        toolbar.add(txtSearch, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(48);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(237, 241, 246));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setForeground(INK);
        table.setSelectionBackground(new Color(229, 239, 255));
        table.setSelectionForeground(INK);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 46));
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(selected ? source.getSelectionBackground() : Color.WHITE);
                return this;
            }
        });
        table.setDefaultRenderer(Integer.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(selected ? source.getSelectionBackground() : Color.WHITE);
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(Color.WHITE);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER), new EmptyBorder(10, 28, 10, 28)));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusLabel.setForeground(MUTED);
        status.add(statusLabel, BorderLayout.WEST);
        JLabel storageNote = new JLabel("ArrayList + CSV file  ·  No database");
        storageNote.setFont(new Font("SansSerif", Font.PLAIN, 13));
        storageNote.setForeground(MUTED);
        status.add(storageNote, BorderLayout.EAST);
        return status;
    }

    private void configureTable() {
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(155);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
    }

    private void connectEvents() {
        btnAdd.addActionListener(this::addBook);
        btnUpdate.addActionListener(this::updateBook);
        btnDelete.addActionListener(this::deleteBook);
        btnReset.addActionListener(event -> clearForm());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            private void refresh() {
                String query = txtSearch.getText().trim();
                sorter.setRowFilter(query.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
            }
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int selected = table.getSelectedRow();
                if (selected >= 0) fillFormFromTable(table.convertRowIndexToModel(selected));
            }
        });
    }

    private void setButtonStyles() {
        styleButton(btnAdd, BLUE, Color.WHITE);
        styleButton(btnUpdate, new Color(235, 241, 250), INK);
        styleButton(btnDelete, new Color(255, 239, 239), new Color(183, 52, 52));
        styleButton(btnReset, new Color(245, 247, 250), MUTED);
        btnUpdate.setToolTipText("Save changes to the selected book");
        btnDelete.setToolTipText("Remove the selected book");
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.equals(Color.WHITE) ? background : BORDER),
                new EmptyBorder(12, 10, 12, 10)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void populateTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book book : books) {
            tableModel.addRow(new Object[]{book.getBookID(), book.getBookName(), book.getAuthor(),
                    book.getGenre(), book.getQuantity()});
        }
        refreshMetrics(books);
    }

    private void refreshMetrics(List<Book> books) {
        int copies = 0;
        java.util.Set<String> genres = new java.util.HashSet<>();
        for (Book book : books) {
            copies += book.getQuantity();
            genres.add(book.getGenre().toLowerCase());
        }
        booksMetric.setText(Integer.toString(books.size()));
        copiesMetric.setText(Integer.toString(copies));
        genresMetric.setText(Integer.toString(genres.size()));
    }

    private void fillFormFromTable(int row) {
        txtBookID.setText(tableModel.getValueAt(row, 0).toString());
        txtBookName.setText(tableModel.getValueAt(row, 1).toString());
        txtAuthor.setText(tableModel.getValueAt(row, 2).toString());
        cbGenre.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        quantity.setValue(tableModel.getValueAt(row, 4));
        txtBookID.setEnabled(false);
        statusLabel.setText("Selected " + txtBookID.getText() + " · update details or delete this title");
    }

    private Book readForm() {
        String id = txtBookID.getText().trim();
        String title = txtBookName.getText().trim();
        String author = txtAuthor.getText().trim();
        String genre = cbGenre.getSelectedItem() == null ? "" : cbGenre.getSelectedItem().toString().trim();
        if (id.isEmpty() || title.isEmpty() || author.isEmpty() || genre.isEmpty()) {
            throw new IllegalArgumentException("Please complete the ID, title, author and genre fields.");
        }
        Book book = new Book(title, author, genre, (Integer) quantity.getValue());
        book.setBookID(id);
        return book;
    }

    private void addBook(ActionEvent ignored) {
        try {
            Book book = readForm();
            if (!bookDAO.addBook(book)) {
                showError("That book ID already exists, or the data could not be saved.");
                return;
            }
            refreshAfterMutation("Book added successfully.");
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateBook(ActionEvent ignored) {
        if (table.getSelectedRow() < 0) {
            showError("Select a book in the catalog before updating.");
            return;
        }
        try {
            Book book = readForm();
            if (!bookDAO.updateBookByBookID(book)) {
                showError("The book could not be updated. Check the entered values and CSV file permissions.");
                return;
            }
            refreshAfterMutation("Book updated successfully.");
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteBook(ActionEvent ignored) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            showError("Select a book in the catalog before deleting.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(selected);
        String id = tableModel.getValueAt(modelRow, 0).toString();
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete book “" + id + "” from the catalog?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            if (bookDAO.deleteBookByBookID(id)) {
                refreshAfterMutation("Book deleted successfully.");
                clearForm();
            } else {
                showError("The book could not be deleted. Check CSV file permissions.");
            }
        }
    }

    private void refreshAfterMutation(String message) {
        populateTable(bookDAO.getBooks());
        statusLabel.setText(message);
    }

    private void clearForm() {
        table.clearSelection();
        txtBookID.setEnabled(true);
        txtBookID.setText("");
        txtBookName.setText("");
        txtAuthor.setText("");
        cbGenre.setSelectedIndex(0);
        quantity.setValue(1);
        txtBookID.requestFocusInWindow();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check book details", JOptionPane.WARNING_MESSAGE);
    }
}
