package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class AdmissionManagementFrame extends JFrame {
    private JTable requestTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField, contactField, courseField, idField;
    private JComboBox<String> statusCombo;

    public AdmissionManagementFrame() {
        setTitle("Admission Management - CMS Admin");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 63, 65));
        JLabel headerLabel = new JLabel("ADMISSION REQUESTS");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 600));
        formPanel.setBorder(BorderFactory.createTitledBorder("Request Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Request ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Full Name:"), g);
        nameField = new JTextField();
        g.gridy = row++;
        formPanel.add(nameField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Email:"), g);
        emailField = new JTextField();
        g.gridy = row++;
        formPanel.add(emailField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Contact:"), g);
        contactField = new JTextField();
        g.gridy = row++;
        formPanel.add(contactField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Course:"), g);
        courseField = new JTextField();
        g.gridy = row++;
        formPanel.add(courseField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Status:"), g);
        statusCombo = new JComboBox<>(new String[] { "Pending", "Approved", "Rejected" });
        g.gridy = row++;
        formPanel.add(statusCombo, g);

        // Updated Button Panel: Only Submit, Delete, Clear, Back
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteRequest());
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

        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Email", "Contact", "Course", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        requestTable = new JTable(tableModel);
        requestTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && requestTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(requestTable), BorderLayout.CENTER);

        loadRequests();
    }

    private void fillFields() {
        int r = requestTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        nameField.setText(tableModel.getValueAt(r, 1).toString());
        emailField.setText(tableModel.getValueAt(r, 2).toString());
        contactField.setText(tableModel.getValueAt(r, 3).toString());
        courseField.setText(tableModel.getValueAt(r, 4).toString());
        statusCombo.setSelectedItem(tableModel.getValueAt(r, 5).toString());
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        contactField.setText("");
        courseField.setText("");
        statusCombo.setSelectedIndex(0);
        requestTable.clearSelection();
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM admission_requests")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("request_id"), rs.getString("full_name"),
                        rs.getString("email"), rs.getString("contact"),
                        rs.getString("course_interested"), rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        if (nameField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name is required!");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            if (idField.getText().isEmpty()) {
                // INSERT
                String sql = "INSERT INTO admission_requests (full_name, email, contact, course_interested, status) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, emailField.getText());
                pstmt.setString(3, contactField.getText());
                pstmt.setString(4, courseField.getText());
                pstmt.setString(5, (String) statusCombo.getSelectedItem());
                pstmt.executeUpdate();
            } else {
                // UPDATE
                String sql = "UPDATE admission_requests SET full_name=?, email=?, contact=?, course_interested=?, status=? WHERE request_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, emailField.getText());
                pstmt.setString(3, contactField.getText());
                pstmt.setString(4, courseField.getText());
                pstmt.setString(5, (String) statusCombo.getSelectedItem());
                pstmt.setInt(6, Integer.parseInt(idField.getText()));
                pstmt.executeUpdate();
            }
            loadRequests();
            clearFields();
            JOptionPane.showMessageDialog(this, "Request Saved!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteRequest() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a record from the list to delete!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this request completely?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM admission_requests WHERE request_id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadRequests();
            clearFields();
            JOptionPane.showMessageDialog(this, "Record Deleted Successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
