package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class FeeManagementFrame extends JFrame {
    private JTable feeTable;
    private DefaultTableModel tableModel;
    private JTextField rollNoField, nameField, totalFeeField, paidFeeField, dueDateField, idField;

    public FeeManagementFrame() {
        setTitle("Fee Management - CMS Admin");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 63, 65));
        JLabel headerLabel = new JLabel("FEE MANAGEMENT SYSTEM");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 600));
        formPanel.setBorder(BorderFactory.createTitledBorder("Fee Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Fee ID (Read Only):"), g);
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
        formPanel.add(new JLabel("Total Fee:"), g);
        totalFeeField = new JTextField();
        g.gridy = row++;
        formPanel.add(totalFeeField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Paid Fee:"), g);
        paidFeeField = new JTextField();
        g.gridy = row++;
        formPanel.add(paidFeeField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Due Date (YYYY-MM-DD):"), g);
        dueDateField = new JTextField();
        g.gridy = row++;
        formPanel.add(dueDateField, g);

        // Updated Button Panel: Only Submit, Delete, Clear, Back
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteFee());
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
                new String[] { "ID", "Roll No", "Student Name", "Total", "Paid", "Due Date" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        feeTable = new JTable(tableModel);
        feeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && feeTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(feeTable), BorderLayout.CENTER);

        loadFees();
    }

    private void fillFields() {
        int r = feeTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        rollNoField.setText(tableModel.getValueAt(r, 1).toString());
        nameField.setText(tableModel.getValueAt(r, 2).toString());
        totalFeeField.setText(tableModel.getValueAt(r, 3).toString());
        paidFeeField.setText(tableModel.getValueAt(r, 4).toString());
        dueDateField.setText(tableModel.getValueAt(r, 5).toString());
    }

    private void clearFields() {
        idField.setText("");
        rollNoField.setText("");
        nameField.setText("");
        totalFeeField.setText("");
        paidFeeField.setText("");
        dueDateField.setText("");
        feeTable.clearSelection();
    }

    private void loadFees() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT f.fee_id, s.roll_number, u.full_name, f.total_fee, f.paid_fee, f.due_date " +
                                "FROM fees f JOIN students s ON f.student_id = s.student_id " +
                                "JOIN users u ON s.user_id = u.id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("fee_id"), rs.getString("roll_number"),
                        rs.getString("full_name"), rs.getBigDecimal("total_fee"),
                        rs.getBigDecimal("paid_fee"), rs.getDate("due_date")
                });
            }
        } catch (SQLException e) {
            // If the join fails due to schema reset, we might need to handle it gracefully
            // or simplify the table view
            // But let's assume the user wants the integrated view if possible, or I should
            // adjust it to the new scheme style.
            // The user didn't mention simplifying Fee section fields, but let's stick to
            // the 4 buttons first.
            e.printStackTrace();
        }
    }

    private void submitData() {
        if (rollNoField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Roll Number is required!");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            // Find student_id by roll_number first
            int studentId = -1;
            PreparedStatement pst = conn.prepareStatement("SELECT student_id FROM students WHERE roll_number = ?");
            pst.setString(1, rollNoField.getText());
            ResultSet rs = pst.executeQuery();
            if (rs.next())
                studentId = rs.getInt("student_id");

            if (studentId == -1) {
                JOptionPane.showMessageDialog(this, "Student with this Roll Number does not exist!");
                return;
            }

            if (idField.getText().isEmpty()) {
                // INSERT
                String sql = "INSERT INTO fees (student_id, total_fee, paid_fee, due_date) VALUES (?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, studentId);
                pstmt.setDouble(2, Double.parseDouble(totalFeeField.getText()));
                pstmt.setDouble(3, Double.parseDouble(paidFeeField.getText()));
                pstmt.setString(4, dueDateField.getText());
                pstmt.executeUpdate();
            } else {
                // UPDATE
                String sql = "UPDATE fees SET student_id=?, total_fee=?, paid_fee=?, due_date=? WHERE fee_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, studentId);
                pstmt.setDouble(2, Double.parseDouble(totalFeeField.getText()));
                pstmt.setDouble(3, Double.parseDouble(paidFeeField.getText()));
                pstmt.setString(4, dueDateField.getText());
                pstmt.setInt(5, Integer.parseInt(idField.getText()));
                pstmt.executeUpdate();
            }
            loadFees();
            clearFields();
            JOptionPane.showMessageDialog(this, "Record Saved!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteFee() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a record from the list to delete!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this fee record?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM fees WHERE fee_id=?");
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadFees();
            clearFields();
            JOptionPane.showMessageDialog(this, "Record Deleted!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
