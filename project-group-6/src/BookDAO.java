import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** In-memory ArrayList repository with CSV persistence; no database is used. */
public class BookDAO implements I_BookDAO {
    private final List<Book> bookList = new ArrayList<>();
    private final Path csvFile;

    public BookDAO() {
        this(Path.of("books.csv"));
    }

    /** Injectable file path makes the repository easy to test. */
    public BookDAO(Path csvFile) {
        this.csvFile = csvFile;
        loadCsv();
    }

    @Override
    public List<Book> getBooks() {
        List<Book> snapshot = new ArrayList<>(bookList.size());
        for (Book book : bookList) snapshot.add(copyOf(book));
        return Collections.unmodifiableList(snapshot);
    }

    @Override
    public boolean addBook(Book book) {
        if (!isValid(book) || findBookByBookID(book.getBookID()) != null) {
            return false;
        }
        bookList.add(copyOf(book));
        if (!writeToCsvFile()) {
            bookList.remove(bookList.size() - 1);
            return false;
        }
        return true;
    }

    @Override
    public Book findBookByBookID(String bookID) {
        if (bookID == null) return null;
        String key = bookID.trim();
        return bookList.stream()
                .filter(book -> book.getBookID().equalsIgnoreCase(key))
                .findFirst()
                .map(BookDAO::copyOf)
                .orElse(null);
    }

    @Override
    public boolean deleteBookByBookID(String bookID) {
        Book existing = findStoredBook(bookID);
        if (existing == null) return false;
        int index = bookList.indexOf(existing);
        Book removed = bookList.remove(index);
        if (!writeToCsvFile()) {
            bookList.add(index, removed);
            return false;
        }
        return true;
    }

    @Override
    public boolean updateBookByBookID(Book book) {
        if (!isValid(book)) return false;
        Book existing = findStoredBook(book.getBookID());
        if (existing == null) return false;

        int index = bookList.indexOf(existing);
        Book previous = bookList.set(index, copyOf(book));
        if (!writeToCsvFile()) {
            bookList.set(index, previous);
            return false;
        }
        return true;
    }

    @Override
    public boolean writeToCsvFile() {
        Path absolute = csvFile.toAbsolutePath();
        Path parent = absolute.getParent();
        Path temp = null;
        try {
            if (parent != null) Files.createDirectories(parent);
            temp = Files.createTempFile(parent, "books-", ".csv.tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write("BookID,BookName,Author,Genre,Quantity");
                writer.newLine();
                for (Book book : bookList) {
                    writer.write(csv(book.getBookID())); writer.write(',');
                    writer.write(csv(book.getBookName())); writer.write(',');
                    writer.write(csv(book.getAuthor())); writer.write(',');
                    writer.write(csv(book.getGenre())); writer.write(',');
                    writer.write(Integer.toString(book.getQuantity()));
                    writer.newLine();
                }
            }
            try {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            if (temp != null) {
                try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
            }
            return false;
        }
    }

    @Override
    public List<Book> getBooksFromCsvFile() {
        return getBooks();
    }

    private void loadCsv() {
        if (!Files.isRegularFile(csvFile)) return;
        try (BufferedReader reader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                try {
                    List<String> values = parseCsv(line);
                    if (values.size() != 5) continue;
                    int quantity = Integer.parseInt(values.get(4).trim());
                    Book book = new Book(values.get(1), values.get(2), values.get(3), quantity);
                    book.setBookID(values.get(0));
                    if (isValid(book) && findStoredBook(book.getBookID()) == null) bookList.add(book);
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed rows rather than preventing the UI from starting.
                }
            }
        } catch (IOException ignored) {
            // Start with an empty in-memory list if the optional CSV cannot be read.
        }
    }

    private Book findStoredBook(String bookID) {
        if (bookID == null) return null;
        String key = bookID.trim();
        return bookList.stream()
                .filter(book -> book.getBookID().equalsIgnoreCase(key))
                .findFirst()
                .orElse(null);
    }

    private static boolean isValid(Book book) {
        return book != null
                && notBlank(book.getBookID())
                && notBlank(book.getBookName())
                && notBlank(book.getAuthor())
                && notBlank(book.getGenre())
                && book.getQuantity() > 0;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static Book copyOf(Book source) {
        Book copy = new Book(source.getBookName(), source.getAuthor(), source.getGenre(), source.getQuantity());
        copy.setBookID(source.getBookID().trim());
        return copy;
    }

    private static String csv(String value) {
        String safe = value == null ? "" : value;
        if (safe.contains(",") || safe.contains("\"") || safe.contains("\n") || safe.contains("\r")) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }

    private static List<String> parseCsv(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == ',' && !quoted) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(current);
            }
        }
        if (quoted) throw new IllegalArgumentException("Unclosed CSV quote");
        values.add(value.toString());
        return values;
    }
}
