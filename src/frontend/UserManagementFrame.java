package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class UserManagementFrame extends JFrame {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField userField, nameField, contactField, emailField, idField;
    private JPasswordField passField;
    private JComboBox<String> roleCombo;

    public UserManagementFrame() {
        setTitle("User Management - CMS Admin");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 63, 65));
        JLabel headerLabel = new JLabel("USER MANAGEMENT");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 600));
        formPanel.setBorder(BorderFactory.createTitledBorder("User Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("User ID (Read Only):"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Username:"), g);
        userField = new JTextField();
        g.gridy = row++;
        formPanel.add(userField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Password:"), g);
        passField = new JPasswordField();
        g.gridy = row++;
        formPanel.add(passField, g);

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
        formPanel.add(new JLabel("Role:"), g);
        roleCombo = new JComboBox<>(new String[] { "Admin", "Faculty", "Student", "HOD" });
        g.gridy = row++;
        formPanel.add(roleCombo, g);

        // Updated Button Panel: Only Submit, Delete, Clear, Back
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteUser());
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

        tableModel = new DefaultTableModel(new String[] { "ID", "Username", "Role", "Name", "Email" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        loadUserData();
    }

    private void fillFields() {
        int r = userTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        userField.setText(tableModel.getValueAt(r, 1).toString());
        roleCombo.setSelectedItem(tableModel.getValueAt(r, 2).toString());
        nameField.setText(tableModel.getValueAt(r, 3).toString());
        emailField.setText(tableModel.getValueAt(r, 4).toString());
        // Skip password and contact for table selection for security/simplicity
    }

    private void clearFields() {
        idField.setText("");
        userField.setText("");
        passField.setText("");
        nameField.setText("");
        emailField.setText("");
        contactField.setText("");
        roleCombo.setSelectedIndex(0);
        userTable.clearSelection();
    }

    private void loadUserData() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("id"), rs.getString("username"),
                        rs.getString("role"), rs.getString("full_name"),
                        rs.getString("email")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        if (userField.getText().isEmpty() || nameField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Name are required!");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            if (idField.getText().isEmpty()) {
                // INSERT
                String sql = "INSERT INTO users (username, password, role, full_name, contact, email) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, userField.getText());
                pstmt.setString(2, new String(passField.getPassword()));
                pstmt.setString(3, (String) roleCombo.getSelectedItem());
                pstmt.setString(4, nameField.getText());
                pstmt.setString(5, contactField.getText());
                pstmt.setString(6, emailField.getText());
                pstmt.executeUpdate();
            } else {
                // UPDATE
                String sql = "UPDATE users SET username=?, role=?, full_name=?, contact=?, email=? WHERE id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, userField.getText());
                pstmt.setString(2, (String) roleCombo.getSelectedItem());
                pstmt.setString(3, nameField.getText());
                pstmt.setString(4, contactField.getText());
                pstmt.setString(5, emailField.getText());
                pstmt.setInt(6, Integer.parseInt(idField.getText()));
                pstmt.executeUpdate();
            }
            loadUserData();
            clearFields();
            JOptionPane.showMessageDialog(this, "User Saved!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteUser() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user from the list to delete!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM users WHERE id=?");
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadUserData();
            clearFields();
            JOptionPane.showMessageDialog(this, "User Deleted!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
