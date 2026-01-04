package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class FeeManagementFrame extends JFrame {
    private JTable feeTable;
    private DefaultTableModel tableModel;
    private JTextField rollNoField, paidField, idField, semField, dateField;

    public FeeManagementFrame() {
        setTitle("Fee Payment Module - Module 11");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("STUDENT TUITION & SERVICES PAYMENT");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(380, 650));
        formPanel.setBorder(BorderFactory.createTitledBorder("Payment Entry"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Payment ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Student Roll Number:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Semester:"), g);
        semField = new JTextField();
        g.gridy = row++;
        formPanel.add(semField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Paid Amount:"), g);
        paidField = new JTextField();
        g.gridy = row++;
        formPanel.add(paidField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Payment Date (YYYY-MM-DD):"), g);
        dateField = new JTextField(new java.sql.Date(System.currentTimeMillis()).toString());
        g.gridy = row++;
        formPanel.add(dateField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit Payment");
        JButton deleteBtn = new JButton("Delete Record");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> processPayment());
        deleteBtn.addActionListener(e -> deletePayment());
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

        tableModel = new DefaultTableModel(new String[] { "ID", "Roll No", "Name", "Expected", "Paid", "Status" }, 0);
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
        paidField.setText(tableModel.getValueAt(r, 4).toString());
    }

    private void clearFields() {
        idField.setText("");
        rollNoField.setText("");
        paidField.setText("");
        semField.setText("");
        feeTable.clearSelection();
    }

    private void loadFees() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT p.payment_id, s.roll_number, u.full_name, fs.total_fee, p.paid_amount, p.payment_status "
                                +
                                "FROM fee_payments p " +
                                "JOIN students s ON p.student_id = s.student_id " +
                                "JOIN users u ON s.user_id = u.id " +
                                "JOIN courses c ON 1=1 " + // Simplified as students aren't directly linked to course
                                                           // yet in schema but via dept
                                "LEFT JOIN fee_structures fs ON fs.semester = p.semester AND fs.course_id = (SELECT course_id FROM courses LIMIT 1)")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("payment_id"), rs.getString("roll_number"),
                        rs.getString("full_name"), rs.getBigDecimal("total_fee"),
                        rs.getBigDecimal("paid_amount"), rs.getString("payment_status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void processPayment() {
        String rollNo = rollNoField.getText();
        if (rollNo.isEmpty())
            return;

        try (Connection conn = DBConnection.getConnection()) {
            // Find Student
            int studentId = -1;
            PreparedStatement pst = conn.prepareStatement("SELECT student_id FROM students WHERE roll_number = ?");
            pst.setString(1, rollNo);
            ResultSet rs = pst.executeQuery();
            if (rs.next())
                studentId = rs.getInt("student_id");

            if (studentId == -1) {
                JOptionPane.showMessageDialog(this, "No student data available");
                return;
            }

            double paid = Double.parseDouble(paidField.getText());
            int sem = Integer.parseInt(semField.getText());

            // Get total fee from structure (Normalized lookup)
            double total = 0;
            PreparedStatement st2 = conn
                    .prepareStatement("SELECT total_fee FROM fee_structures WHERE semester = ? LIMIT 1");
            st2.setInt(1, sem);
            ResultSet rs2 = st2.executeQuery();
            if (rs2.next())
                total = rs2.getDouble("total_fee");

            String status = (paid >= total && total > 0) ? "Paid" : (paid > 0 ? "Partial" : "Unpaid");

            if (idField.getText().isEmpty()) {
                String sql = "INSERT INTO fee_payments (student_id, semester, paid_amount, payment_status, last_payment_date) VALUES (?, ?, ?, ?, CURDATE())";
                PreparedStatement p = conn.prepareStatement(sql);
                p.setInt(1, studentId);
                p.setInt(2, sem);
                p.setDouble(3, paid);
                p.setString(4, status);
                p.executeUpdate();
            } else {
                String sql = "UPDATE fee_payments SET paid_amount=?, payment_status=?, last_payment_date=? WHERE payment_id=?";
                PreparedStatement p = conn.prepareStatement(sql);
                p.setDouble(1, paid);
                p.setString(2, status);
                p.setInt(4, Integer.parseInt(idField.getText()));
                p.executeUpdate();
            }
            loadFees();
            clearFields();
            JOptionPane.showMessageDialog(this, "Transaction Consistent!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Sync Error: " + e.getMessage());
        }
    }

    private void deletePayment() {
        if (idField.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM fee_payments WHERE payment_id=?");
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadFees();
            clearFields();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
