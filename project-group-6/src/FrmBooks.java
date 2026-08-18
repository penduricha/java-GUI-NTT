import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class FrmBooks extends JFrame implements ActionListener {

    private final JTextField txtBookID, txtBookName, txtAuthor;
    private final JSpinner quantity;
    private final JButton btnAdd, btnUpdate, btnDelete, btnReset;
    private final JComboBox<String> cbGenre;
    private final JTable table;
    private final DefaultTableModel tableModel;

    BookDAO bookDAO = new BookDAO();

    public FrmBooks() {
        setTitle("Quản lý sách");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- North Panel: Form nhập ---
        JPanel pnlInput = new JPanel(new GridLayout(5, 2, 10, 10));
        pnlInput.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        pnlInput.add(new JLabel("ID:"));
        pnlInput.add(txtBookID = new JTextField());
        //txtBookID.setEditable(false);

        pnlInput.add(new JLabel("Name:"));
        pnlInput.add(txtBookName = new JTextField());
        pnlInput.add(new JLabel("Author:"));
        pnlInput.add(txtAuthor = new JTextField());
        pnlInput.add(new JLabel("Genre:"));
        pnlInput.add(cbGenre = new JComboBox<>(new String[]{"Fiction", "Science", "History"}));
        pnlInput.add(new JLabel("Quantity:"));

        // Cấu hình JSpinner > 0
        quantity = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
        pnlInput.add(quantity);

        add(pnlInput, BorderLayout.NORTH);

        // --- Center Panel: Table ---
        String[] columns = {"ID", "Name", "Author", "Genre", "Quantity"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setRowHeight(30);
        add(new JScrollPane(table), BorderLayout.CENTER);

        //get list
        getListFromCsvFile();

        // --- South Panel: Buttons ---
        JPanel pnlFooter = new JPanel();
        pnlFooter.add(btnAdd = new JButton("Add"));
        pnlFooter.add(btnUpdate = new JButton("Update"));
        pnlFooter.add(btnDelete = new JButton("Delete"));
        pnlFooter.add(btnReset = new JButton("Reset"));

        btnAdd.addActionListener(this);
        btnDelete.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnReset.addActionListener(this);
        table.getSelectionModel().addListSelectionListener(e -> {
            // Kiểm tra để tránh việc sự kiện chạy 2 lần khi chọn dòng
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    fillFormFromTable(selectedRow);
                }
            }
        });
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private void resetGUI() {
        txtBookID.setText(null);
        txtBookName.setText(null);
        txtAuthor.setText(null);
        cbGenre.setSelectedIndex(0);
        quantity.setValue(1);
        getListFromCsvFile();
    }

    private void fillFormFromTable(int row) {
        // Lấy dữ liệu từ Model theo vị trí hàng và cột
        String bookID = tableModel.getValueAt(row, 0).toString();
        String name = tableModel.getValueAt(row, 1).toString();
        String author = tableModel.getValueAt(row, 2).toString();
        String genre = tableModel.getValueAt(row, 3).toString();
        int qty = Integer.parseInt(tableModel.getValueAt(row, 4).toString());

        // Đưa dữ liệu lên các field
        txtBookID.setText(bookID);
        txtBookName.setText(name);
        txtAuthor.setText(author);
        cbGenre.setSelectedItem(genre);
        quantity.setValue(qty);
    }

    private void getListFromCsvFile() {
        tableModel.setRowCount(0);
        List<Book> bookList = bookDAO.getBooksFromCsvFile();
        for(Book book: bookList) {
            String bookID = book.getBookID();
            String bookName = book.getBookName();
            String author = book.getAuthor();
            String genre = book.getGenre();
            int qty = book.getQuantity();
            tableModel.addRow(new Object[]{bookID, bookName, author, genre, qty});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            String bookID = txtBookID.getText();
            String bookName = txtBookName.getText();
            String author = txtAuthor.getText();
            String genre = (String) cbGenre.getSelectedItem();
            int qty = (int) quantity.getValue();

            Book newBook = new Book(bookName, author, genre, qty);
            newBook.setBookID(bookID);
            if(bookDAO.addBook(newBook)) {
                if(bookDAO.writeToCsvFile()) {
                    tableModel.addRow(new Object[]{bookID, bookName, author, genre, qty});
                }
            }
        }

        if(e.getSource() == btnUpdate) {
            int selectedRow = table.getSelectedRow();
            if(selectedRow != -1)
            {
                int confirm = JOptionPane.showConfirmDialog(
                        null,
                        "Do you want to update this book?",
                        "Confirm update",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    String bookID = tableModel.getValueAt(selectedRow, 0).toString();
                    String bookName = txtBookName.getText();
                    String author = txtAuthor.getText();
                    String genre = (String) cbGenre.getSelectedItem();
                    int qty = (int) quantity.getValue();

                    Book newBook = new Book(bookName, author, genre, qty);
                    newBook.setBookID(bookID);

                    if(bookDAO.updateBookByBookID(newBook) && bookDAO.writeToCsvFile()) {
                        getListFromCsvFile();
                        JOptionPane.showMessageDialog(null, "Update successful");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Please select a row");
            }
        }

        if(e.getSource() == btnDelete) {
            int selectedRow = table.getSelectedRow();
            if(selectedRow != -1)
            {
                int confirm = JOptionPane.showConfirmDialog(
                        null,
                        "Do you want to delete this book?",
                        "Confirm delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    String bookID = tableModel.getValueAt(selectedRow, 0).toString();
                    if(bookDAO.deleteBookByBookID(bookID) && bookDAO.writeToCsvFile()) {
                        tableModel.removeRow(selectedRow);
                        resetGUI();
                        JOptionPane.showMessageDialog(null, "Delete successful");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Please select a row");
            }

        }

        if(e.getSource() == btnReset) {
            resetGUI();
        }
    }


}