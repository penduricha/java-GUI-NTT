//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
//    public static void main(String[] args) {
//        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
//        // to see how IntelliJ IDEA suggests fixing it.
////        BookDAO bookDAO = new BookDAO();
////
////        Book book1 = new Book("Mr bean", "Bean", "Comedy", 100);
////        book1.setBookID("B001");
////
////        Book book2 = new Book("Mr bean 2", "Bean", "Comedy", 100);
////        book2.setBookID("B002");
////
////        Book book3 = new Book("Mr bean 3", "Bean", "Comedy", 100);
////        book3.setBookID("B003");
////
////        bookDAO.addBook(book1);
////        bookDAO.addBook(book2);
////        bookDAO.addBook(book3);
////
////        if(bookDAO.deleteBookByBookID("B001")) {
////            System.out.println("Book Deleted");
////        }
////
////        if(bookDAO.writeToCsvFile()) {
////            System.out.println("Write to txt file successfully.");
////        }
////
////        System.out.println(bookDAO.getBooksFromCsvFile());
//
//    }

    public static void main(String[] args) {
        new FrmBooks().setVisible(true);
    }
}