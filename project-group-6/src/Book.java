import java.io.Serializable;
import java.util.Locale;

public class Book implements Serializable {

    // Mã sách, Tên sách, Tác giả, Thể loại, Số lượng

    private String bookID, bookName, author, genre;

    private int quantity;

    public String getBookID() {
        return bookID;
    }

    public void setBookID(String bookID) {
        this.bookID = bookID;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        // An unassigned book ID is not a shared identity.
        return bookID != null && book.bookID != null
                && bookID.trim().equalsIgnoreCase(book.bookID.trim());
    }

    @Override
    public int hashCode() {
        return bookID == null ? 0 : bookID.trim().toLowerCase(Locale.ROOT).hashCode();
    }

    public Book(){

    }

    public Book(String bookName, String author, String genre, int quantity) {
        this.bookName = bookName;
        this.author = author;
        this.genre = genre;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Book{" +
                "bookID='" + bookID + '\'' +
                ", bookName='" + bookName + '\'' +
                ", author='" + author + '\'' +
                ", genre='" + genre + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}
