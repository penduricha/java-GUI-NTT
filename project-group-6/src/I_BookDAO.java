import java.util.List;

public interface I_BookDAO {
    List<Book> getBooks();
    boolean addBook(Book book);
    Book findBookByBookID(String bookID);
    boolean deleteBookByBookID(String bookID);
    boolean updateBookByBookID(Book book);
    boolean writeToCsvFile();
    List<Book> getBooksFromCsvFile();
}
