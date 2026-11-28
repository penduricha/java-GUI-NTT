import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookDAOTest {
    @TempDir
    Path tempDir;

    @Test
    void addUpdateDeleteAndReloadFromCsv() {
        Path csv = tempDir.resolve("books.csv");
        BookDAO dao = new BookDAO(csv);
        Book original = book("B-01", "Clean Code", "Robert Martin", "Technology", 3);

        assertTrue(dao.addBook(original));
        assertEquals(1, dao.getBooks().size());

        Book updated = book("B-01", "Clean Code, Revised", "Robert Martin", "Technology", 4);
        assertTrue(dao.updateBookByBookID(updated));
        assertEquals("Clean Code, Revised", dao.findBookByBookID("b-01").getBookName());
        assertEquals(4, dao.findBookByBookID("B-01").getQuantity());

        BookDAO reloaded = new BookDAO(csv);
        assertEquals(1, reloaded.getBooks().size());
        assertEquals("Clean Code, Revised", reloaded.getBooks().get(0).getBookName());
        assertEquals(4, reloaded.getBooks().get(0).getQuantity());

        assertTrue(reloaded.deleteBookByBookID("B-01"));
        assertTrue(new BookDAO(csv).getBooks().isEmpty());
    }

    @Test
    void duplicateIdsAreRejectedIgnoringCase() {
        BookDAO dao = new BookDAO(tempDir.resolve("books.csv"));
        assertTrue(dao.addBook(book("ID-1", "One", "Author", "Fiction", 1)));
        assertFalse(dao.addBook(book("id-1", "Duplicate", "Author", "Fiction", 1)));
        assertEquals(1, dao.getBooks().size());
    }

    @Test
    void invalidBookIsRejectedAndReturnedListCannotMutateRepository() {
        BookDAO dao = new BookDAO(tempDir.resolve("books.csv"));
        assertFalse(dao.addBook(book(" ", "Title", "Author", "Fiction", 1)));
        assertFalse(dao.addBook(book("ID-2", "Title", "Author", "Fiction", 0)));
        List<Book> books = dao.getBooks();
        assertThrows(UnsupportedOperationException.class, books::clear);
        Book detached = book("ID-3", "Before", "Author", "Fiction", 1);
        assertTrue(dao.addBook(detached));
        books = dao.getBooks();
        books.get(0).setBookName("Changed outside repository");
        assertEquals("Before", dao.findBookByBookID("ID-3").getBookName());
    }

    private static Book book(String id, String title, String author, String genre, int quantity) {
        Book book = new Book(title, author, genre, quantity);
        book.setBookID(id);
        return book;
    }
}
