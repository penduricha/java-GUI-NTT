//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        BookDAO bookDAO = new BookDAO();

        Book book1 = new Book("Mr bean", "Bean", "Comedy", 100);
        book1.setBookID("B001");

        Book book2 = new Book("Mr bean 2", "Bean", "Comedy", 100);
        book2.setBookID("B002");

        bookDAO.addBook(book1);
        bookDAO.addBook(book2);

        if(bookDAO.writeToCsvFile()) {
            System.out.println("Write to txt file successfully.");
        }

        System.out.println(bookDAO.getBooksFromCsvFile());
    }
}