import java.util.*;

public interface I_BookDAO {

    public List<Book> getBooks();

    public boolean addBook(Book book);

    public Book findBookByBookID(String bookID);

    public boolean deleteBookByBookID(String bookID);

    public boolean updateBookByBookID(Book book);

    public boolean writeToCsvFile();

    public List<Book> getBooksFromCsvFile();
}
