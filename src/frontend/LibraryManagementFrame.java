package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class LibraryManagementFrame extends JFrame {
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JTextField rollNoField, nameField, bookNoField, feesField, startDateField, endDateField, idField;

    public LibraryManagementFrame() {
        setTitle("Library Book Inventory - CMS Admin");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 63, 65));
        JLabel headerLabel = new JLabel("BOOK INVENTORY MANAGEMENT");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 600));
        formPanel.setBorder(BorderFactory.createTitledBorder("Inventory Entry"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("ID (for Update/Delete):"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Roll Number:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Student Name:"), g);
        nameField = new JTextField();
        g.gridy = row++;
        formPanel.add(nameField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Book Number:"), g);
        bookNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(bookNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Fees:"), g);
        feesField = new JTextField();
        g.gridy = row++;
        formPanel.add(feesField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"), g);
        startDateField = new JTextField();
        g.gridy = row++;
        formPanel.add(startDateField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("End Date (YYYY-MM-DD):"), g);
        endDateField = new JTextField();
        g.gridy = row++;
        formPanel.add(endDateField, g);

        // Updated Button Panel: Only Submit, Delete, Clear, Back
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteEntry());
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

        tableModel = new DefaultTableModel(
                new String[] { "ID", "Roll No", "Student Name", "Book No", "Fees", "Start Date", "End Date" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inventoryTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        loadInventory();
    }

    private void fillFields() {
        int r = inventoryTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        rollNoField.setText(tableModel.getValueAt(r, 1).toString());
        nameField.setText(tableModel.getValueAt(r, 2).toString());
        bookNoField.setText(tableModel.getValueAt(r, 3).toString());
        feesField.setText(tableModel.getValueAt(r, 4).toString());
        startDateField.setText(tableModel.getValueAt(r, 5).toString());
        endDateField.setText(tableModel.getValueAt(r, 6).toString());
    }

    private void clearFields() {
        idField.setText("");
        rollNoField.setText("");
        nameField.setText("");
        bookNoField.setText("");
        feesField.setText("");
        startDateField.setText("");
        endDateField.setText("");
        inventoryTable.clearSelection();
    }

    private void loadInventory() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM library")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("id"), rs.getString("roll_number"), rs.getString("student_name"),
                        rs.getString("book_number"), rs.getBigDecimal("fees"),
                        rs.getDate("start_date"), rs.getDate("end_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        if (rollNoField.getText().isEmpty() || nameField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Filling Roll No and Name is required!");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            if (idField.getText().isEmpty()) {
                // INSERT NEW
                String sql = "INSERT INTO library (roll_number, student_name, book_number, fees, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, rollNoField.getText());
                pstmt.setString(2, nameField.getText());
                pstmt.setString(3, bookNoField.getText());
                pstmt.setDouble(4, Double.parseDouble(feesField.getText()));
                pstmt.setString(5, startDateField.getText());
                pstmt.setString(6, endDateField.getText());
                pstmt.executeUpdate();
            } else {
                // UPDATE EXISTING
                String sql = "UPDATE library SET roll_number=?, student_name=?, book_number=?, fees=?, start_date=?, end_date=? WHERE id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, rollNoField.getText());
                pstmt.setString(2, nameField.getText());
                pstmt.setString(3, bookNoField.getText());
                pstmt.setDouble(4, Double.parseDouble(feesField.getText()));
                pstmt.setString(5, startDateField.getText());
                pstmt.setString(6, endDateField.getText());
                pstmt.setInt(7, Integer.parseInt(idField.getText()));
                pstmt.executeUpdate();
            }
            loadInventory();
            clearFields();
            JOptionPane.showMessageDialog(this, "Data Saved Successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteEntry() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a student to delete from the list!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this book record completely?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM library WHERE id=?");
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadInventory();
            clearFields();
            JOptionPane.showMessageDialog(this, "Record Deleted Successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
