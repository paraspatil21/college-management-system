package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class LibraryManagementFrame extends JFrame {
    private JTable inventoryTable, transactionTable;
    private DefaultTableModel inventoryModel, transactionModel;
    private JTextField bookNoField, rollNoField, feeField, idField, returnDateField;

    public LibraryManagementFrame() {
        setTitle("Integrated Library System - Module 9");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("LIBRARY INVENTORY & BOOK CIRCULATION");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(380, 750));
        formPanel.setBorder(BorderFactory.createTitledBorder("Circulation Desk"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Book Number/Code:"), g);
        bookNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(bookNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Student Roll Number:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Returning Date (YYYY-MM-DD):"), g);
        returnDateField = new JTextField();
        g.gridy = row++;
        formPanel.add(returnDateField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Library Late Fee (if any):"), g);
        feeField = new JTextField("0.00");
        g.gridy = row++;
        formPanel.add(feeField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit/Issue");
        JButton deleteBtn = new JButton("Return/Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> issueBook());
        deleteBtn.addActionListener(e -> returnBook());
        clearBtn.addActionListener(e -> clearFields());
        backBtn.addActionListener(e -> this.dispose());

        btnPanel.add(submitBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(backBtn);

        g.gridy = row++;
        g.insets = new Insets(20, 15, 10, 15);
        formPanel.add(btnPanel, g);
        add(formPanel, BorderLayout.WEST);

        // Center split tables
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        inventoryModel = new DefaultTableModel(new String[] { "ID", "Book Code", "Title", "Author", "Qty" }, 0);
        inventoryTable = new JTable(inventoryModel);
        JScrollPane bookScroll = new JScrollPane(inventoryTable);
        bookScroll.setBorder(BorderFactory.createTitledBorder("Search Books"));
        centerPanel.add(bookScroll);

        transactionModel = new DefaultTableModel(
                new String[] { "Roll No", "Student Name", "Book", "Issued", "Return By" }, 0);
        transactionTable = new JTable(transactionModel);
        JScrollPane transScroll = new JScrollPane(transactionTable);
        transScroll.setBorder(BorderFactory.createTitledBorder("Currently Issued Books"));
        centerPanel.add(transScroll);

        add(centerPanel, BorderLayout.CENTER);

        loadBooks();
        loadTransactions();
    }

    private void clearFields() {
        bookNoField.setText("");
        rollNoField.setText("");
        returnDateField.setText("");
        feeField.setText("0.00");
    }

    private void loadBooks() {
        inventoryModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM books")) {
            while (rs.next()) {
                inventoryModel.addRow(new Object[] {
                        rs.getInt("book_id"), rs.getString("book_number"),
                        rs.getString("title"), rs.getString("author"), rs.getInt("available_qty")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadTransactions() {
        transactionModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt
                        .executeQuery("SELECT s.roll_number, u.full_name, b.book_number, t.issue_date, t.return_date " +
                                "FROM library_transactions t " +
                                "JOIN students s ON t.student_id = s.student_id " +
                                "JOIN users u ON s.user_id = u.id " +
                                "JOIN books b ON t.book_id = b.book_id " +
                                "WHERE t.status = 'Issued'")) {
            while (rs.next()) {
                transactionModel.addRow(new Object[] {
                        rs.getString("roll_number"), rs.getString("full_name"),
                        rs.getString("book_number"), rs.getDate("issue_date"), rs.getDate("return_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void issueBook() {
        String rollNo = rollNoField.getText();
        String bookCode = bookNoField.getText();
        if (rollNo.isEmpty() || bookCode.isEmpty())
            return;

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Find Student
            int studentId = -1;
            PreparedStatement pst1 = conn.prepareStatement("SELECT student_id FROM students WHERE roll_number = ?");
            pst1.setString(1, rollNo);
            ResultSet rs1 = pst1.executeQuery();
            if (rs1.next())
                studentId = rs1.getInt("student_id");
            if (studentId == -1) {
                JOptionPane.showMessageDialog(this, "No student data available");
                return;
            }

            // 2. Find Book
            int bookId = -1;
            PreparedStatement pst2 = conn
                    .prepareStatement("SELECT book_id, available_qty FROM books WHERE book_number = ?");
            pst2.setString(1, bookCode);
            ResultSet rs2 = pst2.executeQuery();
            if (rs2.next()) {
                if (rs2.getInt("available_qty") <= 0) {
                    JOptionPane.showMessageDialog(this, "Book out of stock!");
                    return;
                }
                bookId = rs2.getInt("book_id");
            }
            if (bookId == -1) {
                JOptionPane.showMessageDialog(this, "Book Not Found!");
                return;
            }

            // 3. Insert Transaction
            String sql = "INSERT INTO library_transactions (student_id, book_id, issue_date, return_date, status) VALUES (?, ?, CURDATE(), ?, 'Issued')";
            PreparedStatement pst3 = conn.prepareStatement(sql);
            pst3.setInt(1, studentId);
            pst3.setInt(2, bookId);
            pst3.setString(3, returnDateField.getText());
            pst3.executeUpdate();

            // 4. Update Qty
            conn.createStatement()
                    .executeUpdate("UPDATE books SET available_qty = available_qty - 1 WHERE book_id = " + bookId);

            conn.commit();
            loadBooks();
            loadTransactions();
            clearFields();
            JOptionPane.showMessageDialog(this, "ACID Transaction Successful: Book Issued.");
        } catch (Exception e) {
            if (conn != null)
                try {
                    conn.rollback();
                } catch (Exception ex) {
                }
            JOptionPane.showMessageDialog(this, "Sync Error: " + e.getMessage());
        }
    }

    private void returnBook() {
        String rollNo = rollNoField.getText();
        String bookCode = bookNoField.getText();
        if (rollNo.isEmpty() || bookCode.isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement st = conn
                    .prepareStatement("SELECT t.transaction_id, t.book_id FROM library_transactions t " +
                            "JOIN students s ON t.student_id = s.student_id " +
                            "JOIN books b ON t.book_id = b.book_id " +
                            "WHERE s.roll_number = ? AND b.book_number = ? AND t.status = 'Issued'");
            st.setString(1, rollNo);
            st.setString(2, bookCode);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                int tId = rs.getInt("transaction_id");
                int bId = rs.getInt("book_id");
                conn.setAutoCommit(false);
                conn.createStatement().executeUpdate(
                        "UPDATE library_transactions SET status = 'Returned', actual_return_date = CURDATE(), late_fee = "
                                + feeField.getText() + " WHERE transaction_id = " + tId);
                conn.createStatement()
                        .executeUpdate("UPDATE books SET available_qty = available_qty + 1 WHERE book_id = " + bId);
                conn.commit();
                loadBooks();
                loadTransactions();
                clearFields();
                JOptionPane.showMessageDialog(this, "ACID Transaction Successful: Book Returned.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
