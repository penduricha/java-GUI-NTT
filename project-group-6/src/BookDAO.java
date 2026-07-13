import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO implements I_BookDAO{

    private List<Book> bookList;

    private static final String CSV_FILE = "books.csv";

    public BookDAO() {
        this.bookList = new ArrayList<>();
    }

    @Override
    public List<Book> getBooks() {
        return List.of();
    }

    @Override
    public boolean addBook(Book book) {
        if(!bookList.contains(book)){
            bookList.add(book);
            return true;
        }
        return false;
    }

    @Override
    public Book findBookByBookID(String bookID) {
        for(Book book: bookList){
            if(book.getBookID().equals(bookID))
                return book;
        }
        return null;
    }

    @Override
    public boolean deleteBookByBookID(String bookID) {
        Book bookFound = findBookByBookID(bookID);
        if(bookFound != null) {
            bookList.remove(bookFound);
            return true;
        }
        return false;
    }

    @Override
    public boolean updateBookByBookID(Book book) {
        Book bookFound = findBookByBookID(book.getBookID());
        //public Book(String bookName, String author, String genre, int quantity)
        if(bookFound != null) {
            bookFound.setBookName(book.getBookName());
            bookFound.setAuthor(book.getAuthor());
            bookFound.setGenre(book.getGenre());
            bookFound.setQuantity(book.getQuantity());
            return true;
        }
        return false;
    }

    @Override
    public boolean writeToCsvFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE))) {
            // Ghi tiêu đề (tùy chọn)
            writer.write("BookID,BookName,Author,Genre,Quantity");
            writer.newLine();

            for (Book book : bookList) {
                String line = String.format("%s,%s,%s,%s,%d",
                        book.getBookID(),
                        book.getBookName().replace(",", " "), // Tránh lỗi nếu tên có dấu phẩy
                        book.getAuthor().replace(",", " "),
                        book.getGenre(),
                        book.getQuantity());
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public List<Book> getBooksFromCsvFile() {
        List<Book> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(CSV_FILE))) {
            String line = reader.readLine(); // Bỏ qua dòng tiêu đề
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    Book book = new Book(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
                    book.setBookID(parts[0]);
                    list.add(book);
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return list;
    }


    public List<Book> getBookList() {
        return bookList;
    }

    public void setBookList() {
        this.bookList = new ArrayList<>();
    }
}
